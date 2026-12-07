package com.findit.campus.notifications

import com.findit.campus.data.AccountRepository
import com.findit.campus.data.FindItLog
import com.findit.campus.data.cloud.CloudServices
import com.findit.campus.data.cloud.awaitResult
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.messaging.FirebaseMessaging
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

private const val REGISTRATION_ATTEMPTS = 4
private const val REGISTRATION_TIMEOUT_MS = 15_000L
private const val FIRST_BACKOFF_MS = 1_000L
private const val MAX_BACKOFF_MS = 4_000L

/** Tokens belong to the signed-in student, never to the whole campus. */
class PushRegistration(private val cloud: CloudServices, private val accounts: AccountRepository) {
    fun start(scope: CoroutineScope) {
        if (!cloud.configured) return
        scope.launch {
            combine(accounts.observeAccount(), observeAuthUid()) { account, authUid ->
                RegistrationSession(account?.remoteUid, authUid)
            }.distinctUntilChanged().collectLatest { session ->
                val uid = session.accountUid
                if (uid == null) {
                    PushTokenRegistrar.clear()
                    return@collectLatest
                }
                if (session.authUid != uid) return@collectLatest
                PushTokenRegistrar.registerCurrentToken(cloud, uid)
                PushTokenUpdates.consume { token ->
                    PushTokenRegistrar.register(cloud, uid, token)
                }
            }
        }
    }

    private fun observeAuthUid() = callbackFlow {
        val auth = cloud.auth
        if (auth == null) {
            close()
            return@callbackFlow
        }
        trySend(auth.currentUser?.uid)
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private data class RegistrationSession(val accountUid: String?, val authUid: String?)
}

/** Keeps only the newest token so a refresh is not lost if the service is destroyed first. */
internal object PushTokenUpdates {
    private val updates = Channel<String>(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    fun publish(token: String) {
        if (token.isNotBlank()) updates.trySend(token)
    }

    suspend fun consume(consumer: suspend (String) -> Unit) {
        for (token in updates) consumer(token)
    }
}

/** Serializes token writes and retries transient network failures a bounded number of times. */
internal object PushTokenRegistrar {
    private val registrationLock = Mutex()
    private val registeredTokens = mutableMapOf<String, String>()

    suspend fun registerCurrentToken(cloud: CloudServices, uid: String) {
        if (!cloud.configured || uid.isBlank()) return
        registrationLock.withLock {
            val token = retrying("Push token request") {
                FirebaseMessaging.getInstance().token.awaitResult()
            } ?: return@withLock
            registerLocked(cloud, uid, token)
        }
    }

    suspend fun register(cloud: CloudServices, uid: String, token: String) {
        if (!cloud.configured || uid.isBlank() || token.isBlank()) return
        registrationLock.withLock { registerLocked(cloud, uid, token) }
    }

    suspend fun clear() {
        registrationLock.withLock { registeredTokens.clear() }
    }

    private suspend fun registerLocked(cloud: CloudServices, uid: String, token: String) {
        if (token.isBlank() || registeredTokens[uid] == token) return
        val written = retrying("Push registration") {
            if (cloud.auth?.currentUser?.uid != uid) throw SignInPendingException()
            cloud.registerPushToken(uid, token)
            token
        }
        if (written != null) registeredTokens[uid] = token
    }

    private suspend fun <T : Any> retrying(description: String, block: suspend () -> T): T? {
        var backoff = FIRST_BACKOFF_MS
        for (attempt in 1..REGISTRATION_ATTEMPTS) {
            try {
                val result = withTimeoutOrNull(REGISTRATION_TIMEOUT_MS) { block() }
                if (result != null) return result
                if (attempt == REGISTRATION_ATTEMPTS) {
                    FindItLog.e("$description timed out")
                    return null
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (!error.isTransient() || attempt == REGISTRATION_ATTEMPTS) {
                    FindItLog.e("$description unavailable", error)
                    return null
                }
            }
            delay(backoff)
            backoff = (backoff * 2).coerceAtMost(MAX_BACKOFF_MS)
        }
        return null
    }

    private fun Throwable.isTransient(): Boolean = when (this) {
        is SignInPendingException -> true
        is FirebaseNetworkException -> true
        is FirebaseTooManyRequestsException -> true
        is IOException -> message?.contains("TOO_MANY_REGISTRATIONS") != true
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.ABORTED,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
            FirebaseFirestoreException.Code.INTERNAL,
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.UNKNOWN -> true
            else -> false
        }
        else -> false
    }

    private class SignInPendingException : Exception()
}

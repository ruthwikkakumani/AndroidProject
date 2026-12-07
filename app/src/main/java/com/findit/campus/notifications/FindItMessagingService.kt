package com.findit.campus.notifications

import com.findit.campus.FindItApplication
import com.findit.campus.data.FindItLog
import com.findit.campus.data.cloud.stableId
import com.findit.campus.data.local.NotificationEntity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class FindItMessagingService : FirebaseMessagingService() {
    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, error ->
            FindItLog.e("Push service task failed", error)
        },
    )

    override fun onNewToken(token: String) {
        val graph = (application as FindItApplication).graph
        if (graph.cloud.configured) PushTokenUpdates.publish(token)
        serviceScope.launch {
            try {
                val account = withTimeout(8_000) { graph.accounts.observeAccount().first() } ?: return@launch
                account.remoteUid?.let { PushTokenRegistrar.register(graph.cloud, it, token) }
            } catch (timeout: TimeoutCancellationException) {
                FindItLog.e("Push token refresh timed out", timeout)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                FindItLog.e("Push token refresh unavailable", error)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val graph = (application as FindItApplication).graph
        val data = message.data.toMap()
        serviceScope.launch {
            try {
                withTimeout(3_000) {
                    val account = graph.accounts.observeAccount().first() ?: return@withTimeout
                    if (graph.cloud.auth?.currentUser?.uid != account.remoteUid) return@withTimeout
                    val destination = pushDestination(data, account.remoteUid, account.id) ?: return@withTimeout
                    val eventId = data["eventId"]?.takeIf { it.length in 1..200 } ?: return@withTimeout
                    // The server sends no private message contents or ownership photos to FCM.
                    CampusNotifications(this@FindItMessagingService, graph.accounts).showRemote(
                        NotificationEntity(id = stableId("push:$eventId"), accountId = account.id,
                            title = "New campus update", body = "Open FindIt to view your private conversation.",
                            itemId = destination.itemId, threadId = destination.threadId,
                            read = false, createdAt = System.currentTimeMillis()),
                    )
                }
            } catch (timeout: TimeoutCancellationException) {
                FindItLog.e("Push update timed out", timeout)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                FindItLog.e("Push update unavailable", error)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}

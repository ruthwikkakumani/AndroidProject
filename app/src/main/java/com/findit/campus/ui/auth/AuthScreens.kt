package com.findit.campus.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.findit.campus.R
import com.findit.campus.ui.components.*
import com.findit.campus.ui.theme.FindItPalette

@Composable
fun WelcomeScreen(onCreate: () -> Unit, onLogin: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = rememberFindItHaptics()
    val palette = FindItPalette.colors
    val hero = Brush.verticalGradient(listOf(palette.heroStart, palette.heroEnd, MaterialTheme.colorScheme.background))
    Box(modifier.fillMaxSize().background(hero)) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(painterResource(R.drawable.cutout_2_d511eb0ee341), null, Modifier.size(48.dp))
                Column {
                    Text("FindIt", style = MaterialTheme.typography.headlineMedium, color = palette.onHero, fontWeight = FontWeight.Bold)
                    Text("Campus lost & found", style = MaterialTheme.typography.labelLarge, color = palette.onHero.copy(alpha = .8f))
                }
            }
            Illustration(R.drawable.art_welcome, Modifier.fillMaxWidth().height(188.dp))
            Text("Your things.\nBack where they belong.", style = MaterialTheme.typography.displaySmall, color = palette.onHero)
            Text("Lost on campus? A little help can bring it home.", style = MaterialTheme.typography.bodyLarge,
                color = palette.onHero.copy(alpha = .86f))
        }
        Surface(shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), color = MaterialTheme.colorScheme.background,
            shadowElevation = 12.dp) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                WorkflowSteps(listOf("Report", "Connect", "Reunite"), 0)
                Text("Share an item, connect with a student, and check it together before returning it.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button({ haptics.confirm(); onCreate() }, Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("welcome_create")) { Text("Create account") }
                OutlinedButton({ haptics.tick(); onLogin() }, Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("welcome_login")) { Text("I already have an account") }
                TrustNote("Private conversations. Thoughtful checks. Happier reunions.")
            }
        }
    }
    }
}

@Composable
private fun AccountLayout(title: String, body: String, onBack: () -> Unit, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(modifier, topBar = { PageTopBar("FindIt Campus", onBack) }) { padding ->
        ReadingPane(Modifier.padding(padding).fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            IllustratedHeading(title, body, R.drawable.art_welcome)
            FormCard(content = content)
            TrustNote("Use the same campus name as your classmates to share the same board.")
            Spacer(Modifier.height(16.dp))
        }
        }
    }
}

@Composable
private fun PasswordInput(value: String, onChange: (String) -> Unit, label: String, tag: String, onDone: (() -> Unit)? = null) {
    val focus = LocalFocusManager.current
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth().testTag(tag), label = { Text(label) }, singleLine = true,
        shape = MaterialTheme.shapes.small, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (onDone == null) ImeAction.Next else ImeAction.Done),
        keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }, onDone = { onDone?.invoke() }),
        leadingIcon = { Icon(Icons.Outlined.Lock, null) },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = { IconButton(onClick = { visible = !visible }) {
            Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, if (visible) "Hide password" else "Show password")
        } })
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onSubmit: (String, String, String, String, String) -> Unit,
    onLogin: () -> Unit, error: String?, modifier: Modifier = Modifier, busy: Boolean = false, onGoogleToken: ((String) -> Unit)? = null, onGoogleError: (String) -> Unit = {}) {
    var name by rememberSaveable { mutableStateOf("") }; var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }; var confirm by rememberSaveable { mutableStateOf("") }
    var campus by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    AccountLayout("Make yourself\nat home.", "Join the students bringing things back together.", onBack, modifier) {
        Text("Create account", style = MaterialTheme.typography.titleLarge)
        onGoogleToken?.let { GoogleSignInButton(!busy, it, onGoogleError); HorizontalDivider(); Text("Or use your email", style = MaterialTheme.typography.labelLarge) }
        OutlinedTextField(name, { name = it.take(80) }, Modifier.fillMaxWidth().testTag("register_name"), label = { Text("Full name") }, leadingIcon = { Icon(Icons.Outlined.PersonOutline, null) }, singleLine = true, shape = MaterialTheme.shapes.small, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }))
        OutlinedTextField(email, { email = it.take(254) }, Modifier.fillMaxWidth().testTag("register_email"), label = { Text("Email address") }, leadingIcon = { Icon(Icons.Outlined.AlternateEmail, null) }, singleLine = true, shape = MaterialTheme.shapes.small, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }))
        PasswordInput(password, { password = it }, "Password", "register_password")
        Text("At least 8 characters", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PasswordInput(confirm, { confirm = it }, "Confirm password", "register_confirm")
        CampusField(campus, { campus = it }, Modifier.testTag("register_campus"))
        error?.let { Notice(it, Modifier.testTag("register_error"), true) }
        val haptics = rememberFindItHaptics()
        Button({ focus.clearFocus(); haptics.confirm(); onSubmit(name, email, password, confirm, campus) }, Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("register_submit"), enabled = !busy) {
            Text(if (busy) "Creating account…" else "Create account")
        }
        TextButton(onLogin, Modifier.fillMaxWidth().testTag("register_go_login"), enabled = !busy) { Text("Already a member? Log in") }
    }
}

@Composable
fun LoginScreen(onBack: () -> Unit, onSubmit: (String, String) -> Unit, onCreate: () -> Unit, onForgot: () -> Unit,
    error: String?, notice: String? = null, modifier: Modifier = Modifier, busy: Boolean = false, onGoogleToken: ((String) -> Unit)? = null, onGoogleError: (String) -> Unit = {}) {
    var email by rememberSaveable { mutableStateOf("") }; var password by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val haptics = rememberFindItHaptics()
    val submit = { if (!busy) { focus.clearFocus(); haptics.confirm(); onSubmit(email, password) } }
    AccountLayout("Good to see\nyou again.", "Your campus is ready to help. Let's find what you're missing.", onBack, modifier) {
        Text("Log in", style = MaterialTheme.typography.titleLarge)
        onGoogleToken?.let { GoogleSignInButton(!busy, it, onGoogleError); HorizontalDivider(); Text("Or use your email", style = MaterialTheme.typography.labelLarge) }
        notice?.let { Notice(it) }
        OutlinedTextField(email, { email = it.take(254) }, Modifier.fillMaxWidth().testTag("login_email"), label = { Text("Email address") }, leadingIcon = { Icon(Icons.Outlined.AlternateEmail, null) }, singleLine = true,
            shape = MaterialTheme.shapes.small, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }))
        PasswordInput(password, { password = it }, "Password", "login_password", onDone = submit)
        TextButton(onForgot, Modifier.align(Alignment.End).testTag("login_forgot")) { Text("Forgot password?") }
        error?.let { Notice(it, Modifier.testTag("login_error"), true) }
        Button(submit, Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("login_submit"), enabled = !busy) { Text(if (busy) "Logging in…" else "Log in") }
        TextButton(onCreate, Modifier.fillMaxWidth().testTag("login_go_register"), enabled = !busy) { Text("New here? Create account") }
    }
}

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val model: SessionViewModel = viewModel()
    val busy by model.busy.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }; var notice by rememberSaveable { mutableStateOf<String?>(null) }
    AccountLayout("Let's get\nyou back in.", "Enter your account email to request a password reset.", onBack, modifier) {
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email address") }, leadingIcon = { Icon(Icons.Outlined.AlternateEmail, null) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        notice?.let { Notice(it) }
        val haptics = rememberFindItHaptics()
        Button({ haptics.tick(); model.resetPassword(email) { notice = it } }, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = !busy && email.isNotBlank()) { Text(if (busy) "Sending…" else "Send reset email") }
    }
}

@Composable
fun GoogleCampusScreen(draft: com.findit.campus.data.GoogleProfileDraft, busy: Boolean, error: String?,
    onBack: () -> Unit, onSubmit: (String, String) -> Unit) {
    var name by rememberSaveable(draft.email) { mutableStateOf(draft.name.take(80)) }
    var campus by rememberSaveable(draft.email) { mutableStateOf("") }
    AccountLayout("One last step.", "Choose your college to find the right campus community.", onBack, Modifier) {
        Text("Your campus profile", style = MaterialTheme.typography.titleLarge)
        Text(draft.email, style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(name, { name = it.take(80) }, Modifier.fillMaxWidth(),
            label = { Text("Full name") }, leadingIcon = { Icon(Icons.Outlined.PersonOutline, null) }, singleLine = true, shape = MaterialTheme.shapes.small)
        CampusField(campus, { campus = it })
        error?.let { Notice(it, error = true) }
        val haptics = rememberFindItHaptics()
        Button({ haptics.confirm(); onSubmit(name, campus) }, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = !busy) {
            Text(if (busy) "Joining campus…" else "Join my campus")
        }
    }
}

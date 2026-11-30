package co.edu.ucc.reto12.auth

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.withResumed
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private val model: AuthViewModel by viewModels()
    private val githubProfileTab = activityResultRegistry.register(
        "github-profile",
        this,
        ActivityResultContracts.StartActivityForResult()
    ) {
        model.signOut()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK)
        )
        val auth = FirebaseApp.getApps(this).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?.let { FirebaseAuth.getInstance(it) }
        auth?.setLanguageCode("es")
        model.initialize(auth, getSharedPreferences("github_profile", MODE_PRIVATE))
        setContent {
            LaunchedEffect(model.state) {
                if (model.state == AuthState.SignedIn) {
                    lifecycle.withResumed {
                        model.takeProfileToOpen()?.let { openGithubProfile(it, afterSignIn = true) }
                    }
                }
            }
            MaterialTheme(colorScheme = authColors) {
                AuthScreen(
                    state = model.state,
                    profileUsername = model.profileUsername,
                    onSignIn = { model.signIn(this) },
                    onSignOut = model::signOut,
                    onReturnHome = model::returnHome,
                    onOpenProfile = { openGithubProfile(it) }
                )
            }
        }
    }

    private fun openGithubProfile(username: String, afterSignIn: Boolean = false) {
        val browser = CustomTabsClient.getPackageName(this, null)
        if (browser == null) {
            Toast.makeText(this, R.string.github_profile_unavailable, Toast.LENGTH_LONG).show()
            return
        }
        val profile = Uri.Builder().scheme("https").authority("github.com").appendPath(username).build()
        val toolbar = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(unalGreen.toArgb())
            .build()
        val tab = CustomTabsIntent.Builder().setShowTitle(true)
            .setDefaultColorSchemeParams(toolbar).build().intent
            .setPackage(browser)
            .setData(profile)
        try {
            githubProfileTab.launch(tab)
            val message = if (afterSignIn) R.string.github_profile_signed_in else R.string.github_profile_return
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.github_profile_unavailable, Toast.LENGTH_LONG).show()
        }
    }
}

private val unalGreen = Color(0xFF94B43B)
private val authColors = lightColorScheme(
    background = Color(0xFFF2F3F0),
    surface = Color.White,
    onSurface = Color(0xFF252825),
    onSurfaceVariant = Color(0xFF454944),
    primary = Color(0xFF405317),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDF3DD),
    onPrimaryContainer = Color(0xFF293810),
    errorContainer = Color(0xFFFCE6E3),
    onErrorContainer = Color(0xFF7B2421)
)

@Composable
private fun AuthScreen(
    state: AuthState,
    profileUsername: String?,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onReturnHome: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val atHome = state == AuthState.Ready || state == AuthState.HomeWithSession
    BackHandler(enabled = !atHome && state != AuthState.Connecting, onBack = onReturnHome)

    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.widthIn(max = 460.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Surface(shape = RoundedCornerShape(28.dp), shadowElevation = 2.dp) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.app_name),
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (atHome) {
                        Text(
                            stringResource(R.string.home),
                            Modifier.semantics { heading() },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            stringResource(
                                if (state == AuthState.Ready) R.string.intro else R.string.success_detail
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        AuthStatus(state)
                    }
                    when (state) {
                        AuthState.Connecting -> Unit
                        AuthState.SignedIn, AuthState.HomeWithSession -> {
                            if (profileUsername != null) {
                                AuthButton(R.string.open_github_profile, { onOpenProfile(profileUsername) })
                            } else {
                                Text(
                                    stringResource(R.string.github_profile_missing),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            if (state == AuthState.SignedIn) {
                                AuthButton(R.string.return_home, onReturnHome, outlined = profileUsername != null)
                            }
                            AuthButton(R.string.sign_out, onSignOut, outlined = true)
                        }
                        AuthState.Ready -> AuthButton(R.string.continue_github, onSignIn)
                        else -> {
                            AuthButton(R.string.retry, onSignIn)
                            AuthButton(R.string.return_home, onReturnHome, outlined = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthStatus(state: AuthState) {
    val title = when (state) {
        AuthState.Connecting -> R.string.connecting
        AuthState.SignedIn -> R.string.success
        AuthState.Cancelled -> R.string.cancelled
        AuthState.Failed, AuthState.MissingConfiguration -> R.string.failure
        AuthState.Ready, AuthState.HomeWithSession -> return
    }
    val detail = when (state) {
        AuthState.Connecting -> R.string.connecting_detail
        AuthState.SignedIn -> R.string.success_detail
        AuthState.Cancelled -> R.string.cancelled_detail
        AuthState.Failed -> R.string.failure_detail
        AuthState.MissingConfiguration -> R.string.configuration
        AuthState.Ready, AuthState.HomeWithSession -> return
    }
    val colors = MaterialTheme.colorScheme
    val error = state == AuthState.Failed || state == AuthState.MissingConfiguration
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        color = if (error) colors.errorContainer else colors.primaryContainer,
        contentColor = if (error) colors.onErrorContainer else colors.onPrimaryContainer,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state == AuthState.Connecting) CircularProgressIndicator()
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(detail), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AuthButton(label: Int, onClick: () -> Unit, outlined: Boolean = false) {
    val modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
    if (outlined) {
        OutlinedButton(onClick = onClick, modifier = modifier) {
            Text(stringResource(label))
        }
    } else {
        Button(
            onClick = onClick, modifier = modifier,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = unalGreen, contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Text(stringResource(label))
        }
    }
}

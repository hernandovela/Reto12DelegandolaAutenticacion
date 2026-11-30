package co.edu.ucc.reto12.auth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private val model: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK)
        )
        val auth = FirebaseApp.getApps(this).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?.let { FirebaseAuth.getInstance(it) }
        model.initialize(auth)
        setContent {
            MaterialTheme(colorScheme = authColors) {
                AuthScreen(model.state, { model.signIn(this) }, model::signOut)
            }
        }
    }
}

private val authColors = lightColorScheme(
    background = Color(0xFFE9EFED),
    surface = Color(0xFFFCFFFD),
    onSurface = Color(0xFF142B27),
    onSurfaceVariant = Color(0xFF435B55),
    primary = Color(0xFF155C4C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5F1E7),
    onPrimaryContainer = Color(0xFF174B40),
    errorContainer = Color(0xFFFCE6E3),
    onErrorContainer = Color(0xFF7B2421)
)

@Composable
private fun AuthScreen(state: AuthState, onSignIn: () -> Unit, onSignOut: () -> Unit) {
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
                    if (state == AuthState.Ready) {
                        Text(
                            stringResource(R.string.intro),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        AuthStatus(state)
                    }
                    when (state) {
                        AuthState.Connecting -> Unit
                        AuthState.SignedIn -> AuthButton(R.string.sign_out, onSignOut)
                        AuthState.Ready -> AuthButton(R.string.continue_github, onSignIn)
                        else -> AuthButton(R.string.retry, onSignIn)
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
        AuthState.Ready -> return
    }
    val detail = when (state) {
        AuthState.Connecting -> R.string.connecting_detail
        AuthState.SignedIn -> R.string.success_detail
        AuthState.Cancelled -> R.string.cancelled_detail
        AuthState.Failed -> R.string.failure_detail
        AuthState.MissingConfiguration -> R.string.configuration
        AuthState.Ready -> return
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
private fun AuthButton(label: Int, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
        Text(stringResource(label))
    }
}

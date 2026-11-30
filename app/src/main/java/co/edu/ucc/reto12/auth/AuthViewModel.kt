package co.edu.ucc.reto12.auth

import android.app.Activity
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.OAuthProvider

internal enum class AuthState {
    Ready, HomeWithSession, Connecting, SignedIn, Failed, Cancelled, MissingConfiguration
}

internal class AuthViewModel : ViewModel() {
    private var initialized = false
    private var auth: FirebaseAuth? = null
    private lateinit var profilePreferences: SharedPreferences
    private var openProfileAfterSignIn = false

    var profileUsername by mutableStateOf<String?>(null)
        private set

    var state by mutableStateOf(AuthState.Ready)
        private set

    fun initialize(firebaseAuth: FirebaseAuth?, preferences: SharedPreferences) {
        if (initialized) return
        initialized = true
        auth = firebaseAuth
        profilePreferences = preferences
        firebaseAuth?.pendingAuthResult?.let {
            observeResult(it)
            return
        }
        firebaseAuth?.currentUser?.let { user ->
            profileUsername = preferences.getString(user.uid, null)
                ?.takeIf(githubUsername::matches)
            state = AuthState.HomeWithSession
        }
    }

    fun signIn(activity: Activity) {
        if (state == AuthState.Connecting || firebaseSessionActive()) return
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            state = AuthState.MissingConfiguration
            return
        }
        val pending = firebaseAuth.pendingAuthResult
        val result = pending ?: firebaseAuth.startActivityForSignInWithProvider(
            activity,
            OAuthProvider.newBuilder("github.com", firebaseAuth)
                .addCustomParameter("prompt", "select_account")
                .build()
        )
        observeResult(result)
    }

    private fun observeResult(result: Task<AuthResult>) {
        state = AuthState.Connecting
        result.addOnCompleteListener { completed ->
            val error = completed.exception as? FirebaseAuthException
            val authResult = if (completed.isSuccessful) completed.result else null
            val user = authResult?.user
            state = when {
                user != null -> {
                    val username = authResult.additionalUserInfo?.username
                        ?.takeIf(githubUsername::matches)
                    profileUsername = username
                    profilePreferences.edit().clear()
                        .putString(user.uid, username)
                        .apply()
                    openProfileAfterSignIn = username != null
                    AuthState.SignedIn
                }
                completed.isCanceled || error?.errorCode == "ERROR_WEB_CONTEXT_CANCELED" ->
                    AuthState.Cancelled
                else -> AuthState.Failed
            }
        }
    }

    fun returnHome() {
        openProfileAfterSignIn = false
        state = if (firebaseSessionActive()) AuthState.HomeWithSession else AuthState.Ready
    }

    fun takeProfileToOpen(): String? {
        if (!openProfileAfterSignIn) return null
        openProfileAfterSignIn = false
        return profileUsername
    }

    private fun firebaseSessionActive() = auth?.currentUser != null

    fun signOut() {
        auth?.signOut()
        openProfileAfterSignIn = false
        profileUsername = null
        profilePreferences.edit().clear().apply()
        state = AuthState.Ready
    }
}

private val githubUsername = Regex("[A-Za-z0-9][A-Za-z0-9-]{0,38}")

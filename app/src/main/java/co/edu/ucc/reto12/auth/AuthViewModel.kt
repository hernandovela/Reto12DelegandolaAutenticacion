package co.edu.ucc.reto12.auth

import android.app.Activity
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
    Ready, Connecting, SignedIn, Failed, Cancelled, MissingConfiguration
}

internal class AuthViewModel : ViewModel() {
    private var initialized = false
    private var auth: FirebaseAuth? = null

    var state by mutableStateOf(AuthState.Ready)
        private set

    fun initialize(firebaseAuth: FirebaseAuth?) {
        if (initialized) return
        initialized = true
        auth = firebaseAuth
        firebaseAuth?.pendingAuthResult?.let {
            observeResult(it)
            return
        }
        if (firebaseAuth?.currentUser != null) {
            state = AuthState.SignedIn
        }
    }

    fun signIn(activity: Activity) {
        if (state == AuthState.Connecting || state == AuthState.SignedIn) return
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            state = AuthState.MissingConfiguration
            return
        }
        val pending = firebaseAuth.pendingAuthResult
        val result = pending ?: firebaseAuth.startActivityForSignInWithProvider(
            activity,
            OAuthProvider.newBuilder("github.com", firebaseAuth).build()
        )
        observeResult(result)
    }

    private fun observeResult(result: Task<AuthResult>) {
        state = AuthState.Connecting
        result.addOnCompleteListener { completed ->
            val error = completed.exception as? FirebaseAuthException
            state = when {
                completed.isSuccessful && completed.result.user != null -> AuthState.SignedIn
                completed.isCanceled || error?.errorCode == "ERROR_WEB_CONTEXT_CANCELED" ->
                    AuthState.Cancelled
                else -> AuthState.Failed
            }
        }
    }

    fun signOut() {
        auth?.signOut()
        state = AuthState.Ready
    }
}

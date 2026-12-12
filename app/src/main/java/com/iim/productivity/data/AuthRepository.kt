package com.iim.productivity.data

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.iim.productivity.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest
import java.util.UUID

sealed interface AuthState {
    data object Loading : AuthState
    data object LoggedOut : AuthState
    data class LoggedIn(
        val userId: String,
        val name: String,
        val email: String
    ) : AuthState
}

class AuthRepository(
    context: Context,
    private val supabase: SupabaseClient
) {
    private val prefs = context.getSharedPreferences("iim_auth_prefs", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _authState = MutableStateFlow(initialAuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        scope.launch {
            supabase.auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        val user = status.session.user
                        val userId = user?.id.orEmpty()
                        val email = user?.email.orEmpty()
                        val meta = user?.userMetadata
                        val name = meta?.get("full_name")?.jsonPrimitive?.contentOrNull
                            ?: meta?.get("name")?.jsonPrimitive?.contentOrNull
                            ?: email.substringBefore("@").ifBlank { "User" }

                        if (userId.isNotBlank()) {
                            saveCachedUser(userId, name, email)
                            _authState.value = AuthState.LoggedIn(
                                userId = userId,
                                name = name,
                                email = email
                            )
                        }
                    }

                    is SessionStatus.NotAuthenticated -> {
                        if (!prefs.getBoolean(KEY_LOGGED_IN, false)) {
                            _authState.value = AuthState.LoggedOut
                        }
                    }

                    is SessionStatus.Initializing -> {
                        // Keep cached state if already logged in so offline launch doesn't flicker
                    }

                    is SessionStatus.RefreshFailure -> {
                        // Never log out the user when offline or refresh fails
                        loadCachedUser()?.let { _authState.value = it }
                    }
                }
            }
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<Unit> {
        return try {
            val rawNonce = UUID.randomUUID().toString()
            val hashedNonce = sha256Hex(rawNonce)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .setNonce(hashedNonce)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                supabase.auth.signInWith(IDToken) {
                    provider = Google
                    idToken = googleCredential.idToken
                    nonce = rawNonce
                }
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Unexpected credential type."))
            }
        } catch (_: GetCredentialCancellationException) {
            Result.failure(IllegalStateException("Sign-in cancelled."))
        } catch (_: NoCredentialException) {
            Result.failure(
                IllegalStateException(
                    "No Google account found on this device or test user not added in Google Cloud."
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        clearCachedUser()
        _authState.value = AuthState.LoggedOut
        try {
            supabase.auth.signOut()
        } catch (_: Exception) {
            // Local logout already completed
        }
    }

    private fun initialAuthState(): AuthState {
        return loadCachedUser() ?: AuthState.Loading
    }

    private fun saveCachedUser(userId: String, name: String, email: String) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .apply()
    }

    private fun loadCachedUser(): AuthState.LoggedIn? {
        if (!prefs.getBoolean(KEY_LOGGED_IN, false)) return null
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        val name = prefs.getString(KEY_USER_NAME, null) ?: "User"
        val email = prefs.getString(KEY_USER_EMAIL, null) ?: ""
        return AuthState.LoggedIn(userId = userId, name = name, email = email)
    }

    private fun clearCachedUser() {
        prefs.edit().clear().apply()
    }

    private fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_EMAIL = "user_email"
    }
}

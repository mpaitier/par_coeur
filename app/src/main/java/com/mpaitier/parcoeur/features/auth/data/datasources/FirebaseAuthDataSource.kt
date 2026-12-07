package com.mpaitier.parcoeur.features.auth.data.datasources

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.mpaitier.parcoeur.features.auth.data.models.UserModel
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(private val auth: FirebaseAuth) : AuthDataSource {
    // Starts with the user Firebase restored from the disk, so the app knows
    // right away whether someone is signed in
    private val user = MutableStateFlow(auth.currentUser?.toModel())

    override val currentUser: StateFlow<UserModel?> = user.asStateFlow()

    init {
        // Only called on sign in and sign out: changes to the account itself
        // (a linked password...) are pushed by hand with refreshUser()
        auth.addAuthStateListener { user.value = it.currentUser?.toModel() }
    }

    override suspend fun signInWithEmail(email: String, password: String): UserModel = firebaseCall {
        auth.signInWithEmailAndPassword(email, password).await().user.requireModel()
    }

    override suspend fun signUpWithEmail(email: String, password: String): UserModel = firebaseCall {
        val created = checkNotNull(auth.createUserWithEmailAndPassword(email, password).await().user)
        // Until the address is verified, a sign in with Google on the same
        // address would replace the password
        created.sendEmailVerification().await()
        created.toModel()
    }

    override suspend fun signInWithGoogle(idToken: String): UserModel = firebaseCall {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).await().user.requireModel()
    }

    override suspend fun linkPassword(password: String) = firebaseCall {
        val current = requireUser()
        val email = checkNotNull(current.email) { "The account has no email" }
        current.linkWithCredential(EmailAuthProvider.getCredential(email, password)).await()
        refreshUser()
    }

    override suspend fun sendPasswordReset(email: String) = firebaseCall {
        auth.sendPasswordResetEmail(email).await()
        Unit
    }

    override fun signOut() = auth.signOut()

    override suspend fun reloadUser() = firebaseCall {
        requireUser().reload().await()
        refreshUser()
    }

    override suspend fun sendEmailVerification() = firebaseCall {
        requireUser().sendEmailVerification().await()
        Unit
    }

    override suspend fun reauthenticateWithPassword(password: String) = firebaseCall {
        val current = requireUser()
        val email = checkNotNull(current.email) { "The account has no email" }
        current.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
        Unit
    }

    override suspend fun reauthenticateWithGoogle(idToken: String) = firebaseCall {
        requireUser().reauthenticate(GoogleAuthProvider.getCredential(idToken, null)).await()
        Unit
    }

    // The auth state listener then pushes null: the app goes back to the sign in
    override suspend fun deleteUser() = firebaseCall {
        requireUser().delete().await()
        Unit
    }

    private fun requireUser(): FirebaseUser = checkNotNull(auth.currentUser) { "No signed-in user" }

    private fun refreshUser() {
        user.value = auth.currentUser?.toModel()
    }
}

private fun FirebaseUser.toModel() = UserModel(
    id = uid,
    email = email,
    isEmailVerified = isEmailVerified,
    providerIds = providerData.map { it.providerId }
)

private fun FirebaseUser?.requireModel(): UserModel = checkNotNull(this) { "Firebase returned no user" }.toModel()

// Runs a Firebase call and turns its exceptions into the errors of the domain
private suspend fun <T> firebaseCall(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    throw AuthException(e.toAuthError(), e)
}

private fun Exception.toAuthError(): AuthError = when (this) {
    // Subclass of FirebaseAuthInvalidCredentialsException: must come first
    is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD

    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") AuthError.INVALID_EMAIL else AuthError.INVALID_CREDENTIALS

    is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS

    is FirebaseAuthUserCollisionException -> AuthError.EMAIL_ALREADY_USED

    is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS

    is FirebaseNetworkException -> AuthError.NETWORK

    else -> AuthError.UNKNOWN
}

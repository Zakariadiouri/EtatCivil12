package com.morocco.etatcivil.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.model.User
import kotlinx.coroutines.tasks.await
import timber.log.Timber

/**
 * Repository handling all Firebase Authentication operations.
 * Follows the Repository pattern to abstract data sources from ViewModels.
 */
class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = auth.currentUser != null

    suspend fun login(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Resource.Success(result.user!!)
        } catch (e: Exception) {
            Timber.e(e, "Login failed")
            Resource.Error(e.localizedMessage ?: "Erreur de connexion", e)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        displayName: String,
        phoneNumber: String
    ): Resource<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            // Save user profile to Firestore
            val user = User(
                uid = firebaseUser.uid,
                email = email,
                displayName = displayName,
                phoneNumber = phoneNumber,
                isAdmin = false
            )
            usersCollection.document(firebaseUser.uid).set(user).await()

            Resource.Success(firebaseUser)
        } catch (e: Exception) {
            Timber.e(e, "Registration failed")
            Resource.Error(e.localizedMessage ?: "Erreur d'inscription", e)
        }
    }

    suspend fun getUserProfile(uid: String): Resource<User> {
        return try {
            val doc = usersCollection.document(uid).get().await()
            val user = doc.toObject(User::class.java)
            if (user != null) Resource.Success(user)
            else Resource.Error("Utilisateur introuvable")
        } catch (e: Exception) {
            Timber.e(e, "Get user profile failed")
            Resource.Error(e.localizedMessage ?: "Erreur profil", e)
        }
    }

    suspend fun isAdmin(uid: String): Boolean {
        return try {
            val doc = usersCollection.document(uid).get().await()
            doc.getBoolean("isAdmin") ?: false
        } catch (e: Exception) {
            false
        }
    }

    fun logout() {
        auth.signOut()
    }

    suspend fun resetPassword(email: String): Resource<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Erreur réinitialisation", e)
        }
    }
}

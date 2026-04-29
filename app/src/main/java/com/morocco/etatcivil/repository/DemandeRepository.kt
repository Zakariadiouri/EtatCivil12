package com.morocco.etatcivil.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.morocco.etatcivil.model.Demande
import com.morocco.etatcivil.model.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import java.util.UUID

/**
 * Repository for all Firestore operations on the 'demandes' collection.
 * Provides real-time Flow updates and CRUD operations.
 */
class DemandeRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val demandesCollection = firestore.collection("demandes")

    /**
     * Returns a real-time Flow of demandes for the current user.
     */
    fun getMyDemandes(): Flow<Resource<List<Demande>>> = callbackFlow {
        trySend(Resource.Loading)
        val userId = auth.currentUser?.uid ?: run {
            trySend(Resource.Error("Non authentifié"))
            close()
            return@callbackFlow
        }

        val listener = demandesCollection
            .whereEqualTo("userId", userId)
            //.orderBy("dateDemande", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Erreur Firestore"))
                    return@addSnapshotListener
                }
                val demandes = snapshot?.toObjects(Demande::class.java) ?: emptyList()
                trySend(Resource.Success(demandes))
            }

        awaitClose { listener.remove() }
    }

    /**
     * Returns a real-time Flow of ALL demandes (admin only).
     */
    fun getAllDemandes(): Flow<Resource<List<Demande>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = demandesCollection
            .orderBy("dateDemande", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Erreur Firestore"))
                    return@addSnapshotListener
                }
                val demandes = snapshot?.toObjects(Demande::class.java) ?: emptyList()
                trySend(Resource.Success(demandes))
            }
        awaitClose { listener.remove() }
    }

    /**
     * Creates a new demande document in Firestore.
     */
    suspend fun createDemande(demande: Demande): Resource<String> {
        return try {
            val docRef = demandesCollection.add(demande).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Timber.e(e, "Create demande failed")
            Resource.Error(e.localizedMessage ?: "Erreur création demande", e)
        }
    }

    /**
     * Fetches a single demande by ID.
     */
    suspend fun getDemandeById(id: String): Resource<Demande> {
        return try {
            val doc = demandesCollection.document(id).get().await()
            val demande = doc.toObject(Demande::class.java)
            if (demande != null) Resource.Success(demande)
            else Resource.Error("Demande introuvable")
        } catch (e: Exception) {
            Timber.e(e, "Get demande failed")
            Resource.Error(e.localizedMessage ?: "Erreur lecture", e)
        }
    }

    /**
     * Updates the statut field of a demande (admin operation).
     */
    suspend fun updateStatut(
        id: String,
        statut: String,
        commentaire: String = ""
    ): Resource<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "statut" to statut,
                "dateTraitement" to com.google.firebase.Timestamp.now()
            )
            if (commentaire.isNotBlank()) updates["commentaireAdmin"] = commentaire
            demandesCollection.document(id).update(updates).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Update statut failed")
            Resource.Error(e.localizedMessage ?: "Erreur mise à jour", e)
        }
    }

    /**
     * Uploads a CIN image to Firebase Storage and returns the download URL.
     */
    suspend fun uploadCinImage(uri: Uri): Resource<String> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Non authentifié")
            val fileName = "cin_${userId}_${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference.child("cin_images/$fileName")

            storageRef.putFile(uri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            Resource.Success(downloadUrl.toString())
        } catch (e: Exception) {
            Timber.e(e, "Upload CIN failed")
            Resource.Error(e.localizedMessage ?: "Erreur upload image", e)
        }
    }

    suspend fun getAdminStats(): Resource<Map<String, Int>> {
        return try {
            val snapshot = demandesCollection.get().await()
            val demandes = snapshot.toObjects(Demande::class.java)
            val stats = mapOf(
                "total" to demandes.size,
                "en_attente" to demandes.count { it.statut == "en_attente" },
                "en_cours" to demandes.count { it.statut == "en_cours" },
                "validee" to demandes.count { it.statut == "validee" },
                "rejetee" to demandes.count { it.statut == "rejetee" }
            )
            Resource.Success(stats)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Erreur stats")
        }
    }
}

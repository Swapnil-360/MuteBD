package com.swap.mutebd.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class ZoneRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun zonesCollectionPath(uid: String) = "zones/$uid/silent_zones"

    fun observeZones(): Flow<List<SilentZone>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = db.collection(zonesCollectionPath(uid))
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val zones = snap?.documents?.mapNotNull { d ->
                    d.toObject(SilentZone::class.java)?.copy(id = d.id)
                } ?: emptyList()
                trySend(zones)
            }
        awaitClose { reg.remove() }
    }

    suspend fun upsertZone(zone: SilentZone) {
        val uid = auth.currentUser?.uid ?: return
        val col = db.collection(zonesCollectionPath(uid))
        if (zone.id.isBlank()) {
            col.add(zone.copy(id = ""))
        } else {
            col.document(zone.id).set(zone)
        }
    }

    suspend fun deleteZone(id: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection(zonesCollectionPath(uid)).document(id).delete()
    }
}



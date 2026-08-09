package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import com.google.firebase.firestore.Query

class EsportsRepository {
    private val auth by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }
    
    private val db by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    fun getCurrentUserId(): String? = auth?.currentUser?.uid

    suspend fun getUserProfile(uid: String): User? {
        val dbInstance = db ?: return null
        return try {
            val snapshot = dbInstance.collection("users").document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun getMatches(status: String? = null): Flow<List<Match>> = callbackFlow {
        val dbInstance = db
        if (dbInstance == null) {
            close()
            return@callbackFlow
        }
        var query: Query = dbInstance.collection("matches")
        if (status != null) {
            query = query.whereEqualTo("status", status)
        }
        
        val subscription = query.addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                val matches = snapshot.toObjects(Match::class.java)
                trySend(matches)
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun getMatchDetails(matchId: String): Match? {
        val dbInstance = db ?: return null
        return try {
            val snapshot = dbInstance.collection("matches").document(matchId).get().await()
            snapshot.toObject(Match::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun joinMatch(matchId: String, ignName: String): Result<Unit> {
        val uid = getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
        val dbInstance = db ?: return Result.failure(Exception("Database not initialized"))
        
        return try {
            dbInstance.runTransaction { transaction ->
                val userRef = dbInstance.collection("users").document(uid)
                val matchRef = dbInstance.collection("matches").document(matchId)
                
                val userSnapshot = transaction.get(userRef)
                val matchSnapshot = transaction.get(matchRef)
                
                val user = userSnapshot.toObject(User::class.java) ?: throw Exception("User not found")
                val match = matchSnapshot.toObject(Match::class.java) ?: throw Exception("Match not found")
                
                if (user.wallet_coins < match.entry_fee) {
                    throw Exception("Insufficient balance")
                }
                
                if (match.joined_count >= match.max_slots) {
                    throw Exception("Match is full")
                }
                
                // Deduct coins
                transaction.update(userRef, "wallet_coins", user.wallet_coins - match.entry_fee)
                
                // Update match count
                transaction.update(matchRef, "joined_count", match.joined_count + 1)
                
                // Add participant
                val participantRef = matchRef.collection("participants").document(uid)
                val participant = Participant(
                    user_id = uid,
                    ign_name = ignName,
                    slot_number = match.joined_count + 1,
                    joined_at = com.google.firebase.Timestamp.now()
                )
                transaction.set(participantRef, participant)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun requestWithdrawal(upiId: String, amount: Double): Result<Unit> {
        val uid = getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
        val dbInstance = db ?: return Result.failure(Exception("Database not initialized"))
        
        return try {
            dbInstance.runTransaction { transaction ->
                val userRef = dbInstance.collection("users").document(uid)
                val userSnapshot = transaction.get(userRef)
                val user = userSnapshot.toObject(User::class.java) ?: throw Exception("User not found")
                
                if (user.win_coins < amount) {
                    throw Exception("Insufficient winning balance")
                }
                
                // Deduct win coins
                transaction.update(userRef, "win_coins", user.win_coins - amount)
                
                // Create transaction record
                val txRef = dbInstance.collection("transactions").document()
                val tx = Transaction(
                    transaction_id = txRef.id,
                    user_id = uid,
                    type = "WITHDRAW",
                    amount = amount,
                    payout_method = "UPI",
                    upi_id = upiId,
                    status = "PENDING",
                    timestamp = com.google.firebase.Timestamp.now()
                )
                transaction.set(txRef, tx)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

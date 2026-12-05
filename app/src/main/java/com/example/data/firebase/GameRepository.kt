package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AdminGrant
import com.example.data.model.BikeMod
import com.example.data.model.EngineType
import com.example.data.model.ExhaustType
import com.example.data.model.PaintType
import com.example.data.model.PlayerProfile
import com.example.data.model.PublicPlayer
import com.example.data.model.RimType
import com.example.data.model.TireType
import com.example.data.model.WorldConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Harus login Google terlebih dahulu.")

    fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createInitialProfile(
        userId: String,
        username: String,
        email: String
    ): Result<Unit> {
        val cleanUsername = username.trim().take(24)
        val usernameKey = cleanUsername.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            require(cleanUsername.length in 3..24) { "Username harus 3-24 karakter" }

            // Check username availability
            val dirRef = db.collection("username_directory").document(usernameKey)
            val existingDir = dirRef.get().await()
            if (existingDir.exists() && existingDir.getString("ownerUid") != uid) {
                return Result.failure(IllegalArgumentException("Username sudah dipakai pemain lain."))
            }

            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            val profilePayload = mapOf(
                "userId" to uid,
                "username" to cleanUsername,
                "email" to email.ifBlank { "player@dragdrive.id" }.take(160),
                "money" to 10_000L,
                "hp" to 100L,
                "hasSim" to false,
                "hasStnk" to false,
                "hasPajak" to false,
                "selectedBikeId" to "mia_starter",
                "ownedBikes" to listOf("mia_starter"),
                "completedMainQuests" to emptyList<String>(),
                "completedSideQuests" to emptyList<String>(),
                "redeemedCodes" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(userRef, profilePayload)

            if (!existingDir.exists()) {
                batch.set(
                    dirRef,
                    mapOf(
                        "ownerUid" to uid,
                        "username" to cleanUsername,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val starterModRef = userRef.collection("bike_mods").document("mia_starter")
            batch.set(
                starterModRef,
                mapOf(
                    "userId" to uid,
                    "bikeId" to "mia_starter",
                    "exhaust" to ExhaustType.STOCK.name,
                    "rim" to RimType.STOCK.name,
                    "paint" to PaintType.DEFAULT.name,
                    "engine" to EngineType.STOCK.name,
                    "nosInstalled" to false,
                    "tire" to TireType.STREET.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(userId: String, fields: Map<String, Any>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Hanya pemilik akun yang boleh mengubah profil." }
            val safeUpdates = fields.toMutableMap().apply {
                remove("userId")
                remove("email")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeBikeMods(userId: String): Flow<Map<String, BikeMod>> = flow {
        val path = "users/$userId/bike_mods"
        emitAll(
            db.collection("users").document(userId).collection("bike_mods")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BikeMod::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.bikeId }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveBikeMod(userId: String, mod: BikeMod): Result<Unit> {
        val path = "users/$userId/bike_mods/${mod.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("bike_mods").document(mod.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "exhaust" to mod.exhaust,
                        "rim" to mod.rim,
                        "paint" to mod.paint,
                        "engine" to mod.engine,
                        "nosInstalled" to mod.nosInstalled,
                        "tire" to mod.tire,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "bikeId" to mod.bikeId,
                        "exhaust" to mod.exhaust,
                        "rim" to mod.rim,
                        "paint" to mod.paint,
                        "engine" to mod.engine,
                        "nosInstalled" to mod.nosInstalled,
                        "tire" to mod.tire,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeOnlinePlayers(): Flow<List<PublicPlayer>> = flow {
        val path = "public_players"
        emitAll(
            db.collection(path)
                .whereEqualTo("online", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PublicPlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertPublicPresence(
        userId: String,
        username: String,
        bikeId: String,
        posX: Float,
        posY: Float,
        posZ: Float,
        heading: Float,
        speedKmh: Float,
        bodyScale: Float,
        online: Boolean,
        canWriteAdminBadge: Boolean
    ): Result<Unit> {
        val path = "public_players/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "userId" to uid,
                "username" to username.take(24).ifBlank { "Pembalap" },
                "bikeId" to bikeId,
                "posX" to posX.toDouble(),
                "posY" to posY.toDouble(),
                "posZ" to posZ.toDouble(),
                "heading" to heading.toDouble(),
                "speedKmh" to speedKmh.toDouble(),
                "bodyScale" to bodyScale.toDouble().coerceIn(0.5, 5.0),
                "online" to online,
                "adminBadge" to canWriteAdminBadge,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("public_players").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setOffline(userId: String): Result<Unit> {
        val path = "public_players/$userId"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            if (uid != userId) return Result.success(Unit)
            val docRef = db.collection("public_players").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "online" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeWorldConfig(): Flow<WorldConfig?> = flow {
        val path = "world_config/update_schedule"
        emitAll(
            db.collection("world_config").document("update_schedule")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(WorldConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateWorldSchedule(title: String, targetEpochMillis: Long): Result<Unit> {
        val path = "world_config/update_schedule"
        return try {
            val uid = requireUserId()
            val ref = db.collection("world_config").document("update_schedule")
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "updateTitle" to title.trim().take(80),
                        "targetEpochMillis" to targetEpochMillis,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "updateTitle" to title.trim().take(80),
                        "targetEpochMillis" to targetEpochMillis,
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeMyGrants(userId: String): Flow<List<AdminGrant>> = flow {
        val path = "admin_grants"
        emitAll(
            db.collection(path)
                .whereEqualTo("targetUid", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AdminGrant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.claimed }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun claimGrant(userId: String, grant: AdminGrant): Result<Unit> {
        val grantPath = "admin_grants/${grant.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId && grant.targetUid == uid)
            db.runBatch { batch ->
                batch.update(
                    db.collection("admin_grants").document(grant.id),
                    mapOf("claimed" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "money" to FieldValue.increment(grant.amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, grantPath)
            Result.failure(e)
        }
    }

    suspend fun grantMoneyByUsername(
        ownUsername: String,
        targetUsername: String,
        amount: Long
    ): Result<String> {
        val cleanTarget = targetUsername.trim()
        val key = cleanTarget.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
        val path = "admin_grants"
        return try {
            val uid = requireUserId()
            require(cleanTarget.length >= 3) { "Username tujuan minimal 3 karakter." }
            require(amount in 1L..50_000_000L) { "Nominal harus Rp 1 - Rp 50.000.000." }

            // If targeting self, update directly!
            if (cleanTarget.equals(ownUsername, ignoreCase = true)) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "money" to FieldValue.increment(amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                return Result.success("Berhasil menambahkan Rp $amount ke akun $cleanTarget!")
            }

            val dirDoc = db.collection("username_directory").document(key).get().await()
            if (!dirDoc.exists()) {
                return Result.failure(IllegalArgumentException("Username '$cleanTarget' tidak ditemukan di server."))
            }
            val targetUid = dirDoc.getString("ownerUid")
                ?: return Result.failure(IllegalArgumentException("Data UID untuk '$cleanTarget' kosong."))

            val grantRef = db.collection("admin_grants").document()
            grantRef.set(
                mapOf(
                    "targetUid" to targetUid,
                    "targetUsername" to (dirDoc.getString("username") ?: cleanTarget),
                    "amount" to amount,
                    "grantedByUid" to uid,
                    "claimed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("Terkirim Rp $amount ke $cleanTarget!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}

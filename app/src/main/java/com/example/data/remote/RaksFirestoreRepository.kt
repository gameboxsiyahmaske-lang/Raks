package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.data.local.ReminderConfigDao
import com.example.data.local.ReminderConfigEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

class RaksFirestoreRepository(
    private val db: FirebaseFirestore,
    private val reminderDao: ReminderConfigDao,
    private val appContext: Context
) {
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Devam etmek için Google ile giriş yapmalısınız.")
    }

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("sinasitokerr.is@gmail.com", ignoreCase = true) && user.isEmailVerified
    }

    fun observeReminders(): Flow<Map<String, Int>> =
        reminderDao.observeAll().map { list ->
            list.associate { it.appointmentId to it.minutesBefore }
        }

    suspend fun setReminderConfig(appointmentId: String, minutesBefore: Int?) {
        if (minutesBefore == null) {
            reminderDao.deleteByAppointmentId(appointmentId)
        } else {
            reminderDao.upsert(ReminderConfigEntity(appointmentId, minutesBefore))
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileModel?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Kullanıcı kimliği uyuşmuyor." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileModel::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeStaff(): Flow<List<StaffModel>> = flow {
        val uid = requireUserId()
        val path = "staff"
        emitAll(
            db.collection(path)
                .whereEqualTo("shopId", StaffModel.SHOP_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StaffModel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAppointments(): Flow<List<AppointmentModel>> = flow {
        val uid = requireUserId()
        val path = "appointments"
        emitAll(
            db.collection(path)
                .whereEqualTo("shopId", StaffModel.SHOP_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppointmentModel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.startEpochMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBarberBlocks(): Flow<List<BarberBlockModel>> = flow {
        val uid = requireUserId()
        val path = "barber_blocks"
        emitAll(
            db.collection(path)
                .whereEqualTo("shopId", StaffModel.SHOP_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BarberBlockModel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeShopSettings(): Flow<ShopSettingsModel?> = flow {
        val uid = requireUserId()
        val path = "shop_settings/${StaffModel.SHOP_ID}"
        emitAll(
            db.collection("shop_settings").document(StaffModel.SHOP_ID)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ShopSettingsModel::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfileInitialized(defaultFullName: String): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to defaultFullName.trim().take(80),
                    "preferredHairStyle" to "Fade",
                    "preferredBeardStyle" to "Ustura tıraşı",
                    "visitCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun ensureDefaultStaffSeeded(): Result<Unit> {
        val path = "staff"
        return try {
            val uid = requireUserId()
            val existing = db.collection(path)
                .whereEqualTo("shopId", StaffModel.SHOP_ID)
                .limit(1)
                .get()
                .await()
            if (existing.isEmpty) {
                val batch = db.batch()
                val recepRef = db.collection(path).document("recep_usta")
                val personel2Ref = db.collection(path).document("personel_2")
                batch.set(
                    recepRef,
                    mapOf(
                        "shopId" to StaffModel.SHOP_ID,
                        "name" to "Recep",
                        "role" to "Kurucu Usta Berber",
                        "workingHours" to "09:00 - 23:00",
                        "active" to true,
                        "createdByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    personel2Ref,
                    mapOf(
                        "shopId" to StaffModel.SHOP_ID,
                        "name" to "Personel 2",
                        "role" to "Fade & Sakal Uzmanı",
                        "workingHours" to "10:00 - 22:00",
                        "active" to true,
                        "createdByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun bookAppointmentTransactional(
        appointment: AppointmentModel,
        phone: String
    ): Result<AppointmentModel> {
        var path = "appointments"
        return try {
            val uid = requireUserId()
            val trimmedName = appointment.customerName.trim()
            require(trimmedName.length in 3..80) { "Lütfen geçerli bir Ad Soyad yazın (en az 3 karakter)." }
            require(trimmedName.split(Regex("\\s+")).size >= 2) {
                "Lütfen hem adınızı hem soyadınızı yazın (ör. Ahmet Yılmaz)."
            }
            require(appointment.startEpochMillis > System.currentTimeMillis()) {
                "Geçmiş bir saat için randevu alınamaz."
            }

            val lockId = "${appointment.staffId}_${appointment.dateIso}_${appointment.timeSlot.replace(":", "")}"
            val lockRef = db.collection("slot_locks").document(lockId)
            val blockId = "blk_$lockId"
            val blockRef = db.collection("barber_blocks").document(blockId)
            val apptRef = db.collection("appointments").document()
            path = apptRef.path

            db.runTransaction { tx ->
                val blockSnap = tx.get(blockRef)
                if (blockSnap.exists()) {
                    throw IllegalStateException("Bu saat berber tarafından mola/kapalı olarak işaretlenmiş.")
                }

                val lockSnap = tx.get(lockRef)
                val lockStatus = lockSnap.getString("status")
                if (lockSnap.exists() && lockStatus == AppointmentModel.STATUS_CONFIRMED) {
                    val existingName = lockSnap.getString("customerName") ?: "başka bir müşteri"
                    throw IllegalStateException("Bu saat az önce $existingName tarafından alındı.")
                }

                val apptPayload = mapOf(
                    "shopId" to StaffModel.SHOP_ID,
                    "userId" to uid,
                    "customerName" to trimmedName,
                    "serviceId" to appointment.serviceId,
                    "serviceName" to appointment.serviceName,
                    "priceTl" to appointment.priceTl,
                    "durationMinutes" to appointment.durationMinutes,
                    "hairStyle" to appointment.hairStyle,
                    "beardStyle" to appointment.beardStyle,
                    "staffId" to appointment.staffId,
                    "staffName" to appointment.staffName,
                    "dateIso" to appointment.dateIso,
                    "timeSlot" to appointment.timeSlot,
                    "startEpochMillis" to appointment.startEpochMillis,
                    "note" to appointment.note?.trim()?.take(250)?.ifEmpty { null },
                    "status" to AppointmentModel.STATUS_CONFIRMED,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }

                tx.set(apptRef, apptPayload)

                if (lockSnap.exists()) {
                    tx.update(
                        lockRef,
                        mapOf(
                            "userId" to uid,
                            "appointmentId" to apptRef.id,
                            "customerName" to trimmedName,
                            "status" to AppointmentModel.STATUS_CONFIRMED,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        lockRef,
                        mapOf(
                            "shopId" to StaffModel.SHOP_ID,
                            "userId" to uid,
                            "appointmentId" to apptRef.id,
                            "customerName" to trimmedName,
                            "staffId" to appointment.staffId,
                            "dateIso" to appointment.dateIso,
                            "timeSlot" to appointment.timeSlot,
                            "status" to AppointmentModel.STATUS_CONFIRMED,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                // Update private user profile & increment visit count
                val userRef = db.collection("users").document(uid)
                val userSnap = tx.get(userRef)
                val cleanPhone = phone.trim().take(30).ifEmpty { null }
                if (userSnap.exists()) {
                    val userUpdate = mutableMapOf<String, Any>(
                        "fullName" to trimmedName,
                        "preferredHairStyle" to appointment.hairStyle,
                        "preferredBeardStyle" to if (appointment.beardStyle == "—") "Ustura tıraşı" else appointment.beardStyle,
                        "favoriteStaffId" to appointment.staffId,
                        "visitCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (cleanPhone != null) userUpdate["phone"] = cleanPhone
                    tx.update(userRef, userUpdate)
                } else {
                    val userCreate = mapOf(
                        "userId" to uid,
                        "fullName" to trimmedName,
                        "phone" to cleanPhone,
                        "preferredHairStyle" to appointment.hairStyle,
                        "preferredBeardStyle" to if (appointment.beardStyle == "—") "Ustura tıraşı" else appointment.beardStyle,
                        "favoriteStaffId" to appointment.staffId,
                        "visitCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    tx.set(userRef, userCreate)
                }
            }.await()

            Result.success(appointment.copy(id = apptRef.id, userId = uid, customerName = trimmedName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelAppointmentTransactional(appointment: AppointmentModel): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            val uid = requireUserId()
            require(appointment.id.isNotBlank()) { "Randevu kimliği bulunamadı." }
            val canCancelPermission = appointment.userId == uid || isCurrentUserAdmin()
            require(canCancelPermission) { "Sadece kendi randevunuzu iptal edebilirsiniz." }
            val remaining = appointment.startEpochMillis - System.currentTimeMillis()
            require(remaining >= 60 * 60 * 1000L) {
                "Randevuya 1 saatten az kaldığı için iptal edilemez."
            }

            val apptRef = db.collection("appointments").document(appointment.id)
            val lockId = "${appointment.staffId}_${appointment.dateIso}_${appointment.timeSlot.replace(":", "")}"
            val lockRef = db.collection("slot_locks").document(lockId)

            db.runTransaction { tx ->
                val apptSnap = tx.get(apptRef)
                val lockSnap = tx.get(lockRef)
                if (!apptSnap.exists()) throw IllegalStateException("Randevu bulunamadı.")
                if (apptSnap.getString("status") == AppointmentModel.STATUS_CANCELLED) {
                    throw IllegalStateException("Bu randevu zaten iptal edilmiş.")
                }

                tx.update(
                    apptRef,
                    mapOf(
                        "status" to AppointmentModel.STATUS_CANCELLED,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (lockSnap.exists() &&
                    lockSnap.getString("appointmentId") == appointment.id &&
                    lockSnap.getString("status") == AppointmentModel.STATUS_CONFIRMED
                ) {
                    tx.update(
                        lockRef,
                        mapOf(
                            "status" to AppointmentModel.STATUS_CANCELLED,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()

            reminderDao.deleteByAppointmentId(appointment.id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStaff(
        name: String,
        role: String,
        workingHours: String,
        photoUri: Uri?
    ): Result<Unit> {
        var path = "staff"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            require(cleanName.isNotEmpty() && cleanName.length <= 60) {
                "Lütfen geçerli bir personel adı yazın."
            }
            val cleanRole = role.trim().ifEmpty { "Usta Berber" }.take(60)
            val cleanHours = workingHours.trim().ifEmpty { "09:00 - 23:00" }.take(40)
            val encodedPhoto = photoUri?.let { encodePhotoBase64(it) }

            val docId = "stf_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val docRef = db.collection("staff").document(docId)
            path = docRef.path

            val payload = mapOf(
                "shopId" to StaffModel.SHOP_ID,
                "name" to cleanName,
                "role" to cleanRole,
                "workingHours" to cleanHours,
                "photoBase64" to encodedPhoto,
                "active" to true,
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStaffPhoto(staff: StaffModel, photoUri: Uri): Result<Unit> {
        val path = "staff/${staff.id}"
        return try {
            requireUserId()
            val encoded = encodePhotoBase64(photoUri)
                ?: throw IllegalStateException("Fotoğraf işlenemedi.")
            db.collection("staff").document(staff.id)
                .update(
                    mapOf(
                        "photoBase64" to encoded,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStaffActive(staff: StaffModel, totalStaffCount: Int): Result<Unit> {
        val path = "staff/${staff.id}"
        return try {
            requireUserId()
            if (staff.active && totalStaffCount <= 1) {
                throw IllegalStateException("En az 1 personel kalmalı.")
            }
            db.collection("staff").document(staff.id)
                .update(
                    mapOf(
                        "active" to !staff.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeStaff(staff: StaffModel, totalStaffCount: Int): Result<Unit> {
        val path = "staff/${staff.id}"
        return try {
            requireUserId()
            if (totalStaffCount <= 1) {
                throw IllegalStateException("En az 1 personel kalmalı. Son personel çıkarılamaz.")
            }
            db.collection("staff").document(staff.id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBarberBreakBlock(
        staff: StaffModel,
        dateIso: String,
        timeSlot: String,
        existingBlock: BarberBlockModel?,
        reason: String = "Mola / Kapalı"
    ): Result<Unit> {
        val blockId = "blk_${staff.id}_${dateIso}_${timeSlot.replace(":", "")}"
        val path = "barber_blocks/$blockId"
        return try {
            val uid = requireUserId()
            if (existingBlock != null) {
                db.collection("barber_blocks").document(existingBlock.id).delete().await()
            } else {
                db.collection("barber_blocks").document(blockId)
                    .set(
                        mapOf(
                            "shopId" to StaffModel.SHOP_ID,
                            "staffId" to staff.id,
                            "staffName" to staff.name,
                            "dateIso" to dateIso,
                            "timeSlot" to timeSlot,
                            "reason" to reason.take(60),
                            "createdByUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveShopSettings(announcement: String, shopOpen: Boolean): Result<Unit> {
        val path = "shop_settings/${StaffModel.SHOP_ID}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("shop_settings").document(StaffModel.SHOP_ID)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "announcement" to announcement.trim().take(200),
                        "shopOpen" to shopOpen,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "shopId" to StaffModel.SHOP_ID,
                        "announcement" to announcement.trim().take(200),
                        "shopOpen" to shopOpen,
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

    private suspend fun encodePhotoBase64(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val original = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@withContext null

            val maxDim = 256
            val scale = minOf(
                maxDim.toFloat() / original.width.coerceAtLeast(1),
                maxDim.toFloat() / original.height.coerceAtLeast(1),
                1f
            )
            val targetW = (original.width * scale).toInt().coerceAtLeast(1)
            val targetH = (original.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(original, targetW, targetH, true)
            } else {
                original
            }

            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 76, baos)
            if (scaled != original) scaled.recycle()
            original.recycle()

            val bytes = baos.toByteArray()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }
}

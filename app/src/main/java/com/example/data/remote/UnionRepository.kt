package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.DefaultUnionData
import com.example.data.model.Complaint
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatus
import com.example.data.model.EmergencyCategory
import com.example.data.model.EmergencyService
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.ServiceApplication
import com.example.data.model.ServiceApplicationStatus
import com.example.data.model.ServiceApplicationType
import com.example.data.model.UnionInfo
import com.example.data.model.UserProfile
import com.example.data.model.WardInfo
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UnionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("ব্যবহারকারী লগইন করা অবস্থায় নেই।")
    }

    fun observeIsAdmin(uid: String, email: String?, isEmailVerified: Boolean): Flow<Boolean> {
        if (uid.isBlank()) return flowOf(false)
        if (email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && isEmailVerified) {
            return flowOf(true)
        }
        return db.collection("admins").document(uid)
            .snapshots()
            .map { it.exists() }
            .catch { error ->
                val unwrapped = unwrapFirestoreError(error)
                if (unwrapped is CancellationException) throw unwrapped
                emit(false)
            }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> {
        if (uid.isBlank()) return flowOf(null)
        val docRef = db.collection("users").document(uid)
        return docRef.snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, docRef.path)
                }
                throw error
            }
    }

    suspend fun ensureUserProfile(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "ইউজার আইডি মেলেনি।" }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "নাগরিক" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email.take(120),
                    "phone" to "",
                    "wardNumber" to 1L,
                    "photoUrl" to photoUrl.take(500),
                    "notificationsEnabled" to true,
                    "prayerAlertsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        uid: String,
        displayName: String,
        phone: String,
        wardNumber: Int,
        notificationsEnabled: Boolean,
        prayerAlertsEnabled: Boolean
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid)
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "নাম খালি রাখা যাবে না।" }
            require(wardNumber in 1..9) { "ওয়ার্ড নম্বর ১ থেকে ৯ এর মধ্যে হতে হবে।" }
            val docRef = db.collection("users").document(uid)
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "phone" to phone.trim().take(20),
                    "wardNumber" to wardNumber.toLong(),
                    "notificationsEnabled" to notificationsEnabled,
                    "prayerAlertsEnabled" to prayerAlertsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedWard(uid: String, wardNumber: Int): Result<Unit> {
        val path = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid)
            require(wardNumber in 1..9)
            db.collection("users").document(uid).update(
                mapOf(
                    "wardNumber" to wardNumber.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Notices ---
    fun observeNotices(isAdmin: Boolean): Flow<List<Notice>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("notices")
        } else {
            db.collection("notices").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Notice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<Notice> { it.pinned }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "notices")
                    }
                    throw error
                }
        )
    }

    suspend fun createNotice(
        title: String,
        body: String,
        category: NoticeCategory,
        pinned: Boolean,
        wardNumber: Int,
        published: Boolean = true
    ): Result<Unit> {
        var path = "notices"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            require(cleanTitle.length in 3..150) { "শিরোনাম ৩ থেকে ১৫০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanBody.length in 5..3000) { "বিস্তারিত কমপক্ষে ৫ অক্ষরের হতে হবে।" }
            require(wardNumber in 0..9)

            val docRef = db.collection("notices").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "category" to category.name,
                    "pinned" to pinned,
                    "wardNumber" to wardNumber.toLong(),
                    "published" to published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNotice(
        noticeId: String,
        title: String,
        body: String,
        category: NoticeCategory,
        pinned: Boolean,
        wardNumber: Int,
        published: Boolean
    ): Result<Unit> {
        val path = "notices/$noticeId"
        return try {
            requireUserId()
            require(noticeId.isNotBlank())
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            require(cleanTitle.length in 3..150) { "শিরোনাম ৩ থেকে ১৫০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanBody.length in 5..3000) { "বিস্তারিত কমপক্ষে ৫ অক্ষরের হতে হবে।" }
            require(wardNumber in 0..9)

            db.collection("notices").document(noticeId).update(
                mapOf(
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "category" to category.name,
                    "pinned" to pinned,
                    "wardNumber" to wardNumber.toLong(),
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> {
        val path = "notices/$noticeId"
        return try {
            requireUserId()
            require(noticeId.isNotBlank())
            db.collection("notices").document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Union & Upazila Info ---
    fun observeUnionInfo(): Flow<UnionInfo> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("unionInfo")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UnionInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull() ?: DefaultUnionData.defaultUnionInfo
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "unionInfo")
                    }
                    throw error
                }
        )
    }

    suspend fun saveUnionInfo(info: UnionInfo): Result<Unit> {
        val path = "unionInfo/main"
        return try {
            val uid = requireUserId()
            require(info.unionName.trim().isNotEmpty()) { "ইউনিয়নের নাম আবশ্যক।" }
            require(info.chairmanName.trim().isNotEmpty()) { "চেয়ারম্যানের নাম আবশ্যক।" }
            require(info.secretaryName.trim().isNotEmpty()) { "সচিবের নাম আবশ্যক।" }

            val payload = mapOf(
                "unionName" to info.unionName.trim().take(120),
                "upazilaName" to info.upazilaName.trim().ifBlank { "মতলব দক্ষিণ উপজেলা" }.take(120),
                "districtName" to info.districtName.trim().ifBlank { "চাঁদপুর জেলা" }.take(120),
                "divisionName" to info.divisionName.trim().take(120),
                "chairmanName" to info.chairmanName.trim().take(100),
                "chairmanPhone" to info.chairmanPhone.trim().take(25),
                "secretaryName" to info.secretaryName.trim().take(100),
                "secretaryPhone" to info.secretaryPhone.trim().take(25),
                "unoName" to info.unoName.trim().take(100),
                "unoPhone" to info.unoPhone.trim().take(25),
                "areaSqKm" to info.areaSqKm.trim().take(40),
                "population" to info.population.trim().take(40),
                "totalVillages" to info.totalVillages.coerceIn(1L, 500L),
                "officeAddress" to info.officeAddress.trim().take(300),
                "officeHours" to info.officeHours.trim().take(120),
                "description" to info.description.trim().take(3000),
                "published" to true,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val docRef = db.collection("unionInfo").document("main")
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Wards (1-9) ---
    fun observeWards(): Flow<List<WardInfo>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("wards")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    val remote = snap.toObjects(WardInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.wardNumber }
                    DefaultUnionData.defaultWards.map { fallback ->
                        remote[fallback.wardNumber] ?: fallback
                    }.sortedBy { it.wardNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "wards")
                    }
                    throw error
                }
        )
    }

    suspend fun saveWardInfo(ward: WardInfo): Result<Unit> {
        val docId = "ward_${ward.wardNumber}"
        val path = "wards/$docId"
        return try {
            requireUserId()
            require(ward.wardNumber in 1L..9L)
            require(ward.memberName.trim().isNotEmpty()) { "সদস্যের নাম আবশ্যক।" }
            val docRef = db.collection("wards").document(docId)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "title" to ward.title.trim().take(100),
                        "villages" to ward.villages.trim().take(500),
                        "memberName" to ward.memberName.trim().take(100),
                        "memberPhone" to ward.memberPhone.trim().take(25),
                        "femaleMemberName" to ward.femaleMemberName.trim().take(100),
                        "femaleMemberPhone" to ward.femaleMemberPhone.trim().take(25),
                        "gramPoliceName" to ward.gramPoliceName.trim().take(100),
                        "gramPolicePhone" to ward.gramPolicePhone.trim().take(25),
                        "landmarks" to ward.landmarks.trim().take(500),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "wardNumber" to ward.wardNumber,
                        "title" to ward.title.trim().take(100),
                        "villages" to ward.villages.trim().take(500),
                        "memberName" to ward.memberName.trim().take(100),
                        "memberPhone" to ward.memberPhone.trim().take(25),
                        "femaleMemberName" to ward.femaleMemberName.trim().take(100),
                        "femaleMemberPhone" to ward.femaleMemberPhone.trim().take(25),
                        "gramPoliceName" to ward.gramPoliceName.trim().take(100),
                        "gramPolicePhone" to ward.gramPolicePhone.trim().take(25),
                        "landmarks" to ward.landmarks.trim().take(500),
                        "published" to true,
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

    // --- Emergency Services ---
    fun observeEmergencyServices(): Flow<List<EmergencyService>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("emergencyServices")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    val remote = snap.toObjects(
                        EmergencyService::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (remote.isEmpty()) {
                        DefaultUnionData.defaultEmergencyServices
                    } else {
                        val remoteIds = remote.map { it.id }.toSet()
                        remote + DefaultUnionData.defaultEmergencyServices.filterNot { it.id in remoteIds }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(
                            firestoreError ?: error,
                            OperationType.LIST,
                            "emergencyServices"
                        )
                    }
                    throw error
                }
        )
    }

    suspend fun createEmergencyService(
        title: String,
        category: EmergencyCategory,
        phone: String,
        location: String,
        available24x7: Boolean
    ): Result<Unit> {
        var path = "emergencyServices"
        return try {
            requireUserId()
            require(title.trim().isNotEmpty()) { "সেবার নাম আবশ্যক।" }
            require(phone.trim().isNotEmpty()) { "ফোন নম্বর আবশ্যক।" }
            val docRef = db.collection("emergencyServices").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "category" to category.name,
                    "phone" to phone.trim().take(25),
                    "location" to location.trim().take(200),
                    "available24x7" to available24x7,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEmergencyService(serviceId: String): Result<Unit> {
        val path = "emergencyServices/$serviceId"
        return try {
            requireUserId()
            db.collection("emergencyServices").document(serviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Complaints ---
    fun observeMyComplaints(uid: String): Flow<List<Complaint>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("complaints")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "complaints")
                }
                throw error
            }
    }

    fun observeAllComplaints(): Flow<List<Complaint>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("complaints")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, "complaints")
                    }
                    throw error
                }
        )
    }

    suspend fun submitComplaint(
        reporterName: String,
        reporterPhone: String,
        wardNumber: Int,
        category: ComplaintCategory,
        title: String,
        description: String
    ): Result<Unit> {
        var path = "complaints"
        return try {
            val uid = requireUserId()
            val cleanName = reporterName.trim().ifBlank { "নাগরিক" }.take(80)
            val cleanPhone = reporterPhone.trim()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            require(cleanPhone.length in 5..25) { "সঠিক মোবাইল নম্বর দিন (কমপক্ষে ৫ অঙ্ক)।" }
            require(wardNumber in 1..9) { "সঠিক ওয়ার্ড নির্বাচন করুন (১–৯)।" }
            require(cleanTitle.length in 3..150) { "অভিযোগের শিরোনাম ৩ থেকে ১৫০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanDesc.length in 10..2000) { "অভিযোগের বিবরণ কমপক্ষে ১০ অক্ষরের হতে হবে।" }

            val docRef = db.collection("complaints").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "reporterName" to cleanName,
                    "reporterPhone" to cleanPhone,
                    "wardNumber" to wardNumber.toLong(),
                    "category" to category.name,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "status" to ComplaintStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            require(complaintId.isNotBlank())
            db.collection("complaints").document(complaintId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateComplaintByAdmin(
        complaintId: String,
        status: ComplaintStatus,
        adminReply: String
    ): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            require(complaintId.isNotBlank())
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "status" to status.name,
                    "adminReply" to adminReply.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Citizen Service Applications ---
    fun observeMyServiceApplications(uid: String): Flow<List<ServiceApplication>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("serviceApplications")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    ServiceApplication::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(
                        firestoreError ?: error,
                        OperationType.LIST,
                        "serviceApplications"
                    )
                }
                throw error
            }
    }

    fun observeAllServiceApplications(): Flow<List<ServiceApplication>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("serviceApplications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ServiceApplication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(
                            firestoreError ?: error,
                            OperationType.LIST,
                            "serviceApplications"
                        )
                    }
                    throw error
                }
        )
    }

    suspend fun submitServiceApplication(
        applicantName: String,
        fatherOrHusbandName: String,
        nidOrBirthReg: String,
        phone: String,
        wardNumber: Int,
        village: String,
        serviceType: ServiceApplicationType,
        details: String
    ): Result<Unit> {
        var path = "serviceApplications"
        return try {
            val uid = requireUserId()
            val cleanName = applicantName.trim()
            val cleanGuardian = fatherOrHusbandName.trim()
            val cleanNid = nidOrBirthReg.trim()
            val cleanPhone = phone.trim()
            val cleanVillage = village.trim()
            val cleanDetails = details.trim().take(1500)

            require(cleanName.length in 2..80) { "আবেদনকারীর নাম ২ থেকে ৮০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanGuardian.length in 2..80) { "পিতা/স্বামীর নাম ২ থেকে ৮০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanNid.length in 5..40) { "এনআইডি বা জন্ম নিবন্ধন নম্বর ৫ থেকে ৪০ অক্ষরের মধ্যে হতে হবে।" }
            require(cleanPhone.length in 5..25) { "সঠিক মোবাইল নম্বর দিন (৫–২৫ অক্ষর)।" }
            require(wardNumber in 1..9) { "সঠিক ওয়ার্ড নির্বাচন করুন (১–৯)।" }
            require(cleanVillage.length in 2..120) { "গ্রামের নাম ২ থেকে ১২০ অক্ষরের মধ্যে হতে হবে।" }

            val docRef = db.collection("serviceApplications").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "applicantName" to cleanName,
                    "fatherOrHusbandName" to cleanGuardian,
                    "nidOrBirthReg" to cleanNid,
                    "phone" to cleanPhone,
                    "wardNumber" to wardNumber.toLong(),
                    "village" to cleanVillage,
                    "serviceType" to serviceType.name,
                    "details" to cleanDetails,
                    "status" to ServiceApplicationStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteServiceApplication(applicationId: String): Result<Unit> {
        val path = "serviceApplications/$applicationId"
        return try {
            requireUserId()
            require(applicationId.isNotBlank())
            db.collection("serviceApplications").document(applicationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateServiceApplicationByAdmin(
        applicationId: String,
        status: ServiceApplicationStatus,
        adminNote: String
    ): Result<Unit> {
        val path = "serviceApplications/$applicationId"
        return try {
            requireUserId()
            require(applicationId.isNotBlank())
            db.collection("serviceApplications").document(applicationId).update(
                mapOf(
                    "status" to status.name,
                    "adminNote" to adminNote.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialUnionData(): Result<Unit> {
        return try {
            val uid = requireUserId()
            saveUnionInfo(DefaultUnionData.defaultUnionInfo.copy(updatedBy = uid)).getOrThrow()
            DefaultUnionData.defaultWards.forEach { ward ->
                saveWardInfo(ward).getOrThrow()
            }
            val existingNotices = db.collection("notices").limit(1).get().await()
            if (existingNotices.isEmpty) {
                createNotice(
                    title = "৫নং উপাধি উত্তর ইউনিয়নের ডিজিটাল সেবা অ্যাপে স্বাগতম",
                    body = "এখন থেকে আমাদের ইউনিয়নের সকল নাগরিক নোটিশ বোর্ড, জরুরি যোগাযোগ, নামাজের সময়সূচি, ওয়ার্ড তথ্য ও অনলাইন অভিযোগ দাখিল করতে পারবেন।",
                    category = NoticeCategory.GENERAL,
                    pinned = true,
                    wardNumber = 0
                ).getOrThrow()
                createNotice(
                    title = "বয়স্ক, বিধবা ও প্রতিবন্ধী ভাতা হালনাগাদ বিজ্ঞপ্তি",
                    body = "নতুন ভাতাভোগী তালিকা হালনাগাদের জন্য সংশ্লিষ্ট ওয়ার্ড মেম্বারের সাথে যোগাযোগ করে প্রয়োজনীয় কাগজপত্র জমা দেওয়ার অনুরোধ করা হলো।",
                    category = NoticeCategory.ALLOWANCE,
                    pinned = false,
                    wardNumber = 0
                ).getOrThrow()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seedInitialUnionData")
            Result.failure(e)
        }
    }

    suspend fun deleteMyAccountAndData(): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("ব্যবহারকারী লগইন করা অবস্থায় নেই।")
            val uid = user.uid

            // Delete user's PENDING complaints (rules permit deleting own PENDING records)
            val pendingComplaints = db.collection("complaints")
                .whereEqualTo("userId", uid)
                .get()
                .await()
            for (doc in pendingComplaints.documents) {
                if (doc.getString("status") == ComplaintStatus.PENDING.name) {
                    doc.reference.delete().await()
                }
            }

            // Delete user's PENDING service applications
            val pendingApps = db.collection("serviceApplications")
                .whereEqualTo("userId", uid)
                .get()
                .await()
            for (doc in pendingApps.documents) {
                if (doc.getString("status") == ServiceApplicationStatus.PENDING.name) {
                    doc.reference.delete().await()
                }
            }

            // Delete user profile document
            db.collection("users").document(uid).delete().await()

            // Delete Firebase Auth account
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "hmmainuddin71@gmail.com"
    }
}

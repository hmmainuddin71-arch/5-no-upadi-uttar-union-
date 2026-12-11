package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyPrayerTimes
import com.example.data.DefaultUnionData
import com.example.data.PrayerTimeCalculator
import com.example.data.local.AppPreferences
import com.example.data.model.AppNotificationItem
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
import com.example.data.model.UiState
import com.example.data.model.UnionInfo
import com.example.data.model.UserProfile
import com.example.data.model.WardInfo
import com.example.data.remote.UnionRepository
import com.example.data.remote.toBengaliErrorMessage
import com.example.data.remote.unwrapFirestoreError
import com.example.data.toBengaliDigits
import com.example.notifications.UnionNotificationHelper
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: UnionRepository,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    private val isEmailVerified: Boolean,
    private val userPhotoUrl: String,
    private val notificationHelper: UnionNotificationHelper,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _prayerTimes = MutableStateFlow(PrayerTimeCalculator.calculateForToday())
    val prayerTimes: StateFlow<DailyPrayerTimes> = _prayerTimes.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val isAdmin: StateFlow<Boolean> = repository
        .observeIsAdmin(currentUserId, userEmail, isEmailVerified)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = userEmail.equals(UnionRepository.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && isEmailVerified
        )

    val userProfile: StateFlow<UiState<UserProfile?>> = repository
        .observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Profile stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val noticesState: StateFlow<UiState<List<Notice>>> = isAdmin
        .flatMapLatest { admin ->
            repository.observeNotices(admin)
        }
        .onEach { list ->
            maybeNotifyNewNotice(list)
        }
        .map<List<Notice>, UiState<List<Notice>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Notices stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val unionInfoState: StateFlow<UiState<UnionInfo>> = repository
        .observeUnionInfo()
        .map<UnionInfo, UiState<UnionInfo>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "UnionInfo stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val wardsState: StateFlow<UiState<List<WardInfo>>> = repository
        .observeWards()
        .map<List<WardInfo>, UiState<List<WardInfo>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Wards stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val emergencyState: StateFlow<UiState<List<EmergencyService>>> = repository
        .observeEmergencyServices()
        .map<List<EmergencyService>, UiState<List<EmergencyService>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Emergency stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myComplaintsState: StateFlow<UiState<List<Complaint>>> = repository
        .observeMyComplaints(currentUserId)
        .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "MyComplaints stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val allComplaintsState: StateFlow<UiState<List<Complaint>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllComplaints()
                    .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = unwrapFirestoreError(error)
                        Log.w(TAG, "Admin complaints error", root)
                        emit(UiState.Error(toBengaliErrorMessage(root)))
                    }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myServiceApplicationsState: StateFlow<UiState<List<ServiceApplication>>> = repository
        .observeMyServiceApplications(currentUserId)
        .map<List<ServiceApplication>, UiState<List<ServiceApplication>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "MyServiceApplications stream error", root)
            emit(UiState.Error(toBengaliErrorMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val allServiceApplicationsState: StateFlow<UiState<List<ServiceApplication>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllServiceApplications()
                    .map<List<ServiceApplication>, UiState<List<ServiceApplication>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = unwrapFirestoreError(error)
                        Log.w(TAG, "Admin service applications error", root)
                        emit(UiState.Error(toBengaliErrorMessage(root)))
                    }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val notificationsFeed: StateFlow<List<AppNotificationItem>> = combine(
        noticesState,
        myComplaintsState,
        myServiceApplicationsState,
        preferences.lastSeenNoticeId
    ) { noticesUi, complaintsUi, applicationsUi, lastSeenId ->
        val list = mutableListOf<AppNotificationItem>()
        if (noticesUi is UiState.Success) {
            noticesUi.data.take(10).forEachIndexed { idx, notice ->
                list.add(
                    AppNotificationItem(
                        id = "notice_${notice.id}",
                        title = if (notice.pinned) "গুরুত্বপূর্ণ নোটিশ: ${notice.title}" else notice.title,
                        message = notice.body,
                        timeLabel = notice.categoryEnum().bengaliLabel,
                        type = "NOTICE",
                        isUnread = idx == 0 && notice.id != lastSeenId
                    )
                )
            }
        }
        if (complaintsUi is UiState.Success) {
            complaintsUi.data.filter { it.adminReply.isNotBlank() || it.status != ComplaintStatus.PENDING.name }
                .take(5)
                .forEach { complaint ->
                    list.add(
                        AppNotificationItem(
                            id = "complaint_${complaint.id}",
                            title = "অভিযোগ আপডেট: ${complaint.title}",
                            message = "অবস্থা: ${complaint.statusEnum().bengaliLabel}" +
                                if (complaint.adminReply.isNotBlank()) " — ${complaint.adminReply}" else "",
                            timeLabel = "${toBengaliDigits(complaint.wardNumber.toString())}নং ওয়ার্ড",
                            type = "COMPLAINT",
                            isUnread = false
                        )
                    )
                }
        }
        if (applicationsUi is UiState.Success) {
            applicationsUi.data.filter {
                it.adminNote.isNotBlank() || it.status != ServiceApplicationStatus.PENDING.name
            }.take(5).forEach { appItem ->
                list.add(
                    AppNotificationItem(
                        id = "app_${appItem.id}",
                        title = "সেবা আবেদন আপডেট: ${appItem.serviceTypeEnum().bengaliLabel}",
                        message = "অবস্থা: ${appItem.statusEnum().bengaliLabel}" +
                            if (appItem.adminNote.isNotBlank()) " — ${appItem.adminNote}" else "",
                        timeLabel = "${toBengaliDigits(appItem.wardNumber.toString())}নং ওয়ার্ড",
                        type = "SERVICE",
                        isUnread = false
                    )
                )
            }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                uid = currentUserId,
                displayName = userDisplayName,
                email = userEmail,
                photoUrl = userPhotoUrl
            )
        }
    }

    fun refreshPrayerTimes() {
        _prayerTimes.value = PrayerTimeCalculator.calculateForToday()
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            val latestNoticeId = (noticesState.value as? UiState.Success)?.data?.firstOrNull()?.id.orEmpty()
            if (latestNoticeId.isNotBlank()) {
                preferences.setLastSeenNoticeId(latestNoticeId)
            }
        }
    }

    private suspend fun maybeNotifyNewNotice(notices: List<Notice>) {
        val first = notices.firstOrNull() ?: return
        val enabled = preferences.notificationsEnabled.first()
        if (!enabled) return
        val lastId = preferences.lastSeenNoticeId.first()
        if (lastId.isNotBlank() && lastId != first.id && first.published) {
            notificationHelper.showNoticeNotification(
                title = first.title,
                body = first.body,
                notificationId = first.id.hashCode()
            )
        }
        if (lastId.isBlank()) {
            preferences.setLastSeenNoticeId(first.id)
        }
    }

    fun sendTestPushNotification() {
        if (!notificationHelper.hasNotificationPermission()) {
            _snackbarEvents.tryEmit("অনুগ্রহ করে আগে নোটিফিকেশন অনুমতি প্রদান করুন।")
            return
        }
        val currentPrayer = _prayerTimes.value
        notificationHelper.showNoticeNotification(
            title = "আমাদের ৫নং উপাধি উত্তর ইউনিয়ন",
            body = "পুশ নোটিফিকেশন সক্রিয় আছে! পরবর্তী নামাজ ${currentPrayer.nextPrayerName} (${currentPrayer.nextPrayerTime})।",
            notificationId = 9001
        )
        _snackbarEvents.tryEmit("টেস্ট নোটিফিকেশন পাঠানো হয়েছে।")
    }

    fun updateWardSelection(wardNumber: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateSelectedWard(currentUserId, wardNumber)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("${toBengaliDigits(wardNumber.toString())}নং ওয়ার্ড আপনার প্রোফাইলে সংরক্ষিত হয়েছে।")
                },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun saveProfileSettings(
        displayName: String,
        phone: String,
        wardNumber: Int,
        notificationsEnabled: Boolean,
        prayerAlertsEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            preferences.setNotificationPreferences(notificationsEnabled, prayerAlertsEnabled)
            val res = repository.updateUserProfile(
                uid = currentUserId,
                displayName = displayName,
                phone = phone,
                wardNumber = wardNumber,
                notificationsEnabled = notificationsEnabled,
                prayerAlertsEnabled = prayerAlertsEnabled
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("প্রোফাইল ও সেটিংস সংরক্ষিত হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun submitComplaint(
        reporterName: String,
        reporterPhone: String,
        wardNumber: Int,
        category: ComplaintCategory,
        title: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitComplaint(
                reporterName = reporterName,
                reporterPhone = reporterPhone,
                wardNumber = wardNumber,
                category = category,
                title = title,
                description = description
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("আপনার অভিযোগ সফলভাবে জমা দেওয়া হয়েছে।")
                    onSuccess()
                },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun deleteComplaint(complaintId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteComplaint(complaintId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("অভিযোগ মুছে ফেলা হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun submitServiceApplication(
        applicantName: String,
        fatherOrHusbandName: String,
        nidOrBirthReg: String,
        phone: String,
        wardNumber: Int,
        village: String,
        serviceType: ServiceApplicationType,
        details: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitServiceApplication(
                applicantName = applicantName,
                fatherOrHusbandName = fatherOrHusbandName,
                nidOrBirthReg = nidOrBirthReg,
                phone = phone,
                wardNumber = wardNumber,
                village = village,
                serviceType = serviceType,
                details = details
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("আপনার সেবা আবেদন সফলভাবে জমা দেওয়া হয়েছে।")
                    onSuccess()
                },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun deleteServiceApplication(applicationId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteServiceApplication(applicationId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("সেবা আবেদনটি বাতিল করা হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun updateServiceApplicationStatus(
        applicationId: String,
        status: ServiceApplicationStatus,
        adminNote: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateServiceApplicationByAdmin(applicationId, status, adminNote)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("সেবা আবেদনের অবস্থা হালনাগাদ হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    // --- Admin Actions ---
    fun createOrUpdateNotice(
        editingId: String?,
        title: String,
        body: String,
        category: NoticeCategory,
        pinned: Boolean,
        wardNumber: Int,
        published: Boolean,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = if (editingId.isNullOrBlank()) {
                repository.createNotice(title, body, category, pinned, wardNumber, published)
            } else {
                repository.updateNotice(editingId, title, body, category, pinned, wardNumber, published)
            }
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit(if (editingId == null) "নতুন নোটিশ প্রকাশিত হয়েছে।" else "নোটিশ হালনাগাদ হয়েছে।")
                    onDone()
                },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun deleteNotice(noticeId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteNotice(noticeId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("নোটিশ মুছে ফেলা হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun saveUnionInfo(info: UnionInfo) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveUnionInfo(info)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("ইউনিয়ন ও উপজেলার তথ্য সংরক্ষিত হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun saveWardInfo(ward: WardInfo) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveWardInfo(ward)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("${toBengaliDigits(ward.wardNumber.toString())}নং ওয়ার্ডের তথ্য সংরক্ষিত হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun addEmergencyService(
        title: String,
        category: EmergencyCategory,
        phone: String,
        location: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createEmergencyService(title, category, phone, location, true)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("জরুরি সেবা নম্বর যোগ করা হয়েছে।")
                    onDone()
                },
                onFailure = { _snackbarEvents.tryEmit(it.message ?: toBengaliErrorMessage(it)) }
            )
        }
    }

    fun deleteEmergencyService(id: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteEmergencyService(id)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("জরুরি সেবা মুছে ফেলা হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun updateComplaintStatus(complaintId: String, status: ComplaintStatus, reply: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateComplaintByAdmin(complaintId, status, reply)
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("অভিযোগের অবস্থা হালনাগাদ হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun seedDefaultCloudData() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedInitialUnionData()
            _isBusy.value = false
            res.fold(
                onSuccess = { _snackbarEvents.tryEmit("প্রাথমিক ইউনিয়ন তথ্য ও নোটিশ ক্লাউডে সংরক্ষিত হয়েছে।") },
                onFailure = { _snackbarEvents.tryEmit(toBengaliErrorMessage(it)) }
            )
        }
    }

    fun deleteAccount(onAccountDeleted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteMyAccountAndData()
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _snackbarEvents.tryEmit("আপনার অ্যাকাউন্ট ও ব্যক্তিগত তথ্য মুছে ফেলা হয়েছে।")
                    onAccountDeleted()
                },
                onFailure = { error ->
                    val msg = if (error is FirebaseAuthRecentLoginRequiredException) {
                        "নিরাপত্তার জন্য অনুগ্রহ করে একবার লগ আউট করে পুনরায় Google দিয়ে সাইন ইন করে অ্যাকাউন্ট মুছুন।"
                    } else {
                        toBengaliErrorMessage(error)
                    }
                    _snackbarEvents.tryEmit(msg)
                }
            )
        }
    }

    companion object {
        private const val TAG = "MainViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

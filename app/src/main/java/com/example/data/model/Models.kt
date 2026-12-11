package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class NoticeCategory(val bengaliLabel: String) {
    GENERAL("সাধারণ"),
    URGENT("জরুরি"),
    DEVELOPMENT("উন্নয়ন"),
    HEALTH("স্বাস্থ্য"),
    AGRICULTURE("কৃষি"),
    ALLOWANCE("ভাতা");

    companion object {
        fun fromRaw(raw: String?): NoticeCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class EmergencyCategory(val bengaliLabel: String) {
    POLICE("পুলিশ ও আইন-শৃঙ্খলা"),
    FIRE("ফায়ার সার্ভিস"),
    MEDICAL("স্বাস্থ্য ও অ্যাম্বুলেন্স"),
    ELECTRICITY("বিদ্যুৎ সেবা"),
    HELPLINE("জাতীয় হেল্পলাইন"),
    DISASTER("দুর্যোগ সহায়তা");

    companion object {
        fun fromRaw(raw: String?): EmergencyCategory =
            entries.firstOrNull { it.name == raw } ?: HELPLINE
    }
}

enum class ComplaintCategory(val bengaliLabel: String) {
    ROAD("রাস্তা ও সেতু"),
    WATER("পানি ও ড্রেনেজ"),
    ELECTRICITY("বিদ্যুৎ ও সড়কবাতি"),
    SANITATION("পরিচ্ছন্নতা ও বর্জ্য"),
    CORRUPTION("সেবা ও অনিয়ম"),
    OTHER("অন্যান্য");

    companion object {
        fun fromRaw(raw: String?): ComplaintCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ComplaintStatus(val bengaliLabel: String) {
    PENDING("অপেক্ষমান"),
    IN_REVIEW("পর্যালোচনাধীন"),
    RESOLVED("সমাধানকৃত"),
    REJECTED("প্রত্যাখ্যাত");

    companion object {
        fun fromRaw(raw: String?): ComplaintStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ServiceApplicationType(val bengaliLabel: String) {
    BIRTH_REG("জন্ম নিবন্ধন"),
    DEATH_REG("মৃত্যু নিবন্ধন"),
    CITIZENSHIP("নাগরিকত্ব সনদ"),
    CHARACTER("চারিত্রিক সনদ"),
    WARISH("ওয়ারিশ সনদ"),
    TRADE_LICENSE("ট্রেড লাইসেন্স"),
    ALLOWANCE("সামাজিক ভাতা"),
    HOLDING_TAX("হোল্ডিং ট্যাক্স"),
    OTHER("অন্যান্য সেবা");

    companion object {
        fun fromRaw(raw: String?): ServiceApplicationType =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ServiceApplicationStatus(val bengaliLabel: String) {
    PENDING("অপেক্ষমান"),
    IN_REVIEW("যাচাইাধীন"),
    APPROVED("অনুমোদিত"),
    REJECTED("প্রত্যাখ্যাত");

    companion object {
        fun fromRaw(raw: String?): ServiceApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val wardNumber: Long = 1L,
    val photoUrl: String = "",
    val notificationsEnabled: Boolean = true,
    val prayerAlertsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Notice(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NoticeCategory.GENERAL.name,
    val pinned: Boolean = false,
    val wardNumber: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): NoticeCategory = NoticeCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class UnionInfo(
    @DocumentId val id: String = "main",
    val unionName: String = "",
    val upazilaName: String = "",
    val districtName: String = "",
    val divisionName: String = "",
    val chairmanName: String = "",
    val chairmanPhone: String = "",
    val secretaryName: String = "",
    val secretaryPhone: String = "",
    val unoName: String = "",
    val unoPhone: String = "",
    val areaSqKm: String = "",
    val population: String = "",
    val totalVillages: Long = 14L,
    val officeAddress: String = "",
    val officeHours: String = "",
    val description: String = "",
    val published: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WardInfo(
    @DocumentId val id: String = "",
    val wardNumber: Long = 1L,
    val title: String = "",
    val villages: String = "",
    val memberName: String = "",
    val memberPhone: String = "",
    val femaleMemberName: String = "",
    val femaleMemberPhone: String = "",
    val gramPoliceName: String = "",
    val gramPolicePhone: String = "",
    val landmarks: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmergencyService(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = EmergencyCategory.HELPLINE.name,
    val phone: String = "",
    val location: String = "",
    val available24x7: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): EmergencyCategory = EmergencyCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val reporterPhone: String = "",
    val wardNumber: Long = 1L,
    val category: String = ComplaintCategory.OTHER.name,
    val title: String = "",
    val description: String = "",
    val status: String = ComplaintStatus.PENDING.name,
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): ComplaintCategory = ComplaintCategory.fromRaw(category)
    fun statusEnum(): ComplaintStatus = ComplaintStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ServiceApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val applicantName: String = "",
    val fatherOrHusbandName: String = "",
    val nidOrBirthReg: String = "",
    val phone: String = "",
    val wardNumber: Long = 1L,
    val village: String = "",
    val serviceType: String = ServiceApplicationType.CITIZENSHIP.name,
    val details: String = "",
    val status: String = ServiceApplicationStatus.PENDING.name,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun serviceTypeEnum(): ServiceApplicationType = ServiceApplicationType.fromRaw(serviceType)
    fun statusEnum(): ServiceApplicationStatus = ServiceApplicationStatus.fromRaw(status)
}

data class ServiceGuideItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val fee: String,
    val duration: String,
    val requiredDocs: List<String>,
    val steps: List<String>
)

data class AppNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val type: String, // "NOTICE", "COMPLAINT", "PRAYER"
    val isUnread: Boolean = false
)

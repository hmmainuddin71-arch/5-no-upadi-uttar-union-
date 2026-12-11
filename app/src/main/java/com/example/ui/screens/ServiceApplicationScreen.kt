package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ServiceApplication
import com.example.data.model.ServiceApplicationStatus
import com.example.data.model.ServiceApplicationType
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.toBengaliDigits
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatBengaliTimestamp
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentSky
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceApplicationScreen(
    userProfileState: UiState<UserProfile?>,
    myApplicationsState: UiState<List<ServiceApplication>>,
    isBusy: Boolean,
    onSubmitApplication: (
        applicantName: String,
        fatherOrHusbandName: String,
        nidOrBirthReg: String,
        phone: String,
        wardNumber: Int,
        village: String,
        serviceType: ServiceApplicationType,
        details: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onBack: () -> Unit,
    isGuest: Boolean = false,
    onRequestSignIn: () -> Unit = {}
) {
    val profile = (userProfileState as? UiState.Success)?.data
    var selectedTab by remember { mutableIntStateOf(0) }

    var selectedServiceType by remember { mutableStateOf(ServiceApplicationType.CITIZENSHIP) }
    var applicantName by remember(profile?.displayName) {
        mutableStateOf(profile?.displayName.orEmpty())
    }
    var fatherOrHusbandName by remember { mutableStateOf("") }
    var nidOrBirthReg by remember { mutableStateOf("") }
    var phone by remember(profile?.phone) {
        mutableStateOf(profile?.phone.orEmpty())
    }
    var selectedWard by remember(profile?.wardNumber) {
        mutableIntStateOf((profile?.wardNumber ?: 1L).toInt().coerceIn(1, 9))
    }
    var village by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = NavyBackground,
        topBar = {
            SubScreenTopBar(
                title = "সকল সেবা আবেদন",
                subtitle = "সনদ, নিবন্ধন, ভাতা ও ট্রেড লাইসেন্স আবেদন",
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                if (isGuest) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavyElevated),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "অনলাইন সেবা আবেদনের জন্য সাইন ইন করুন",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = YellowPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "জন্ম নিবন্ধন, নাগরিকত্ব সনদ, ওয়ারিশ সনদ বা ট্রেড লাইসেন্সের জন্য নিরাপদ আবেদন জমা দিতে এবং আপনার আবেদনের অবস্থা ট্র্যাক করতে Google দিয়ে সাইন ইন করুন।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = onRequestSignIn,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("guest_service_app_sign_in_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = YellowPrimary,
                                        contentColor = DeepBlack
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Google দিয়ে সাইন ইন করুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    return@Column
                }
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NavySurface,
                    contentColor = YellowPrimary,
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = YellowPrimary
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("নতুন আবেদন") },
                        modifier = Modifier.testTag("tab_new_service_application")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("আমার আবেদনসমূহ") },
                        modifier = Modifier.testTag("tab_my_service_applications")
                    )
                }

                if (selectedTab == 0) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NavyBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val fieldColors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = YellowPrimary,
                                        unfocusedBorderColor = NavyBorder,
                                        focusedContainerColor = NavyElevated.copy(alpha = 0.45f),
                                        unfocusedContainerColor = NavyElevated.copy(alpha = 0.3f)
                                    )

                                    Text(
                                        text = "সেবার ধরন নির্বাচন করুন",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = YellowPrimary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ServiceApplicationType.entries.forEach { type ->
                                            FilterChip(
                                                selected = selectedServiceType == type,
                                                onClick = { selectedServiceType = type },
                                                label = { Text(type.bengaliLabel) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AccentPink,
                                                    selectedLabelColor = DeepBlack
                                                ),
                                                modifier = Modifier.testTag("service_type_${type.name}")
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = applicantName,
                                        onValueChange = { applicantName = it },
                                        label = { Text("আবেদনকারীর পূর্ণ নাম *") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("service_app_name_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )

                                    OutlinedTextField(
                                        value = fatherOrHusbandName,
                                        onValueChange = { fatherOrHusbandName = it },
                                        label = { Text("পিতা / স্বামীর নাম *") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("service_app_guardian_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )

                                    OutlinedTextField(
                                        value = nidOrBirthReg,
                                        onValueChange = { nidOrBirthReg = it },
                                        label = { Text("এনআইডি / জন্ম নিবন্ধন নম্বর *") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("service_app_nid_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )

                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = { Text("মোবাইল নম্বর *") },
                                        placeholder = { Text("যেমন: 017XXXXXXXX") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("service_app_phone_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )

                                    Text(
                                        text = "ওয়ার্ড নির্বাচন করুন (১–৯)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = YellowPrimary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        (1..9).forEach { w ->
                                            FilterChip(
                                                selected = selectedWard == w,
                                                onClick = { selectedWard = w },
                                                label = { Text("${toBengaliDigits(w.toString())}নং") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = YellowPrimary,
                                                    selectedLabelColor = DeepBlack
                                                )
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = village,
                                        onValueChange = { village = it },
                                        label = { Text("গ্রাম / পাড়ার নাম *") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("service_app_village_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )

                                    OutlinedTextField(
                                        value = details,
                                        onValueChange = { details = it },
                                        label = { Text("আবেদনের বিবরণ / প্রয়োজনীয় তথ্য (ঐচ্ছিক)") },
                                        minLines = 3,
                                        maxLines = 6,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("service_app_details_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors
                                    )

                                    if (validationError != null) {
                                        Text(
                                            text = validationError ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusError
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val cleanName = applicantName.trim()
                                            val cleanGuardian = fatherOrHusbandName.trim()
                                            val cleanNid = nidOrBirthReg.trim()
                                            val cleanPhone = phone.trim()
                                            val cleanVillage = village.trim()
                                            val cleanDetails = details.trim()

                                            validationError = when {
                                                cleanName.length !in 2..80 ->
                                                    "আবেদনকারীর নাম ২ থেকে ৮০ অক্ষরের মধ্যে হতে হবে।"
                                                cleanGuardian.length !in 2..80 ->
                                                    "পিতা/স্বামীর নাম ২ থেকে ৮০ অক্ষরের মধ্যে হতে হবে।"
                                                cleanNid.length !in 5..40 ->
                                                    "সঠিক এনআইডি বা জন্ম নিবন্ধন নম্বর দিন (৫–৪০ অক্ষর)।"
                                                cleanPhone.length !in 5..25 ->
                                                    "সঠিক মোবাইল নম্বর দিন (৫–২৫ অক্ষর)।"
                                                cleanVillage.length !in 2..120 ->
                                                    "গ্রামের নাম ২ থেকে ১২০ অক্ষরের মধ্যে হতে হবে।"
                                                cleanDetails.length > 1500 ->
                                                    "বিবরণ সর্বোচ্চ ১৫০০ অক্ষরের হতে হবে।"
                                                else -> null
                                            }

                                            if (validationError == null) {
                                                onSubmitApplication(
                                                    cleanName,
                                                    cleanGuardian,
                                                    cleanNid,
                                                    cleanPhone,
                                                    selectedWard,
                                                    cleanVillage,
                                                    selectedServiceType,
                                                    cleanDetails
                                                ) {
                                                    fatherOrHusbandName = ""
                                                    nidOrBirthReg = ""
                                                    village = ""
                                                    details = ""
                                                    selectedTab = 1
                                                }
                                            }
                                        },
                                        enabled = !isBusy,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("submit_service_application_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = YellowPrimary,
                                            contentColor = DeepBlack
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        if (isBusy) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = DeepBlack,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.Send,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("আবেদন জমা দিন", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    when (myApplicationsState) {
                        is UiState.Loading -> LoadingStateView(message = "আপনার আবেদনগুলো লোড হচ্ছে...")
                        is UiState.Error -> Box(Modifier.padding(16.dp)) {
                            ErrorStateView(message = myApplicationsState.message)
                        }
                        is UiState.Success -> {
                            val list = myApplicationsState.data
                            if (list.isEmpty()) {
                                Box(Modifier.padding(16.dp)) {
                                    EmptyStateView(
                                        title = "এখনো কোনো সেবা আবেদন করা হয়নি",
                                        subtitle = "জন্ম নিবন্ধন, নাগরিকত্ব সনদ, ওয়ারিশ সনদ বা ট্রেড লাইসেন্সের জন্য 'নতুন আবেদন' ট্যাবে যান।",
                                        actionLabel = "নতুন আবেদন করুন",
                                        onAction = { selectedTab = 0 }
                                    )
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(list, key = { it.id }) { item ->
                                        ServiceApplicationCard(
                                            application = item,
                                            onDelete = { onDeleteApplication(item.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceApplicationCard(
    application: ServiceApplication,
    onDelete: () -> Unit
) {
    val status = application.statusEnum()
    val statusColor = when (status) {
        ServiceApplicationStatus.PENDING -> StatusWarning
        ServiceApplicationStatus.IN_REVIEW -> StatusInfo
        ServiceApplicationStatus.APPROVED -> StatusSuccess
        ServiceApplicationStatus.REJECTED -> StatusError
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder),
        modifier = Modifier.testTag("service_app_card_${application.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge(text = status.bengaliLabel, color = statusColor)
                    StatusBadge(text = application.serviceTypeEnum().bengaliLabel, color = AccentPink)
                    StatusBadge(
                        text = "${toBengaliDigits(application.wardNumber.toString())}নং ওয়ার্ড",
                        color = AccentSky
                    )
                }
                if (status == ServiceApplicationStatus.PENDING) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_service_app_${application.id}")
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "আবেদন বাতিল করুন",
                            tint = StatusError
                        )
                    }
                }
            }

            Text(
                text = application.applicantName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "পিতা/স্বামী: ${application.fatherOrHusbandName} • গ্রাম: ${application.village}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Text(
                text = "এনআইডি/নিবন্ধন: ${toBengaliDigits(application.nidOrBirthReg)} • মোবাইল: ${toBengaliDigits(application.phone)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (application.details.isNotBlank()) {
                Text(
                    text = application.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }

            if (application.adminNote.isNotBlank()) {
                Surface(
                    color = AccentEmerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ইউনিয়ন পরিষদের মন্তব্য:",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = application.adminNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = "আবেদনের সময়: ${formatBengaliTimestamp(application.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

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
import com.example.data.model.Complaint
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.toBengaliDigits
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBengaliTimestamp
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.DeepBlack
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
fun ComplaintsScreen(
    userProfileState: UiState<UserProfile?>,
    myComplaintsState: UiState<List<Complaint>>,
    isBusy: Boolean,
    onSubmitComplaint: (
        reporterName: String,
        reporterPhone: String,
        wardNumber: Int,
        category: ComplaintCategory,
        title: String,
        description: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteComplaint: (String) -> Unit,
    isGuest: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = (userProfileState as? UiState.Success)?.data
    var selectedTab by remember { mutableIntStateOf(0) }

    var reporterName by remember(profile?.displayName) {
        mutableStateOf(profile?.displayName.orEmpty())
    }
    var reporterPhone by remember(profile?.phone) {
        mutableStateOf(profile?.phone.orEmpty())
    }
    var selectedWard by remember(profile?.wardNumber) {
        mutableIntStateOf((profile?.wardNumber ?: 1L).toInt().coerceIn(1, 9))
    }
    var selectedCategory by remember { mutableStateOf(ComplaintCategory.ROAD) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "নাগরিক অভিযোগ ও মতামত",
                    style = MaterialTheme.typography.headlineSmall,
                    color = YellowPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "সমস্যা জানান এবং সরাসরি ইউনিয়ন পরিষদের সমাধান ট্র্যাক করুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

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
                                text = "অভিযোগ দাখিলের জন্য সাইন ইন প্রয়োজন",
                                style = MaterialTheme.typography.titleMedium,
                                color = YellowPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "আপনার অভিযোগ সুরক্ষিত রাখতে এবং সমাধানের আপডেট পেতে অনুগ্রহ করে Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(
                                onClick = onRequestSignIn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("guest_complaint_sign_in_button"),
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
                    text = { Text("নতুন অভিযোগ") },
                    modifier = Modifier.testTag("tab_new_complaint")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("আমার অভিযোগসমূহ") },
                    modifier = Modifier.testTag("tab_my_complaints")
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

                                OutlinedTextField(
                                    value = reporterName,
                                    onValueChange = { reporterName = it },
                                    label = { Text("আপনার নাম") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("complaint_name_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors
                                )

                                OutlinedTextField(
                                    value = reporterPhone,
                                    onValueChange = { reporterPhone = it },
                                    label = { Text("মোবাইল নম্বর (অবশ্যই)") },
                                    placeholder = { Text("যেমন: 017XXXXXXXX") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("complaint_phone_input"),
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

                                Text(
                                    text = "অভিযোগের ধরন",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = YellowPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ComplaintCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = selectedCategory == cat,
                                            onClick = { selectedCategory = cat },
                                            label = { Text(cat.bengaliLabel) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AccentSky,
                                                selectedLabelColor = DeepBlack
                                            )
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("অভিযোগের শিরোনাম (কমপক্ষে ৩ অক্ষর)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("complaint_title_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors
                                )

                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text("বিস্তারিত বিবরণ (কমপক্ষে ১০ অক্ষর)") },
                                    minLines = 4,
                                    maxLines = 7,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("complaint_desc_input"),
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
                                        val cleanName = reporterName.trim()
                                        val cleanPhone = reporterPhone.trim()
                                        val cleanTitle = title.trim()
                                        val cleanDesc = description.trim()
                                        validationError = when {
                                            cleanName.isEmpty() -> "অনুগ্রহ করে আপনার নাম লিখুন।"
                                            cleanPhone.length !in 5..25 -> "সঠিক মোবাইল নম্বর দিন (৫–২৫ অক্ষর)।"
                                            cleanTitle.length !in 3..150 -> "শিরোনাম ৩ থেকে ১৫০ অক্ষরের মধ্যে হতে হবে।"
                                            cleanDesc.length !in 10..2000 -> "বিস্তারিত বিবরণ কমপক্ষে ১০ অক্ষরের হতে হবে।"
                                            else -> null
                                        }
                                        if (validationError == null) {
                                            onSubmitComplaint(
                                                cleanName,
                                                cleanPhone,
                                                selectedWard,
                                                selectedCategory,
                                                cleanTitle,
                                                cleanDesc
                                            ) {
                                                title = ""
                                                description = ""
                                                selectedTab = 1
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("submit_complaint_button"),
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
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("অভিযোগ জমা দিন", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                when (myComplaintsState) {
                    is UiState.Loading -> LoadingStateView(message = "আপনার অভিযোগগুলো লোড হচ্ছে...")
                    is UiState.Error -> Box(Modifier.padding(16.dp)) {
                        ErrorStateView(message = myComplaintsState.message)
                    }
                    is UiState.Success -> {
                        val list = myComplaintsState.data
                        if (list.isEmpty()) {
                            Box(Modifier.padding(16.dp)) {
                                EmptyStateView(
                                    title = "এখনো কোনো অভিযোগ দাখিল করা হয়নি",
                                    subtitle = "আপনার এলাকার যেকোনো সমস্যা বা পরামর্শ জানাতে 'নতুন অভিযোগ' ট্যাবে যান।",
                                    actionLabel = "অভিযোগ লিখুন",
                                    onAction = { selectedTab = 0 }
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(list, key = { it.id }) { complaint ->
                                    ComplaintCard(
                                        complaint = complaint,
                                        onDelete = { onDeleteComplaint(complaint.id) }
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

@Composable
private fun ComplaintCard(
    complaint: Complaint,
    onDelete: () -> Unit
) {
    val status = complaint.statusEnum()
    val statusColor = when (status) {
        ComplaintStatus.PENDING -> StatusWarning
        ComplaintStatus.IN_REVIEW -> StatusInfo
        ComplaintStatus.RESOLVED -> StatusSuccess
        ComplaintStatus.REJECTED -> StatusError
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder)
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = status.bengaliLabel, color = statusColor)
                    StatusBadge(
                        text = "${toBengaliDigits(complaint.wardNumber.toString())}নং ওয়ার্ড",
                        color = AccentSky
                    )
                    StatusBadge(
                        text = complaint.categoryEnum().bengaliLabel,
                        color = YellowPrimary
                    )
                }
                if (status == ComplaintStatus.PENDING) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "অভিযোগ মুছুন",
                            tint = StatusError
                        )
                    }
                }
            }

            Text(
                text = complaint.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = complaint.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (complaint.adminReply.isNotBlank()) {
                Surface(
                    color = AccentEmerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ইউনিয়ন পরিষদের উত্তর:",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = complaint.adminReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = "দাখিল: ${formatBengaliTimestamp(complaint.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

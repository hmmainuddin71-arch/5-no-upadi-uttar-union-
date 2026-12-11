package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppNotificationItem
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WardInfo
import com.example.data.toBengaliDigits
import com.example.notifications.UnionNotificationHelper
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardsScreen(
    wardsState: UiState<List<WardInfo>>,
    userProfileState: UiState<UserProfile?>,
    isBusy: Boolean,
    onSelectUserWard: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val savedWard = ((userProfileState as? UiState.Success)?.data?.wardNumber ?: 1L).toInt().coerceIn(1, 9)
    var activeWard by remember(savedWard) { mutableIntStateOf(savedWard) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "ওয়ার্ড নির্বাচন ও পরিচিতি (১–৯)",
                subtitle = "আপনার বর্তমান ওয়ার্ড: ${toBengaliDigits(savedWard.toString())}নং",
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
            when (wardsState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> Box(Modifier.padding(16.dp)) {
                    ErrorStateView(message = wardsState.message)
                }
                is UiState.Success -> {
                    val wards = wardsState.data
                    val selectedInfo = wards.firstOrNull { it.wardNumber.toInt() == activeWard }
                        ?: wards.firstOrNull()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, NavyBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "ওয়ার্ড বাছাই করুন (১ থেকে ৯)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = YellowPrimary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        (1..9).forEach { w ->
                                            val isSelected = activeWard == w
                                            val isSaved = savedWard == w
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { activeWard = w },
                                                label = {
                                                    Text("${toBengaliDigits(w.toString())}নং ওয়ার্ড")
                                                },
                                                leadingIcon = if (isSaved) {
                                                    {
                                                        Icon(
                                                            Icons.Default.Check,
                                                            contentDescription = "সংরক্ষিত ওয়ার্ড",
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                } else null,
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = YellowPrimary,
                                                    selectedLabelColor = DeepBlack,
                                                    selectedLeadingIconColor = DeepBlack
                                                ),
                                                modifier = Modifier.testTag("ward_chip_$w")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedInfo != null) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = NavyElevated),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.5f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = selectedInfo.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = YellowPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (savedWard == activeWard) {
                                                StatusBadge(text = "আপনার ওয়ার্ড", color = AccentEmerald)
                                            }
                                        }
                                        Text(
                                            text = "অন্তর্ভুক্ত গ্রাম/মহল্লা: ${selectedInfo.villages}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (selectedInfo.landmarks.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.LocationOn,
                                                    contentDescription = null,
                                                    tint = AccentSky,
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(18.dp)
                                                )
                                                Text(
                                                    text = "উল্লেখযোগ্য স্থান: ${selectedInfo.landmarks}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        if (savedWard != activeWard) {
                                            Button(
                                                onClick = { onSelectUserWard(activeWard) },
                                                enabled = !isBusy,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("save_my_ward_button"),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = YellowPrimary,
                                                    contentColor = DeepBlack
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = "${toBengaliDigits(activeWard.toString())}নং ওয়ার্ডকে আমার ওয়ার্ড হিসেবে সেভ করুন",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                OfficialContactCard(
                                    role = "ইউপি সদস্য (ওয়ার্ড মেম্বার)",
                                    name = selectedInfo.memberName,
                                    phone = selectedInfo.memberPhone,
                                    accent = YellowPrimary,
                                    onCall = { dialPhoneNumber(context, selectedInfo.memberPhone) }
                                )
                            }

                            if (selectedInfo.femaleMemberName.isNotBlank()) {
                                item {
                                    OfficialContactCard(
                                        role = "সংরক্ষিত মহিলা সদস্য",
                                        name = selectedInfo.femaleMemberName,
                                        phone = selectedInfo.femaleMemberPhone,
                                        accent = AccentViolet,
                                        onCall = { dialPhoneNumber(context, selectedInfo.femaleMemberPhone) }
                                    )
                                }
                            }

                            if (selectedInfo.gramPoliceName.isNotBlank()) {
                                item {
                                    OfficialContactCard(
                                        role = "গ্রাম পুলিশ / দফাদার",
                                        name = selectedInfo.gramPoliceName,
                                        phone = selectedInfo.gramPolicePhone,
                                        accent = AccentEmerald,
                                        onCall = { dialPhoneNumber(context, selectedInfo.gramPolicePhone) }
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
fun DeveloperProfileScreen(
    onBack: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {}
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "ডেভেলপার পরিচিতি",
                subtitle = "অ্যাপ নির্মাণ ও কারিগরি সহায়তা",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NavyElevated),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_developer_avatar),
                                contentDescription = "ডেভেলপার ছবি",
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, YellowPrimary, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "এইচ. এম. মাইনুদ্দিন",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = YellowPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = AccentSky,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "অ্যান্ড্রয়েড অ্যাপ ডেভেলপার ও ডিজিটাল উদ্যোক্তা",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "৫নং উপাধি উত্তর ইউনিয়ন, মতলব দক্ষিণ, চাঁদপুর",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            StatusBadge(text = "অ্যাপ সংস্করণ ১.০ (রিলিজ)", color = AccentEmerald)
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, NavyBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "আমাদের লক্ষ্য",
                                style = MaterialTheme.typography.titleMedium,
                                color = YellowPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "৫নং উপাধি উত্তর ইউনিয়নের সকল নাগরিকের হাতের মুঠোয় প্রয়োজনীয় সরকারি সেবা, জরুরি যোগাযোগ, নোটিশ বোর্ড, নামাজের সময়সূচি এবং অভিযোগ জানানোর সহজ মাধ্যম পৌঁছে দেওয়ার লক্ষ্যে এই অ্যাপটি তৈরি করা হয়েছে।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:hmmainuddin71@gmail.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "আমাদের ৫নং উপাধি উত্তর ইউনিয়ন অ্যাপ প্রসঙ্গে")
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = YellowPrimary,
                                contentColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ইমেইল পাঠান", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { dialPhoneNumber(context, "01711000501") },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, AccentSky),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = AccentSky, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("যোগাযোগ", color = AccentSky)
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onOpenPrivacyPolicy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("developer_privacy_policy_button"),
                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("গোপনীয়তা নীতি ও তথ্যের উৎস", color = AccentEmerald, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notificationsFeed: List<AppNotificationItem>,
    notificationHelper: UnionNotificationHelper,
    onSendTestNotification: () -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit
) {
    var hasPermission by remember { mutableStateOf(notificationHelper.hasNotificationPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "বিজ্ঞপ্তি ও পুশ নোটিফিকেশন",
                subtitle = "তাৎক্ষণিক নোটিশ ও অভিযোগ আপডেট",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AccentAmber.copy(alpha = 0.14f)),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "নোটিফিকেশন অনুমতি প্রয়োজন",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = YellowPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "নতুন জরুরি নোটিশ ও অভিযোগের আপডেট পেতে অনুগ্রহ করে ডিভাইসে নোটিফিকেশন অনুমতি দিন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = YellowPrimary,
                                        contentColor = DeepBlack
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("অনুমতি প্রদান করুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSendTestNotification()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = YellowPrimary,
                                contentColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("টেস্ট নোটিফিকেশন", fontWeight = FontWeight.Bold)
                        }
                        if (notificationsFeed.any { it.isUnread }) {
                            OutlinedButton(
                                onClick = onMarkAllRead,
                                border = BorderStroke(1.dp, NavyBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("পঠিত চিহ্নিত", color = YellowPrimary)
                            }
                        }
                    }
                }

                if (notificationsFeed.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "কোনো নতুন বিজ্ঞপ্তি নেই",
                            subtitle = "নতুন নোটিশ বা অভিযোগের উত্তর এলে এখানে দেখা যাবে।"
                        )
                    }
                } else {
                    items(notificationsFeed, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.isUnread) NavyElevated else NavySurface
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (item.isUnread) YellowPrimary.copy(alpha = 0.6f) else NavyBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(YellowPrimary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = YellowPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        StatusBadge(text = item.timeLabel, color = AccentSky)
                                        if (item.isUnread) {
                                            StatusBadge(text = "নতুন", color = AccentEmerald)
                                        }
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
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

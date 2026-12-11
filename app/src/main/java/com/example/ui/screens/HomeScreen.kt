package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyPrayerTimes
import com.example.data.model.AppNotificationItem
import com.example.data.model.Notice
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.toBengaliDigits
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBengaliTimestamp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceVariant
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

private data class HomeServiceCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    userProfileState: UiState<UserProfile?>,
    noticesState: UiState<List<Notice>>,
    prayerTimes: DailyPrayerTimes,
    notificationsFeed: List<AppNotificationItem>,
    isAdmin: Boolean,
    onOpenNotices: () -> Unit,
    onOpenNoticeDetail: (Notice) -> Unit,
    onOpenUnionInfo: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenServiceGuide: () -> Unit,
    onOpenServiceApplication: () -> Unit,
    onOpenWards: () -> Unit,
    onOpenComplaints: () -> Unit,
    onOpenDeveloper: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (userProfileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { "সম্মানিত নাগরিক" } ?: "সম্মানিত নাগরিক"
    val wardNum = (profile?.wardNumber ?: 1L).toInt().coerceIn(1, 9)
    val unreadCount = notificationsFeed.count { it.isUnread }

    val serviceCards = listOf(
        HomeServiceCardItem(
            id = "service_notices",
            title = "নোটিশ বোর্ড",
            subtitle = "সর্বশেষ বিজ্ঞপ্তি",
            icon = Icons.Default.Campaign,
            accent = AccentAmber,
            onClick = onOpenNotices
        ),
        HomeServiceCardItem(
            id = "service_union_info",
            title = "ইউনিয়ন ও উপজেলা",
            subtitle = "পরিচিতি ও যোগাযোগ",
            icon = Icons.Default.AccountBalance,
            accent = AccentSky,
            onClick = onOpenUnionInfo
        ),
        HomeServiceCardItem(
            id = "service_emergency",
            title = "জরুরি সেবা",
            subtitle = "৯৯৯, থানা, অ্যাম্বুলেন্স",
            icon = Icons.Default.Emergency,
            accent = AccentCoral,
            onClick = onOpenEmergency
        ),
        HomeServiceCardItem(
            id = "service_prayer",
            title = "নামাজের সময়",
            subtitle = "${prayerTimes.nextPrayerName} • ${prayerTimes.nextPrayerTime.substringBefore(" (")}",
            icon = Icons.Default.Mosque,
            accent = AccentEmerald,
            onClick = onOpenPrayerTimes
        ),
        HomeServiceCardItem(
            id = "service_guide",
            title = "সেবা গাইড",
            subtitle = "সনদ ও লাইসেন্স নিয়ম",
            icon = Icons.Default.MenuBook,
            accent = AccentViolet,
            onClick = onOpenServiceGuide
        ),
        HomeServiceCardItem(
            id = "service_wards",
            title = "ওয়ার্ড ১–৯",
            subtitle = "মেম্বার ও গ্রাম তথ্য",
            icon = Icons.Default.LocationCity,
            accent = AccentTeal,
            onClick = onOpenWards
        ),
        HomeServiceCardItem(
            id = "service_complaint",
            title = "অভিযোগ দাখিল",
            subtitle = "সরাসরি সমাধান নিন",
            icon = Icons.Default.ReportProblem,
            accent = AccentOrange,
            onClick = onOpenComplaints
        ),
        HomeServiceCardItem(
            id = "service_developer",
            title = "ডেভেলপার",
            subtitle = "অ্যাপ ও নির্মাতা তথ্য",
            icon = Icons.Default.Code,
            accent = AccentIndigo,
            onClick = onOpenDeveloper
        ),
        HomeServiceCardItem(
            id = "service_all_applications",
            title = "সকল সেবা আবেদন",
            subtitle = "জন্ম নিবন্ধন, নাগরিকত্ব, ওয়ারিশ ও সকল সনদের অনলাইন আবেদন",
            icon = Icons.Default.Assignment,
            accent = AccentPink,
            onClick = onOpenServiceApplication
        )
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Greeting Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আসসালামু আলাইকুম,",
                            style = MaterialTheme.typography.bodySmall,
                            color = YellowPrimary
                        )
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onOpenWards,
                            color = YellowPrimary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("home_ward_chip")
                        ) {
                            Text(
                                text = "${toBengaliDigits(wardNum.toString())}নং ওয়ার্ড",
                                style = MaterialTheme.typography.labelMedium,
                                color = YellowPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }

                        Box {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(NavySurface)
                                    .border(1.dp, NavyBorder, CircleShape)
                                    .testTag("home_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "বিজ্ঞপ্তি",
                                    tint = YellowPrimary
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(AccentCoral)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Hero Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_union_banner),
                            contentDescription = "৫নং উপাধি উত্তর ইউনিয়ন",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            DeepBlack.copy(alpha = 0.92f),
                                            DeepBlack.copy(alpha = 0.55f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art),
                            contentDescription = "৫নং উপাধি উত্তর ইউনিয়ন লোগো",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, YellowPrimary, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = YellowPrimary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "স্মার্ট নাগরিক সেবা",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepBlack,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "আমাদের ৫নং উপাধি উত্তর ইউনিয়ন",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "মতলব দক্ষিণ উপজেলা • চাঁদপুর জেলা",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = YellowPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Admin Panel Entry (for verified Admins)
            if (isAdmin) {
                item {
                    Card(
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_admin_panel_card"),
                        colors = CardDefaults.cardColors(containerColor = YellowPrimary.copy(alpha = 0.14f)),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(YellowPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = DeepBlack
                                    )
                                }
                                Column {
                                    Text(
                                        text = "অ্যাডমিন কন্ট্রোল প্যানেল",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = YellowPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "নোটিশ, ইউনিয়ন তথ্য, ওয়ার্ড ও অভিযোগ পরিচালনা করুন",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "খুলুন",
                                tint = YellowPrimary
                            )
                        }
                    }
                }
            }

            // 4. Prayer Quick Strip
            item {
                Card(
                    onClick = onOpenPrayerTimes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_prayer_strip"),
                    colors = CardDefaults.cardColors(containerColor = NavySurfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AccentEmerald.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mosque,
                                    contentDescription = null,
                                    tint = AccentEmerald
                                )
                            }
                            Column {
                                Text(
                                    text = "পরবর্তী নামাজ: ${prayerTimes.nextPrayerName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = prayerTimes.countdownText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AccentEmerald
                                )
                            }
                        }
                        Text(
                            text = prayerTimes.nextPrayerTime.substringBefore(" ("),
                            style = MaterialTheme.typography.titleMedium,
                            color = YellowPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 5. Colorful Service Cards Grid (2 per row)
            item {
                SectionTitleRow(title = "ইউনিয়ন ডিজিটাল সেবা")
            }

            val rows = serviceCards.chunked(2)
            items(rows) { rowItems ->
                if (rowItems.size == 1) {
                    ServiceWideCard(
                        item = rowItems.first(),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { card ->
                            ServiceGridCard(
                                item = card,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 6. Notice Board Preview
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionTitleRow(
                    title = "সাম্প্রতিক নোটিশ বোর্ড",
                    actionText = "সব দেখুন",
                    onAction = onOpenNotices
                )
            }

            when (noticesState) {
                is UiState.Loading -> {
                    item {
                        LoadingStateView(message = "নোটিশ লোড হচ্ছে...")
                    }
                }
                is UiState.Error -> {
                    item {
                        ErrorStateView(message = noticesState.message)
                    }
                }
                is UiState.Success -> {
                    val notices = noticesState.data
                    if (notices.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "নোটিশ বোর্ড এখনো খালি",
                                subtitle = "বর্তমানে কোনো প্রকাশিত নোটিশ নেই। নতুন নোটিশ প্রকাশ হলে এখানে দেখতে পাবেন।",
                                actionLabel = if (isAdmin) "নতুন নোটিশ প্রকাশ করুন" else null,
                                onAction = if (isAdmin) onOpenAdminPanel else null
                            )
                        }
                    } else {
                        items(notices.take(4), key = { it.id }) { notice ->
                            NoticeCompactCard(
                                notice = notice,
                                onClick = { onOpenNoticeDetail(notice) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ServiceGridCard(
    item: HomeServiceCardItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.id),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            item.accent.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(item.accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ServiceWideCard(
    item: HomeServiceCardItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.id),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            item.accent.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(item.accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.accent,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "খুলুন",
                tint = item.accent
            )
        }
    }
}

@Composable
fun NoticeCompactCard(
    notice: Notice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("notice_card_${notice.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (notice.pinned) NavyElevated else NavySurface
        ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (notice.pinned) YellowPrimary.copy(alpha = 0.55f) else NavyBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = notice.categoryEnum().bengaliLabel,
                        color = if (notice.category == "URGENT") AccentCoral else YellowPrimary
                    )
                    if (notice.wardNumber > 0) {
                        StatusBadge(
                            text = "${toBengaliDigits(notice.wardNumber.toString())}নং ওয়ার্ড",
                            color = AccentSky
                        )
                    }
                }
                if (notice.pinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "পিন করা নোটিশ",
                        tint = YellowPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = notice.body,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = formatBengaliTimestamp(notice.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.75f)
            )
        }
    }
}

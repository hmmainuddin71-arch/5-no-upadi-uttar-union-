package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyPrayerTimes
import com.example.data.DefaultUnionData
import com.example.data.model.EmergencyCategory
import com.example.data.model.EmergencyService
import com.example.data.model.ServiceGuideItem
import com.example.data.model.UiState
import com.example.data.model.UnionInfo
import com.example.data.toBengaliDigits
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.dialPhoneNumber
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceVariant
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

@Composable
fun UnionInfoScreen(
    unionInfoState: UiState<UnionInfo>,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "ইউনিয়ন ও উপজেলা তথ্য",
                subtitle = "৫নং উপাধি উত্তর ইউনিয়ন • মতলব দক্ষিণ",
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
            when (unionInfoState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> Box(Modifier.padding(16.dp)) {
                    ErrorStateView(message = unionInfoState.message)
                }
                is UiState.Success -> {
                    val info = unionInfoState.data
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavyElevated),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_launcher_art),
                                            contentDescription = "ইউনিয়ন লোগো",
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .border(1.5.dp, YellowPrimary, CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                        Column {
                                            Text(
                                                text = info.unionName,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = YellowPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${info.upazilaName}, ${info.districtName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    if (info.description.isNotBlank()) {
                                        Text(
                                            text = info.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InfoStatBox(
                                    label = "আয়তন",
                                    value = info.areaSqKm.ifBlank { "১৫.৪২ বর্গ কি.মি." },
                                    accent = AccentSky,
                                    modifier = Modifier.weight(1f)
                                )
                                InfoStatBox(
                                    label = "মোট গ্রাম",
                                    value = "${toBengaliDigits(info.totalVillages.toString())} টি",
                                    accent = AccentEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                                InfoStatBox(
                                    label = "জনসংখ্যা",
                                    value = info.population.ifBlank { "২৬,৪৫০" },
                                    accent = YellowPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            OfficialContactCard(
                                role = "ইউপি চেয়ারম্যান",
                                name = info.chairmanName,
                                phone = info.chairmanPhone,
                                accent = YellowPrimary,
                                onCall = { dialPhoneNumber(context, info.chairmanPhone) }
                            )
                        }

                        item {
                            OfficialContactCard(
                                role = "ইউনিয়ন পরিষদ সচিব",
                                name = info.secretaryName,
                                phone = info.secretaryPhone,
                                accent = AccentSky,
                                onCall = { dialPhoneNumber(context, info.secretaryPhone) }
                            )
                        }

                        if (info.unoName.isNotBlank()) {
                            item {
                                OfficialContactCard(
                                    role = "উপজেলা প্রশাসন (UNO)",
                                    name = info.unoName,
                                    phone = info.unoPhone,
                                    accent = AccentEmerald,
                                    onCall = { dialPhoneNumber(context, info.unoPhone) }
                                )
                            }
                        }

                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, NavyBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentAmber)
                                        Text(
                                            text = "কার্যালয়ের ঠিকানা ও সময়সূচি",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = YellowPrimary
                                        )
                                    }
                                    Text(
                                        text = info.officeAddress.ifBlank { "উপাধি উত্তর ইউনিয়ন পরিষদ কমপ্লেক্স" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = AccentSky, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = info.officeHours.ifBlank { "রবি – বৃহস্পতি (সকাল ৯:০০ – বিকাল ৪:০০)" },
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
}

@Composable
private fun InfoStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OfficialContactCard(
    role: String,
    name: String,
    phone: String,
    accent: Color,
    onCall: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder)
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
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = accent)
                }
                Column {
                    Text(text = role, style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (phone.isNotBlank()) {
                        Text(
                            text = toBengaliDigits(phone),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            if (phone.isNotBlank()) {
                Button(
                    onClick = onCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = DeepBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "কল করুন", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কল", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EmergencyServicesScreen(
    emergencyState: UiState<List<EmergencyService>>,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "জরুরি সেবা ও হেল্পলাইন",
                subtitle = "২৪ ঘণ্টা তাৎক্ষণিক সহায়তা",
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
            when (emergencyState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> Box(Modifier.padding(16.dp)) {
                    ErrorStateView(message = emergencyState.message)
                }
                is UiState.Success -> {
                    val items = emergencyState.data
                    if (items.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            EmptyStateView(
                                title = "কোনো জরুরি নম্বর পাওয়া যায়নি",
                                subtitle = "অ্যাডমিন প্যানেল থেকে জরুরি নম্বর যোগ করুন।"
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items, key = { it.id }) { service ->
                                val catColor = when (service.categoryEnum()) {
                                    EmergencyCategory.POLICE -> AccentSky
                                    EmergencyCategory.FIRE -> AccentCoral
                                    EmergencyCategory.MEDICAL -> AccentEmerald
                                    EmergencyCategory.ELECTRICITY -> YellowPrimary
                                    EmergencyCategory.DISASTER -> AccentAmber
                                    EmergencyCategory.HELPLINE -> AccentViolet
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, catColor.copy(alpha = 0.42f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                StatusBadge(
                                                    text = service.categoryEnum().bengaliLabel,
                                                    color = catColor
                                                )
                                                if (service.available24x7) {
                                                    StatusBadge(text = "২৪/৭", color = AccentEmerald)
                                                }
                                            }
                                            Text(
                                                text = service.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (service.location.isNotBlank()) {
                                                Text(
                                                    text = service.location,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            Text(
                                                text = "হটলাইন: ${toBengaliDigits(service.phone)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = YellowPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Button(
                                            onClick = { dialPhoneNumber(context, service.phone) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = catColor,
                                                contentColor = DeepBlack
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("call_${service.id}")
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "কল করুন", modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("কল", fontWeight = FontWeight.Bold)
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
}

@Composable
fun PrayerTimetableScreen(
    prayerTimes: DailyPrayerTimes,
    onSendPrayerAlertPreview: () -> Unit,
    onBack: () -> Unit
) {
    val rows = listOf(
        Triple("ফজর", prayerTimes.fajr, AccentSky),
        Triple("সূর্যোদয়", prayerTimes.sunrise, AccentAmber),
        Triple("যোহর", prayerTimes.dhuhr, YellowPrimary),
        Triple("আসর", prayerTimes.asr, AccentEmerald),
        Triple("মাগরিব", prayerTimes.maghrib, AccentCoral),
        Triple("ইশা", prayerTimes.isha, AccentViolet),
        Triple("জুমা (শুক্রবার)", prayerTimes.jumuah, YellowPrimary)
    )

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "দৈনিক নামাজের সময়সূচি",
                subtitle = "৫নং উপাধি উত্তর ইউনিয়ন, চাঁদপুর",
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
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = NavyElevated)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(YellowPrimary.copy(alpha = 0.14f), Color.Transparent)
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prayerTimes.dateBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = YellowPrimary
                                )
                                Icon(Icons.Default.Mosque, contentDescription = null, tint = YellowPrimary)
                            }
                            Text(
                                text = "পরবর্তী ওয়াক্ত: ${prayerTimes.nextPrayerName}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${prayerTimes.nextPrayerTime} • ${prayerTimes.countdownText}",
                                style = MaterialTheme.typography.titleMedium,
                                color = AccentEmerald
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AccentSky.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.WbTwilight, contentDescription = null, tint = AccentSky)
                                Column {
                                    Text("সেহরি শেষ", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = prayerTimes.sehriEnd.substringBefore(" ("),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AccentSky,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.WbSunny, contentDescription = null, tint = AccentAmber)
                                Column {
                                    Text("ইফতার", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = prayerTimes.iftar.substringBefore(" ("),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AccentAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                items(rows) { (name, time, accent) ->
                    val isNext = name == prayerTimes.nextPrayerName
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isNext) NavySurfaceVariant else NavySurface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isNext) YellowPrimary else NavyBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isNext) YellowPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = time,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isNext) YellowPrimary else accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = onSendPrayerAlertPreview,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YellowPrimary,
                            contentColor = DeepBlack
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("নামাজের ওয়াক্ত নোটিফিকেশন টেস্ট করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceGuideScreen(
    onBack: () -> Unit
) {
    val guides = remember { DefaultUnionData.serviceGuides }
    var expandedId by remember { mutableStateOf<String?>(guides.firstOrNull()?.id) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "ইউনিয়ন সেবা গাইড",
                subtitle = "সনদ, ফি, প্রয়োজনীয় কাগজপত্র ও ধাপ",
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
                items(guides, key = { it.id }) { guide ->
                    ServiceGuideCard(
                        guide = guide,
                        expanded = expandedId == guide.id,
                        onToggle = {
                            expandedId = if (expandedId == guide.id) null else guide.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ServiceGuideCard(
    guide: ServiceGuideItem,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (expanded) YellowPrimary.copy(alpha = 0.6f) else NavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = YellowPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = guide.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = YellowPrimary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(text = guide.duration, color = AccentSky)
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = AccentEmerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = guide.fee,
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentEmerald,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(
                        text = "প্রয়োজনীয় কাগজপত্র:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    guide.requiredDocs.forEach { doc ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = YellowPrimary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = doc,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Text(
                        text = "আবেদনের ধাপসমূহ:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    guide.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${toBengaliDigits((idx + 1).toString())}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.toBengaliDigits
import com.example.notifications.UnionNotificationHelper
import com.example.ui.auth.signOutWithCredentialClear
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentSky
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userProfileState: UiState<UserProfile?>,
    fallbackName: String,
    fallbackEmail: String,
    fallbackPhotoUrl: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    notificationHelper: UnionNotificationHelper,
    onSaveProfile: (
        displayName: String,
        phone: String,
        wardNumber: Int,
        notificationsEnabled: Boolean,
        prayerAlertsEnabled: Boolean
    ) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDeveloper: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onDeleteAccount: (() -> Unit) -> Unit = {},
    isGuest: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var hasNotifPermission by remember { mutableStateOf(notificationHelper.hasNotificationPermission()) }
    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasNotifPermission = granted }

    if (isGuest) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyElevated),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "অতিথি মোড সক্রিয়",
                            style = MaterialTheme.typography.titleLarge,
                            color = YellowPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "আপনি এখন লগইন ছাড়াই ইউনিয়নের সকল সাধারণ তথ্য, জরুরি সেবা, ওয়ার্ড পরিচিতি ও নামাজের সময়সূচি দেখছেন। আপনার প্রোফাইল সংরক্ষণ, অভিযোগ দাখিল এবং সেবা আবেদনের জন্য Google দিয়ে সাইন ইন করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = onRequestSignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("guest_profile_sign_in_button"),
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
            item {
                ProfileLinkCard(
                    icon = Icons.Default.Notifications,
                    title = "বিজ্ঞপ্তি ও পুশ নোটিফিকেশন কেন্দ্র",
                    subtitle = "সাম্প্রতিক নোটিফিকেশন ও টেস্ট দেখুন",
                    accent = AccentSky,
                    onClick = onOpenNotifications,
                    testTag = "profile_notifications_link"
                )
            }
            item {
                ProfileLinkCard(
                    icon = Icons.Default.Code,
                    title = "ডেভেলপার পরিচিতি",
                    subtitle = "অ্যাপ নির্মাতা ও যোগাযোগের তথ্য",
                    accent = AccentIndigo,
                    onClick = onOpenDeveloper,
                    testTag = "profile_developer_link"
                )
            }
            item {
                ProfileLinkCard(
                    icon = Icons.Default.PrivacyTip,
                    title = "গোপনীয়তা নীতি ও তথ্যসূত্র",
                    subtitle = "তথ্য সুরক্ষা, দায়িত্বমুক্তি ও সরকারি পোর্টাল",
                    accent = AccentEmerald,
                    onClick = onOpenPrivacyPolicy,
                    testTag = "profile_privacy_link"
                )
            }
        }
        return
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (userProfileState) {
            is UiState.Loading -> LoadingStateView(message = "প্রোফাইল লোড হচ্ছে...")
            is UiState.Error -> Box(Modifier.padding(16.dp)) {
                ErrorStateView(message = userProfileState.message)
            }
            is UiState.Success -> {
                val profile = userProfileState.data
                var name by remember(profile?.displayName) {
                    mutableStateOf(profile?.displayName?.ifBlank { fallbackName } ?: fallbackName)
                }
                var phone by remember(profile?.phone) {
                    mutableStateOf(profile?.phone.orEmpty())
                }
                var wardNumber by remember(profile?.wardNumber) {
                    mutableIntStateOf((profile?.wardNumber ?: 1L).toInt().coerceIn(1, 9))
                }
                var notificationsEnabled by remember(profile?.notificationsEnabled) {
                    mutableStateOf(profile?.notificationsEnabled ?: true)
                }
                var prayerAlertsEnabled by remember(profile?.prayerAlertsEnabled) {
                    mutableStateOf(profile?.prayerAlertsEnabled ?: true)
                }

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
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                val avatarUrl = profile?.photoUrl?.ifBlank { fallbackPhotoUrl } ?: fallbackPhotoUrl
                                if (avatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = "ব্যবহারকারীর ছবি",
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, YellowPrimary, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(YellowPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = name.firstOrNull()?.toString() ?: "ন",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = DeepBlack,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = name.ifBlank { "নাগরিক" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge(
                                            text = "${toBengaliDigits(wardNumber.toString())}নং ওয়ার্ড",
                                            color = AccentSky
                                        )
                                        if (isAdmin) {
                                            StatusBadge(text = "অ্যাডমিন", color = YellowPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isAdmin) {
                        item {
                            ProfileLinkCard(
                                icon = Icons.Default.AdminPanelSettings,
                                title = "অ্যাডমিন প্যানেল",
                                subtitle = "নোটিশ, অভিযোগ ও ইউনিয়ন তথ্য পরিচালনা",
                                accent = YellowPrimary,
                                onClick = onOpenAdminPanel,
                                testTag = "profile_admin_button"
                            )
                        }
                    }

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
                                Text(
                                    text = "ব্যক্তিগত তথ্য ও সেটিংস",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = YellowPrimary,
                                    fontWeight = FontWeight.Bold
                                )

                                val fieldColors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = YellowPrimary,
                                    unfocusedBorderColor = NavyBorder,
                                    focusedContainerColor = NavyElevated.copy(alpha = 0.45f),
                                    unfocusedContainerColor = NavyElevated.copy(alpha = 0.3f)
                                )

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("পূর্ণ নাম") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors
                                )

                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("মোবাইল নম্বর") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors
                                )

                                Text(
                                    text = "আপনার ওয়ার্ড (১–৯)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = YellowPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    (1..9).forEach { w ->
                                        FilterChip(
                                            selected = wardNumber == w,
                                            onClick = { wardNumber = w },
                                            label = { Text("${toBengaliDigits(w.toString())}নং") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = YellowPrimary,
                                                selectedLabelColor = DeepBlack
                                            )
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "নোটিশ পুশ নোটিফিকেশন",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "নতুন জরুরি নোটিশ এলে সাথে সাথে সতর্কতা",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = notificationsEnabled,
                                        onCheckedChange = { notificationsEnabled = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DeepBlack,
                                            checkedTrackColor = YellowPrimary
                                        )
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "নামাজের সময়সূচি সতর্কতা",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "দৈনিক ওয়াক্ত অনুযায়ী রিমাইন্ডার",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = prayerAlertsEnabled,
                                        onCheckedChange = { prayerAlertsEnabled = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = DeepBlack,
                                            checkedTrackColor = AccentEmerald
                                        )
                                    )
                                }

                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    OutlinedButton(
                                        onClick = {
                                            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, YellowPrimary)
                                    ) {
                                        Text("ডিভাইস নোটিফিকেশন অনুমতি দিন", color = YellowPrimary)
                                    }
                                }

                                Button(
                                    onClick = {
                                        onSaveProfile(
                                            name,
                                            phone,
                                            wardNumber,
                                            notificationsEnabled,
                                            prayerAlertsEnabled
                                        )
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_profile_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = YellowPrimary,
                                        contentColor = DeepBlack
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("সেটিংস সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        ProfileLinkCard(
                            icon = Icons.Default.Notifications,
                            title = "বিজ্ঞপ্তি ও পুশ নোটিফিকেশন কেন্দ্র",
                            subtitle = "সাম্প্রতিক নোটিফিকেশন ও টেস্ট দেখুন",
                            accent = AccentSky,
                            onClick = onOpenNotifications,
                            testTag = "profile_notifications_link"
                        )
                    }

                    item {
                        ProfileLinkCard(
                            icon = Icons.Default.Code,
                            title = "ডেভেলপার পরিচিতি",
                            subtitle = "অ্যাপ নির্মাতা ও যোগাযোগের তথ্য",
                            accent = AccentIndigo,
                            onClick = onOpenDeveloper,
                            testTag = "profile_developer_link"
                        )
                    }

                    item {
                        ProfileLinkCard(
                            icon = Icons.Default.PrivacyTip,
                            title = "গোপনীয়তা নীতি ও তথ্যসূত্র",
                            subtitle = "তথ্য সুরক্ষা, দায়িত্বমুক্তি ও সরকারি পোর্টাল",
                            accent = AccentEmerald,
                            onClick = onOpenPrivacyPolicy,
                            testTag = "profile_privacy_link"
                        )
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                signOutWithCredentialClear(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sign_out_button"),
                            border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                tint = YellowPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("লগ আউট করুন", color = YellowPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = { showDeleteConfirmDialog = true },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("delete_account_button"),
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteForever,
                                contentDescription = null,
                                tint = StatusError
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("অ্যাকাউন্ট ও ডেটা মুছে ফেলুন", color = StatusError, fontWeight = FontWeight.Bold)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }

                if (showDeleteConfirmDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteConfirmDialog = false },
                        containerColor = NavySurface,
                        title = {
                            Text(
                                text = "অ্যাকাউন্ট স্থায়ীভাবে মুছবেন?",
                                color = StatusError,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "আপনার প্রোফাইল ও অপেক্ষমান সকল আবেদন/অভিযোগ স্থায়ীভাবে মুছে যাবে। এই কাজটি আর ফিরিয়ে নেওয়া যাবে না।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showDeleteConfirmDialog = false
                                    onDeleteAccount {
                                        signOutWithCredentialClear(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StatusError,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("confirm_delete_account_button")
                            ) {
                                Text("হ্যাঁ, মুছে ফেলুন", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteConfirmDialog = false }) {
                                Text("বাতিল", color = TextSecondary)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileLinkCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent)
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = accent
            )
        }
    }
}

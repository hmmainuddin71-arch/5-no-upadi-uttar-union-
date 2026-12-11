package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentSky
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = NavyBackground,
        topBar = {
            SubScreenTopBar(
                title = "গোপনীয়তা নীতি ও তথ্যসূত্র",
                subtitle = "Play Store নীতিমালা ও নাগরিক তথ্য সুরক্ষা",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    PolicySectionCard(
                        icon = Icons.Default.Info,
                        accent = AccentAmber,
                        title = "দায়িত্বমুক্তি (Disclaimer) ও তথ্যের উৎস",
                        body = "‘আমাদের ৫নং উপাধি উত্তর ইউনিয়ন’ একটি নাগরিক সহায়ক ডিজিটাল তথ্য ও কমিউনিটি সেবা অ্যাপ। ইউনিয়নের বাসিন্দাদের দৈনন্দিন তথ্য, জরুরি যোগাযোগ, নামাজের সময়সূচি এবং সেবার নিয়মাবলি সহজলভ্য করতে এটি তৈরি করা হয়েছে।\n\nসরকারি জন্ম নিবন্ধন, জাতীয় পরিচয়পত্র ও জাতীয় তথ্য বাতায়ন সংক্রান্ত আনুষ্ঠানিক যাচাইয়ের জন্য নিচের অফিসিয়াল সরকারি পোর্টালসমূহ ব্যবহার করুন।"
                    )
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, AccentSky.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "সরকারি অফিসিয়াল পোর্টাল (তথ্যসূত্র)",
                                style = MaterialTheme.typography.titleMedium,
                                color = AccentSky,
                                fontWeight = FontWeight.Bold
                            )
                            OfficialPortalButton(
                                label = "জাতীয় তথ্য বাতায়ন (bangladesh.gov.bd)",
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://bangladesh.gov.bd"))
                                    )
                                }
                            )
                            OfficialPortalButton(
                                label = "জন্ম ও মৃত্যু নিবন্ধন (bdris.gov.bd)",
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://bdris.gov.bd"))
                                    )
                                }
                            )
                            OfficialPortalButton(
                                label = "জাতীয় পরিচয়পত্র সেবা (services.nidw.gov.bd)",
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://services.nidw.gov.bd"))
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Default.PrivacyTip,
                        accent = YellowPrimary,
                        title = "সংগৃহীত তথ্য ও ব্যবহারের উদ্দেশ্য",
                        body = "আপনি Google দিয়ে সাইন ইন করলে আপনার নাম, ইমেইল, প্রোফাইল ছবি, ওয়ার্ড নম্বর এবং ঐচ্ছিকভাবে মোবাইল নম্বর সংরক্ষণ করা হয়। এছাড়া আপনি নিজে কোনো অভিযোগ বা সেবা আবেদন জমা দিলে কেবল সেই তথ্যসমূহ ইউনিয়ন পর্যায়ে সেবা প্রদানের জন্য সংরক্ষিত থাকে।\n\nআমরা কোনো তৃতীয় পক্ষের বিজ্ঞাপন বা বাণিজ্যিক প্রতিষ্ঠানের কাছে আপনার ব্যক্তিগত তথ্য বিক্রি বা শেয়ার করি না।"
                    )
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Default.Security,
                        accent = AccentEmerald,
                        title = "তথ্য সুরক্ষা ও অ্যাকাউন্ট মুছে ফেলা",
                        body = "সকল ক্লাউড তথ্য Google Firebase Authentication ও Cloud Firestore-এর নিরাপদ এনক্রিপ্টেড পরিবেশে সংরক্ষিত থাকে। একজন নাগরিকের অভিযোগ ও সেবা আবেদন কেবল তিনি নিজে এবং অনুমোদিত ইউনিয়ন অ্যাডমিন দেখতে পারেন।\n\nআপনি যেকোনো সময় অ্যাপের ‘প্রোফাইল > অ্যাকাউন্ট ও ডেটা মুছে ফেলুন’ অপশন ব্যবহার করে আপনার অ্যাকাউন্ট এবং ব্যক্তিগত প্রোফাইল স্থায়ীভাবে মুছে ফেলতে পারবেন। কারিগরি সহায়তার জন্য ইমেইল করুন: hmmainuddin71@gmail.com"
                    )
                }
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun OfficialPortalButton(
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_${label.hashCode()}"),
        border = BorderStroke(1.dp, AccentSky.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "পোর্টাল খুলুন",
                tint = AccentSky,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

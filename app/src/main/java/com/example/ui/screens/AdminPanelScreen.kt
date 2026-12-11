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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.DefaultUnionData
import com.example.data.model.Complaint
import com.example.data.model.ComplaintStatus
import com.example.data.model.EmergencyCategory
import com.example.data.model.EmergencyService
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.ServiceApplication
import com.example.data.model.ServiceApplicationStatus
import com.example.data.model.UiState
import com.example.data.model.UnionInfo
import com.example.data.model.WardInfo
import com.example.data.toBengaliDigits
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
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
fun AdminPanelScreen(
    isAdmin: Boolean,
    isBusy: Boolean,
    noticesState: UiState<List<Notice>>,
    allComplaintsState: UiState<List<Complaint>>,
    allServiceApplicationsState: UiState<List<ServiceApplication>>,
    unionInfoState: UiState<UnionInfo>,
    wardsState: UiState<List<WardInfo>>,
    emergencyState: UiState<List<EmergencyService>>,
    onCreateOrUpdateNotice: (
        editingId: String?,
        title: String,
        body: String,
        category: NoticeCategory,
        pinned: Boolean,
        wardNumber: Int,
        published: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onUpdateComplaint: (String, ComplaintStatus, String) -> Unit,
    onUpdateServiceApplication: (String, ServiceApplicationStatus, String) -> Unit,
    onSaveUnionInfo: (UnionInfo) -> Unit,
    onSaveWardInfo: (WardInfo) -> Unit,
    onAddEmergencyService: (String, EmergencyCategory, String, String, () -> Unit) -> Unit,
    onDeleteEmergencyService: (String) -> Unit,
    onSeedCloudData: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingNotice by remember { mutableStateOf<Notice?>(null) }
    var showCreateNoticeDialog by remember { mutableStateOf(false) }
    var reviewingComplaint by remember { mutableStateOf<Complaint?>(null) }
    var reviewingApplication by remember { mutableStateOf<ServiceApplication?>(null) }
    var showAddEmergencyDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "অ্যাডমিন কন্ট্রোল প্যানেল",
                subtitle = "নোটিশ, অভিযোগ ও ইউনিয়ন তথ্য ব্যবস্থাপনা",
                onBack = onBack
            )
        }
    ) { padding ->
        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                ErrorStateView(message = "এই প্যানেলটি শুধুমাত্র অনুমোদিত ইউনিয়ন পরিষদ অ্যাডমিনের জন্য সংরক্ষিত।")
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NavySurface,
                    contentColor = YellowPrimary,
                    edgePadding = 12.dp,
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = YellowPrimary
                        )
                    }
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("নোটিশ") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("অভিযোগ") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("সেবা আবেদন") })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("ইউনিয়ন তথ্য") })
                    Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text("ওয়ার্ড ও জরুরি") })
                }

                when (selectedTab) {
                    // Tab 0: Notices CRUD
                    0 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            editingNotice = null
                                            showCreateNoticeDialog = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_add_notice_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = YellowPrimary,
                                            contentColor = DeepBlack
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("নতুন নোটিশ", fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = onSeedCloudData,
                                        enabled = !isBusy,
                                        border = BorderStroke(1.dp, AccentEmerald),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ডেটা সিড", color = AccentEmerald)
                                    }
                                }
                            }

                            when (noticesState) {
                                is UiState.Loading -> item { LoadingStateView() }
                                is UiState.Error -> item { ErrorStateView(message = noticesState.message) }
                                is UiState.Success -> {
                                    if (noticesState.data.isEmpty()) {
                                        item {
                                            EmptyStateView(
                                                title = "কোনো নোটিশ নেই",
                                                subtitle = "উপরের 'নতুন নোটিশ' বোতামে ট্যাপ করে নোটিশ প্রকাশ করুন।"
                                            )
                                        }
                                    } else {
                                        items(noticesState.data, key = { it.id }) { notice ->
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(1.dp, NavyBorder)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            StatusBadge(notice.categoryEnum().bengaliLabel, YellowPrimary)
                                                            if (notice.pinned) StatusBadge("পিন্ড", AccentEmerald)
                                                            if (!notice.published) StatusBadge("খসড়া", StatusWarning)
                                                        }
                                                        Row {
                                                            IconButton(onClick = {
                                                                editingNotice = notice
                                                                showCreateNoticeDialog = true
                                                            }) {
                                                                Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = AccentSky)
                                                            }
                                                            IconButton(onClick = { onDeleteNotice(notice.id) }) {
                                                                Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", tint = StatusError)
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = notice.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = notice.body,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary,
                                                        maxLines = 3
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 1: Complaints Management
                    1 -> {
                        when (allComplaintsState) {
                            is UiState.Loading -> LoadingStateView()
                            is UiState.Error -> Box(Modifier.padding(16.dp)) {
                                ErrorStateView(message = allComplaintsState.message)
                            }
                            is UiState.Success -> {
                                val list = allComplaintsState.data
                                if (list.isEmpty()) {
                                    Box(Modifier.padding(16.dp)) {
                                        EmptyStateView(
                                            title = "কোনো নাগরিক অভিযোগ নেই",
                                            subtitle = "নাগরিকরা অভিযোগ দাখিল করলে এখানে পর্যালোচনা করতে পারবেন।"
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(list, key = { it.id }) { item ->
                                            val st = item.statusEnum()
                                            val stColor = when (st) {
                                                ComplaintStatus.PENDING -> StatusWarning
                                                ComplaintStatus.IN_REVIEW -> StatusInfo
                                                ComplaintStatus.RESOLVED -> StatusSuccess
                                                ComplaintStatus.REJECTED -> StatusError
                                            }
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(1.dp, NavyBorder)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        StatusBadge(st.bengaliLabel, stColor)
                                                        StatusBadge("${toBengaliDigits(item.wardNumber.toString())}নং ওয়ার্ড", AccentSky)
                                                    }
                                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                    Text(
                                                        text = "অভিযোগকারী: ${item.reporterName} (${toBengaliDigits(item.reporterPhone)})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = YellowPrimary
                                                    )
                                                    Button(
                                                        onClick = { reviewingComplaint = item },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = YellowPrimary,
                                                            contentColor = DeepBlack
                                                        ),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("অবস্থা পরিবর্তন ও উত্তর দিন", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Service Applications Management
                    2 -> {
                        when (allServiceApplicationsState) {
                            is UiState.Loading -> LoadingStateView()
                            is UiState.Error -> Box(Modifier.padding(16.dp)) {
                                ErrorStateView(message = allServiceApplicationsState.message)
                            }
                            is UiState.Success -> {
                                val list = allServiceApplicationsState.data
                                if (list.isEmpty()) {
                                    Box(Modifier.padding(16.dp)) {
                                        EmptyStateView(
                                            title = "কোনো সেবা আবেদন নেই",
                                            subtitle = "নাগরিকরা সনদ বা সেবার জন্য আবেদন করলে এখানে পর্যালোচনা করতে পারবেন।"
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(list, key = { it.id }) { app ->
                                            val st = app.statusEnum()
                                            val stColor = when (st) {
                                                ServiceApplicationStatus.PENDING -> StatusWarning
                                                ServiceApplicationStatus.IN_REVIEW -> StatusInfo
                                                ServiceApplicationStatus.APPROVED -> StatusSuccess
                                                ServiceApplicationStatus.REJECTED -> StatusError
                                            }
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(1.dp, NavyBorder)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        StatusBadge(st.bengaliLabel, stColor)
                                                        StatusBadge(app.serviceTypeEnum().bengaliLabel, AccentPink)
                                                        StatusBadge("${toBengaliDigits(app.wardNumber.toString())}নং ওয়ার্ড", AccentSky)
                                                    }
                                                    Text(app.applicantName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = "পিতা/স্বামী: ${app.fatherOrHusbandName} • গ্রাম: ${app.village}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                    Text(
                                                        text = "এনআইডি/নিবন্ধন: ${toBengaliDigits(app.nidOrBirthReg)} • মোবাইল: ${toBengaliDigits(app.phone)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = YellowPrimary
                                                    )
                                                    if (app.details.isNotBlank()) {
                                                        Text(app.details, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                    }
                                                    Button(
                                                        onClick = { reviewingApplication = app },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = YellowPrimary,
                                                            contentColor = DeepBlack
                                                        ),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("যাচাই ও অনুমোদন দিন", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 3: Union & Upazila Info Editor
                    3 -> {
                        val current = (unionInfoState as? UiState.Success)?.data ?: DefaultUnionData.defaultUnionInfo
                        var unionName by remember(current) { mutableStateOf(current.unionName) }
                        var upazilaName by remember(current) { mutableStateOf(current.upazilaName) }
                        var districtName by remember(current) { mutableStateOf(current.districtName) }
                        var chairmanName by remember(current) { mutableStateOf(current.chairmanName) }
                        var chairmanPhone by remember(current) { mutableStateOf(current.chairmanPhone) }
                        var secretaryName by remember(current) { mutableStateOf(current.secretaryName) }
                        var secretaryPhone by remember(current) { mutableStateOf(current.secretaryPhone) }
                        var unoName by remember(current) { mutableStateOf(current.unoName) }
                        var unoPhone by remember(current) { mutableStateOf(current.unoPhone) }
                        var officeAddress by remember(current) { mutableStateOf(current.officeAddress) }
                        var officeHours by remember(current) { mutableStateOf(current.officeHours) }
                        var description by remember(current) { mutableStateOf(current.description) }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(value = unionName, onValueChange = { unionName = it }, label = { Text("ইউনিয়নের নাম") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = upazilaName, onValueChange = { upazilaName = it }, label = { Text("উপজেলার নাম") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = districtName, onValueChange = { districtName = it }, label = { Text("জেলার নাম") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = chairmanName, onValueChange = { chairmanName = it }, label = { Text("চেয়ারম্যানের নাম") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = chairmanPhone, onValueChange = { chairmanPhone = it }, label = { Text("চেয়ারম্যানের মোবাইল") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = secretaryName, onValueChange = { secretaryName = it }, label = { Text("সচিবের নাম") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = secretaryPhone, onValueChange = { secretaryPhone = it }, label = { Text("সচিবের মোবাইল") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = unoName, onValueChange = { unoName = it }, label = { Text("ইউএনও (UNO)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = unoPhone, onValueChange = { unoPhone = it }, label = { Text("ইউএনও মোবাইল") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = officeAddress, onValueChange = { officeAddress = it }, label = { Text("কার্যালয়ের ঠিকানা") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = officeHours, onValueChange = { officeHours = it }, label = { Text("অফিস সময়সূচি") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("সংক্ষিপ্ত পরিচিতি") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                            Button(
                                onClick = {
                                    onSaveUnionInfo(
                                        current.copy(
                                            unionName = unionName,
                                            upazilaName = upazilaName,
                                            districtName = districtName,
                                            chairmanName = chairmanName,
                                            chairmanPhone = chairmanPhone,
                                            secretaryName = secretaryName,
                                            secretaryPhone = secretaryPhone,
                                            unoName = unoName,
                                            unoPhone = unoPhone,
                                            officeAddress = officeAddress,
                                            officeHours = officeHours,
                                            description = description
                                        )
                                    )
                                },
                                enabled = !isBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = YellowPrimary,
                                    contentColor = DeepBlack
                                )
                            ) {
                                Text("ইউনিয়ন তথ্য সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Tab 4: Wards & Emergency Management
                    4 -> {
                        val wards = (wardsState as? UiState.Success)?.data ?: DefaultUnionData.defaultWards
                        var selectedWardNum by remember { mutableIntStateOf(1) }
                        val wardObj = wards.firstOrNull { it.wardNumber.toInt() == selectedWardNum }
                            ?: DefaultUnionData.defaultWards.first()

                        var wTitle by remember(wardObj) { mutableStateOf(wardObj.title) }
                        var wVillages by remember(wardObj) { mutableStateOf(wardObj.villages) }
                        var wMember by remember(wardObj) { mutableStateOf(wardObj.memberName) }
                        var wMemberPhone by remember(wardObj) { mutableStateOf(wardObj.memberPhone) }
                        var wLandmarks by remember(wardObj) { mutableStateOf(wardObj.landmarks) }

                        val emergencies = (emergencyState as? UiState.Success)?.data.orEmpty()

                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text("ওয়ার্ড তথ্য হালনাগাদ (১–৯)", style = MaterialTheme.typography.titleMedium, color = YellowPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    (1..9).forEach { w ->
                                        FilterChip(
                                            selected = selectedWardNum == w,
                                            onClick = { selectedWardNum = w },
                                            label = { Text("${toBengaliDigits(w.toString())}নং") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = YellowPrimary,
                                                selectedLabelColor = DeepBlack
                                            )
                                        )
                                    }
                                }
                            }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = wTitle, onValueChange = { wTitle = it }, label = { Text("ওয়ার্ড শিরোনাম") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = wVillages, onValueChange = { wVillages = it }, label = { Text("গ্রামসমূহ") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = wMember, onValueChange = { wMember = it }, label = { Text("ইউপি সদস্যের নাম") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = wMemberPhone, onValueChange = { wMemberPhone = it }, label = { Text("সদস্যের মোবাইল") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = wLandmarks, onValueChange = { wLandmarks = it }, label = { Text("গুরুত্বপূর্ণ স্থান") }, modifier = Modifier.fillMaxWidth())
                                    Button(
                                        onClick = {
                                            onSaveWardInfo(
                                                wardObj.copy(
                                                    title = wTitle,
                                                    villages = wVillages,
                                                    memberName = wMember,
                                                    memberPhone = wMemberPhone,
                                                    landmarks = wLandmarks
                                                )
                                            )
                                        },
                                        enabled = !isBusy,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = DeepBlack)
                                    ) {
                                        Text("${toBengaliDigits(selectedWardNum.toString())}নং ওয়ার্ড সেভ করুন", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("ক্লাউড জরুরি সেবা", style = MaterialTheme.typography.titleMedium, color = YellowPrimary)
                                    Button(
                                        onClick = { showAddEmergencyDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentSky, contentColor = DeepBlack)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("যোগ করুন")
                                    }
                                }
                            }

                            items(emergencies.filter { !it.id.startsWith("em_") }, key = { it.id }) { svc ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, NavyBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(svc.title, style = MaterialTheme.typography.titleSmall)
                                            Text(toBengaliDigits(svc.phone), style = MaterialTheme.typography.bodySmall, color = YellowPrimary)
                                        }
                                        IconButton(onClick = { onDeleteEmergencyService(svc.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", tint = StatusError)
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

    if (showCreateNoticeDialog) {
        NoticeEditorDialog(
            initial = editingNotice,
            isBusy = isBusy,
            onDismiss = { showCreateNoticeDialog = false },
            onSave = { title, body, category, pinned, wardNum, published ->
                onCreateOrUpdateNotice(
                    editingNotice?.id,
                    title,
                    body,
                    category,
                    pinned,
                    wardNum,
                    published
                ) {
                    showCreateNoticeDialog = false
                }
            }
        )
    }

    if (reviewingComplaint != null) {
        ComplaintReviewDialog(
            complaint = reviewingComplaint!!,
            isBusy = isBusy,
            onDismiss = { reviewingComplaint = null },
            onSave = { status, reply ->
                onUpdateComplaint(reviewingComplaint!!.id, status, reply)
                reviewingComplaint = null
            }
        )
    }

    if (showAddEmergencyDialog) {
        AddEmergencyDialog(
            isBusy = isBusy,
            onDismiss = { showAddEmergencyDialog = false },
            onAdd = { title, cat, phone, location ->
                onAddEmergencyService(title, cat, phone, location) {
                    showAddEmergencyDialog = false
                }
            }
        )
    }

    if (reviewingApplication != null) {
        ServiceApplicationReviewDialog(
            application = reviewingApplication!!,
            isBusy = isBusy,
            onDismiss = { reviewingApplication = null },
            onSave = { status, note ->
                onUpdateServiceApplication(reviewingApplication!!.id, status, note)
                reviewingApplication = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoticeEditorDialog(
    initial: Notice?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, NoticeCategory, Boolean, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var body by remember { mutableStateOf(initial?.body.orEmpty()) }
    var category by remember { mutableStateOf(initial?.categoryEnum() ?: NoticeCategory.GENERAL) }
    var pinned by remember { mutableStateOf(initial?.pinned ?: false) }
    var wardNumber by remember { mutableIntStateOf((initial?.wardNumber ?: 0L).toInt()) }
    var published by remember { mutableStateOf(initial?.published ?: true) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = {
            Text(
                text = if (initial == null) "নতুন নোটিশ প্রকাশ" else "নোটিশ সম্পাদনা",
                color = YellowPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("শিরোনাম") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("বিস্তারিত বিবরণ") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("ক্যাটাগরি", style = MaterialTheme.typography.labelLarge, color = YellowPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoticeCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.bengaliLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = YellowPrimary,
                                selectedLabelColor = DeepBlack
                            )
                        )
                    }
                }
                Text("লক্ষ্য ওয়ার্ড (০ = সকল ওয়ার্ড)", style = MaterialTheme.typography.labelLarge, color = YellowPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..9).forEach { w ->
                        FilterChip(
                            selected = wardNumber == w,
                            onClick = { wardNumber = w },
                            label = { Text(if (w == 0) "সকল" else toBengaliDigits(w.toString())) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = pinned,
                        onCheckedChange = { pinned = it },
                        colors = CheckboxDefaults.colors(checkedColor = YellowPrimary, checkmarkColor = DeepBlack)
                    )
                    Text("হোম স্ক্রিনে পিন করুন")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = published,
                        onCheckedChange = { published = it },
                        colors = CheckboxDefaults.colors(checkedColor = AccentEmerald, checkmarkColor = DeepBlack)
                    )
                    Text("প্রকাশিত (নাগরিকরা দেখতে পাবেন)")
                }
                if (err != null) {
                    Text(err!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length < 3 || body.trim().length < 5) {
                        err = "শিরোনাম (কমপক্ষে ৩ অক্ষর) এবং বিবরণ (কমপক্ষে ৫ অক্ষর) লিখুন।"
                    } else {
                        onSave(title, body, category, pinned, wardNumber, published)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = DeepBlack)
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComplaintReviewDialog(
    complaint: Complaint,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (ComplaintStatus, String) -> Unit
) {
    var status by remember { mutableStateOf(complaint.statusEnum()) }
    var reply by remember { mutableStateOf(complaint.adminReply) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = { Text("অভিযোগ পর্যালোচনা", color = YellowPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(complaint.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ComplaintStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.bengaliLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = YellowPrimary,
                                selectedLabelColor = DeepBlack
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = reply,
                    onValueChange = { reply = it },
                    label = { Text("প্রশাসনিক উত্তর / মন্তব্য") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(status, reply) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = DeepBlack)
            ) {
                Text("আপডেট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEmergencyDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, EmergencyCategory, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(EmergencyCategory.HELPLINE) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = { Text("জরুরি নম্বর যোগ করুন", color = YellowPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("সেবার নাম") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("ফোন নম্বর") })
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("অবস্থান / বিবরণ") })
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EmergencyCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.bengaliLabel) }
                        )
                    }
                }
                if (err != null) Text(err!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || phone.isBlank()) {
                        err = "সেবার নাম এবং ফোন নম্বর আবশ্যক।"
                    } else {
                        onAdd(title, category, phone, location)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = DeepBlack)
            ) {
                Text("যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceApplicationReviewDialog(
    application: ServiceApplication,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (ServiceApplicationStatus, String) -> Unit
) {
    var status by remember { mutableStateOf(application.statusEnum()) }
    var note by remember { mutableStateOf(application.adminNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = { Text("সেবা আবেদন পর্যালোচনা", color = YellowPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${application.serviceTypeEnum().bengaliLabel} — ${application.applicantName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceApplicationStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.bengaliLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = YellowPrimary,
                                selectedLabelColor = DeepBlack
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("প্রশাসনিক নোট / নির্দেশনা") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(status, note) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = DeepBlack)
            ) {
                Text("আপডেট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        }
    )
}

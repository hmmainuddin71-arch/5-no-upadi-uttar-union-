package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.UiState
import com.example.data.toBengaliDigits
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatBengaliTimestamp
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentSky
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YellowPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticesScreen(
    noticesState: UiState<List<Notice>>,
    isAdmin: Boolean,
    selectedNoticeForSheet: Notice?,
    onSelectNotice: (Notice?) -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<NoticeCategory?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ইউনিয়ন নোটিশ বোর্ড",
                    style = MaterialTheme.typography.headlineSmall,
                    color = YellowPrimary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notices_search_input"),
                    placeholder = { Text("নোটিশ খুঁজুন...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = YellowPrimary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "মুছুন", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = YellowPrimary,
                        unfocusedBorderColor = NavyBorder,
                        focusedContainerColor = NavySurface,
                        unfocusedContainerColor = NavySurface
                    )
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("সব নোটিশ") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = YellowPrimary,
                                selectedLabelColor = DeepBlack
                            )
                        )
                    }
                    items(NoticeCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(category.bengaliLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = YellowPrimary,
                                selectedLabelColor = DeepBlack
                            )
                        )
                    }
                }
            }

            when (noticesState) {
                is UiState.Loading -> {
                    LoadingStateView(message = "নোটিশ বোর্ড লোড হচ্ছে...")
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        ErrorStateView(message = noticesState.message)
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(noticesState.data, searchQuery, selectedCategory) {
                        noticesState.data.filter { notice ->
                            val matchesCat = selectedCategory == null || notice.categoryEnum() == selectedCategory
                            val q = searchQuery.trim()
                            val matchesSearch = q.isEmpty() ||
                                notice.title.contains(q, ignoreCase = true) ||
                                notice.body.contains(q, ignoreCase = true)
                            matchesCat && matchesSearch
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateView(
                                title = "কোনো নোটিশ পাওয়া যায়নি",
                                subtitle = if (searchQuery.isNotBlank() || selectedCategory != null) {
                                    "অনুসন্ধান বা ফিল্টার পরিবর্তন করে আবার চেষ্টা করুন।"
                                } else {
                                    "এখনো কোনো নোটিশ প্রকাশ করা হয়নি।"
                                },
                                actionLabel = if (isAdmin) "নোটিশ যোগ করুন" else null,
                                onAction = if (isAdmin) onOpenAdminPanel else null
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { notice ->
                                NoticeCompactCard(
                                    notice = notice,
                                    onClick = { onSelectNotice(notice) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            FloatingActionButton(
                onClick = onOpenAdminPanel,
                containerColor = YellowPrimary,
                contentColor = DeepBlack,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("notices_admin_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "নতুন নোটিশ")
            }
        }
    }

    if (selectedNoticeForSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { onSelectNotice(null) },
            containerColor = NavySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(
                        text = selectedNoticeForSheet.categoryEnum().bengaliLabel,
                        color = if (selectedNoticeForSheet.category == "URGENT") AccentCoral else YellowPrimary
                    )
                    StatusBadge(
                        text = if (selectedNoticeForSheet.wardNumber > 0) {
                            "${toBengaliDigits(selectedNoticeForSheet.wardNumber.toString())}নং ওয়ার্ড"
                        } else {
                            "সকল ওয়ার্ড"
                        },
                        color = AccentSky
                    )
                }

                Text(
                    text = selectedNoticeForSheet.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = YellowPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "প্রকাশিত: ${formatBengaliTimestamp(selectedNoticeForSheet.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )

                Text(
                    text = selectedNoticeForSheet.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

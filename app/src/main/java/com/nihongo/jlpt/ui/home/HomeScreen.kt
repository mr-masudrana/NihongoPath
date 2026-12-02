package com.nihongo.jlpt.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    onOpenLesson: (Int) -> Unit,
    onOpenReview: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val level by vm.level.collectAsStateWithLifecycle()
    val rows by vm.rows.collectAsStateWithLifecycle()
    val due by vm.dueCount.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("日本語パス", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("JLPT N5 / N4", style = MaterialTheme.typography.labelLarge)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🔥 ${stats.streak} দিন", style = MaterialTheme.typography.titleMedium)
                    Text("আজ: ${stats.todayCount} টি", style = MaterialTheme.typography.labelMedium)
                }
            }

            TabRow(selectedTabIndex = if (level == "N5") 0 else 1) {
                Tab(selected = level == "N5", onClick = { vm.selectLevel("N5") }, text = { Text("N5") })
                Tab(selected = level == "N4", onClick = { vm.selectLevel("N4") }, text = { Text("N4") })
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("আজকের রিভিউ", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (due > 0) "$due টি কার্ড রিভিউয়ের অপেক্ষায়"
                                else "এখন কোনো কার্ড বাকি নেই। লেসন থেকে শব্দ যোগ করুন।",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = onOpenReview, enabled = due > 0) { Text("রিভিউ শুরু করুন") }
                        }
                    }
                }

                if (rows.isEmpty()) {
                    item {
                        Text(
                            if (level == "N5") "লেসন লোড হচ্ছে…" else "N4 লেসন শীঘ্রই যোগ হবে।",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                items(rows, key = { it.lesson.id }) { row ->
                    val l = row.lesson
                    val p = row.progress
                    Card(onClick = { onOpenLesson(l.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("লেসন ${l.id}", style = MaterialTheme.typography.labelMedium)
                            Text(l.titleJa, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(l.titleBn, style = MaterialTheme.typography.bodyMedium)
                            val status = when {
                                p == null -> "শুরু হয়নি"
                                p.completed -> "✓ সম্পন্ন · সেরা স্কোর ${p.bestQuizScore}%"
                                p.bestQuizScore > 0 -> "চলছে · সেরা স্কোর ${p.bestQuizScore}%"
                                else -> "চলছে"
                            }
                            Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

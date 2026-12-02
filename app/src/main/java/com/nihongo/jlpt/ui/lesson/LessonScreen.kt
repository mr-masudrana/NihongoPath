package com.nihongo.jlpt.ui.lesson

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LessonScreen(
    onBack: () -> Unit,
    onQuiz: (Int) -> Unit,
    vm: LessonViewModel = hiltViewModel()
) {
    val lesson by vm.lesson.collectAsStateWithLifecycle()
    val vocab by vm.vocab.collectAsStateWithLifecycle()
    val grammar by vm.grammar.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(tab) { if (tab == 1) vm.grammarOpened() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 8.dp)) { Text("← পিছনে") }

            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("লেসন ${vm.lessonId}", style = MaterialTheme.typography.labelMedium)
                Text(lesson?.titleJa.orEmpty(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(lesson?.titleBn.orEmpty(), style = MaterialTheme.typography.titleSmall)
                val summary = lesson?.summaryBn.orEmpty()
                if (summary.isNotEmpty()) Text(summary, style = MaterialTheme.typography.bodyMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                    Button(onClick = vm::addToReview) { Text("রিভিউতে যোগ করুন") }
                    OutlinedButton(onClick = { onQuiz(vm.lessonId) }) { Text("কুইজ দিন") }
                }
                message?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
            }

            TabRow(selectedTabIndex = tab, modifier = Modifier.padding(top = 10.dp)) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("শব্দ (${vocab.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("ব্যাকরণ (${grammar.size})") })
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (tab == 0) {
                    items(vocab, key = { it.id }) { v ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(v.japanese, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                if (v.reading != v.japanese) Text(v.reading, style = MaterialTheme.typography.bodyMedium)
                                Text(v.meaningBn, style = MaterialTheme.typography.bodyLarge)
                                if (v.meaningEn.isNotEmpty()) Text(v.meaningEn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    items(grammar, key = { it.grammar.id }) { g ->
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(g.grammar.pattern, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(g.grammar.explanationBn, style = MaterialTheme.typography.bodyMedium)
                                g.examples.forEach { e ->
                                    HorizontalDivider()
                                    Text(e.japanese, style = MaterialTheme.typography.bodyLarge)
                                    Text(e.reading, style = MaterialTheme.typography.labelMedium)
                                    Text(e.translationBn, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

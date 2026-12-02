package com.nihongo.jlpt.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nihongo.jlpt.data.repo.Grade

@Composable
fun ReviewScreen(onBack: () -> Unit, vm: ReviewViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← পিছনে") }
                if (s.current != null) Text("বাকি: ${s.remaining}", style = MaterialTheme.typography.labelLarge)
            }

            val item = s.current
            when {
                s.loading -> Text("লোড হচ্ছে…")
                item == null -> Column(
                    Modifier.fillMaxWidth().padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(if (s.reviewed > 0) "রিভিউ শেষ! 🎉" else "এখন কোনো কার্ড বাকি নেই", style = MaterialTheme.typography.headlineSmall)
                    if (s.reviewed > 0) Text("আজ ${s.reviewed} টি কার্ড রিভিউ হয়েছে")
                    Button(onClick = onBack) { Text("হোমে ফিরুন") }
                }
                else -> {
                    Card(Modifier.fillMaxWidth().weight(1f)) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(item.vocab.japanese, fontSize = 40.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            if (s.showAnswer) {
                                Text(item.vocab.reading, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
                                Text(item.vocab.meaningBn, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
                                if (item.vocab.meaningEn.isNotEmpty()) Text(item.vocab.meaningEn, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                    if (!s.showAnswer) {
                        Button(onClick = vm::reveal, modifier = Modifier.fillMaxWidth()) { Text("উত্তর দেখুন") }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GradeButton("আবার", Modifier.weight(1f)) { vm.grade(Grade.AGAIN) }
                            GradeButton("কঠিন", Modifier.weight(1f)) { vm.grade(Grade.HARD) }
                            GradeButton("ভালো", Modifier.weight(1f)) { vm.grade(Grade.GOOD) }
                            GradeButton("সহজ", Modifier.weight(1f)) { vm.grade(Grade.EASY) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) { Text(label, maxLines = 1) }
}

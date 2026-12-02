package com.nihongo.jlpt.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val Correct = Color(0xFFC8E6C9)
private val Wrong = Color(0xFFFFCDD2)

@Composable
fun QuizScreen(onBack: () -> Unit, vm: QuizViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text("← পিছনে") }

            when {
                s.loading -> Text("লোড হচ্ছে…")
                s.questions.isEmpty() -> Text("এই লেসনে কুইজের জন্য যথেষ্ট শব্দ নেই।")
                s.finished -> Column(
                    Modifier.fillMaxWidth().padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("${s.percent}%", fontSize = 56.sp, fontWeight = FontWeight.Bold)
                    Text("${s.score} / ${s.questions.size} সঠিক", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (s.percent >= 70) "দারুণ! লেসন সম্পন্ন হিসেবে চিহ্নিত হয়েছে ✓"
                        else "লেসন সম্পন্ন করতে ৭০% দরকার। আবার চেষ্টা করুন।",
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = vm::start) { Text("আবার দিন") }
                    OutlinedButton(onClick = onBack) { Text("লেসনে ফিরুন") }
                }
                else -> {
                    val q = s.questions[s.index]
                    LinearProgressIndicator(
                        progress = { (s.index + 1).toFloat() / s.questions.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("প্রশ্ন ${s.index + 1} / ${s.questions.size}", style = MaterialTheme.typography.labelMedium)
                    Text(q.instruction, style = MaterialTheme.typography.titleSmall)
                    Text(q.prompt, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    if (q.hint.isNotEmpty()) Text(q.hint, style = MaterialTheme.typography.titleMedium)

                    q.options.forEachIndexed { i, text ->
                        val answered = s.selected != null
                        val container = when {
                            !answered -> Color.Transparent
                            i == q.correctIndex -> Correct
                            i == s.selected -> Wrong
                            else -> Color.Transparent
                        }
                        OutlinedButton(
                            onClick = { vm.answer(i) },
                            enabled = !answered || i == q.correctIndex || i == s.selected,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = container,
                                disabledContainerColor = container,
                                contentColor = MaterialTheme.colorScheme.onBackground,
                                disabledContentColor = if (container == Color.Transparent) MaterialTheme.colorScheme.onSurfaceVariant else Color.Black
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(text, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) }
                    }

                    if (s.selected != null) {
                        Button(onClick = vm::next, modifier = Modifier.fillMaxWidth()) {
                            Text(if (s.index + 1 < s.questions.size) "পরের প্রশ্ন" else "ফলাফল দেখুন")
                        }
                    }
                }
            }
        }
    }
}

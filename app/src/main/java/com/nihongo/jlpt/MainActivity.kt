package com.nihongo.jlpt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nihongo.jlpt.ui.nav.AppNav
import com.nihongo.jlpt.ui.theme.NihongoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NihongoTheme { AppNav() }
        }
    }
}

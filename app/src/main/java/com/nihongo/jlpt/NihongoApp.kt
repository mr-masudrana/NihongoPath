package com.nihongo.jlpt

import android.app.Application
import android.util.Log
import com.nihongo.jlpt.data.content.ContentSeeder
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class NihongoApp : Application() {

    @Inject lateinit var seeder: ContentSeeder

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            runCatching { seeder.seedIfNeeded() }
                .onFailure { Log.e("NihongoApp", "Content seeding failed", it) }
        }
    }
}

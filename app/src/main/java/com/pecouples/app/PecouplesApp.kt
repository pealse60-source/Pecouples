package com.pecouples.app

import android.app.Application
import com.pecouples.app.data.local.AppDatabase
import com.pecouples.app.data.settings.SettingsRepository
import com.pecouples.app.widget.WidgetUpdateScheduler

class PecouplesApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        WidgetUpdateScheduler.schedule(this)
    }
}

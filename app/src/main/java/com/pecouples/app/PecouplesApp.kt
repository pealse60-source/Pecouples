package com.pecouples.app

import android.app.Application
import com.pecouples.app.data.local.AppDatabase

class PecouplesApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}

package com.roland.moi

import android.app.Application
import com.roland.moi.backup.BackupWorker
import com.roland.moi.data.Store
import com.roland.moi.notify.Reminders

class MoiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        com.roland.moi.run.RunTracker.restore(this)
        com.roland.moi.ui.Palette.load(this)
        Reminders.createChannel(this)
        Reminders.scheduleAll(this)
        BackupWorker.schedulePeriodic(this)
        com.roland.moi.shield.ShieldGuard.watchPower(this)
        com.roland.moi.shield.ShieldGuard.schedule(this)
    }
}

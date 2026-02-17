package com.ryogaotake.kindlefocusassist

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

object KindleLauncher {
    const val KINDLE_PACKAGE = "com.amazon.kindle"

    fun openKindle(context: Context) {
        val pm: PackageManager = context.packageManager
        val intent = pm.getLaunchIntentForPackage(KINDLE_PACKAGE)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}

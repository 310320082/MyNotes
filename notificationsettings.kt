package com.example.androidnotes

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

class notificationsettings(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager =
        appContext.getSystemService(AlarmManager::class.java)

    fun scheduleReminder(
        noteId: Int,
        title: String,
        text: String,
        time: Long
    ): Boolean
        {val intent = Intent(
            appContext,
            notifications::class.java
        )
            intent.putExtra("noteId", noteId)
            intent.putExtra("title", title)
            intent.putExtra("text", text)
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                noteId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                return false
            }
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                time,
                pendingIntent
            )
            return true


        }
    fun checkingAlarmSettings(): Boolean {
        return Build.VERSION.SDK_INT<Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
    }
    }

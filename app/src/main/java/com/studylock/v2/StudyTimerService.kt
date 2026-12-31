package com.studylock.v2

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class StudyTimerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null
    private val prefs by lazy { getSharedPreferences("studylock", Context.MODE_PRIVATE) }
    companion object {
        const val ACTION_START = "studylock.START"
        const val ACTION_STOP = "studylock.STOP"
        const val EXTRA_MINUTES = "minutes"
        const val CHANNEL = "study_session"
        const val NOTIFICATION_ID = 2026
    }
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "Study session", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when(intent?.action) {
            ACTION_STOP -> finishSession(false)
            ACTION_START -> {
                val minutes = intent.getIntExtra(EXTRA_MINUTES, 60).coerceIn(15,720)
                val startAt = System.currentTimeMillis()
                prefs.edit().putBoolean("active", true)
                    .putLong("start_at", startAt)
                    .putLong("end_at", startAt + minutes*60_000L).apply()
                startForeground(NOTIFICATION_ID, notification("Study session active"))
                job?.cancel()
                job = scope.launch {
                    while(isActive) {
                        val left = prefs.getLong("end_at",0)-System.currentTimeMillis()
                        if(left <= 0) { finishSession(true); break }
                        val mins = (left/60_000).toInt()
                        val secs = ((left/1000)%60).toInt()
                        val nm = getSystemService(NotificationManager::class.java)
                        nm.notify(NOTIFICATION_ID, notification("Remaining: %02d:%02d".format(mins,secs)))
                        delay(1000)
                    }
                }
            }
        }
        return START_STICKY
    }
    private fun notification(text:String): Notification {
        val open = PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this,1,Intent(this,StudyTimerService::class.java).setAction(ACTION_STOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("StudyLock V2").setContentText(text).setOngoing(true)
            .setContentIntent(open).addAction(android.R.drawable.ic_media_pause,"End session",stop).build()
    }
    private fun finishSession(completed:Boolean) {
        val end = prefs.getLong("end_at",System.currentTimeMillis())
        if(completed) {
            val start = prefs.getLong("start_at", end)
            val duration = ((end - start) / 1000L).coerceAtLeast(0L).toInt()
            val today = prefs.getInt("today_seconds",0)
            prefs.edit().putInt("today_seconds",today+duration)
                .putInt("sessions",prefs.getInt("sessions",0)+1).apply()
        }
        prefs.edit().putBoolean("active",false).remove("end_at").remove("start_at").apply()
        job?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    override fun onBind(intent:Intent?):IBinder? = null
    override fun onDestroy() { scope.cancel(); super.onDestroy() }
}

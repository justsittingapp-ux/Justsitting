package com.lawrence.justsitting

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MeditationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val action = intent.action ?: return
        val appContext = context.applicationContext
        val sequenceId = intent.getLongExtra(MeditationManager.EXTRA_BELL_SEQUENCE_ID, 0L)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.Default).launch {
            try {
                withTimeout(5000L) {
                    when (action) {
                        MeditationManager.ACTION_WARMUP_END -> {
                            MeditationManager.handleWarmupEnd(appContext)
                        }
                        MeditationManager.ACTION_INTERVAL_BELL -> {
                            MeditationManager.handleIntervalBell(appContext)
                        }
                        MeditationManager.ACTION_SESSION_END -> {
                            MeditationManager.handleSessionEnd(appContext)
                        }
                        MeditationManager.ACTION_FINAL_BELL_2,
                        MeditationManager.ACTION_FINAL_BELL_3 -> {
                            MeditationManager.handleFinalBellStep(appContext, sequenceId)
                        }
                        MeditationManager.ACTION_RESTORE_VOLUME -> {
                            MeditationManager.handleRestoreVolume(appContext, sequenceId)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }
}

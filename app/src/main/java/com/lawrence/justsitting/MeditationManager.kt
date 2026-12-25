package com.lawrence.justsitting

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.PowerManager
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

object MeditationManager {
    const val PREFS_NAME = "meditation_prefs"

    private val audioMutex = Mutex()
    @Volatile
    private var activeAudioJob: Job? = null
    private val activeMediaPlayers = java.util.Collections.synchronizedList(mutableListOf<MediaPlayer>())
    @Volatile
    private var activeWakeLock: PowerManager.WakeLock? = null
    @Volatile
    private var originalSystemAlarmVolume: Int? = null

    const val ACTION_WARMUP_END = "com.lawrence.justsitting.ACTION_WARMUP_END"
    const val ACTION_INTERVAL_BELL = "com.lawrence.justsitting.ACTION_INTERVAL_BELL"
    const val ACTION_SESSION_END = "com.lawrence.justsitting.ACTION_SESSION_END"
    const val ACTION_FINAL_BELL_2 = "com.lawrence.justsitting.ACTION_FINAL_BELL_2"
    const val ACTION_FINAL_BELL_3 = "com.lawrence.justsitting.ACTION_FINAL_BELL_3"
    const val ACTION_RESTORE_VOLUME = "com.lawrence.justsitting.ACTION_RESTORE_VOLUME"

    const val EXTRA_BELL_SEQUENCE_ID = "bell_sequence_id"

    private const val REQUEST_CODE_WARMUP_END = 1
    private const val REQUEST_CODE_INTERVAL_BELL = 2
    private const val REQUEST_CODE_SESSION_END = 3
    private const val REQUEST_CODE_FINAL_BELL_2 = 4
    private const val REQUEST_CODE_FINAL_BELL_3 = 5
    private const val REQUEST_CODE_RESTORE_VOLUME = 6

    // Android AlarmManagerService impune MIN_FUTURITY = 5000 ms (orice alarmă < 5s este mutată la +5s).
    // Folosim 5200 ms (> 5s cu marjă de siguranță) ca pauzele Gong 1→2 și Gong 2→3 să fie perfect egale.
    private const val FINAL_BELL_GAP_MS = 5200L
    private const val DEFAULT_BELL_DURATION_MS = 8000L
    private const val VOLUME_RESTORE_BUFFER_MS = 1500L

    const val KEY_SESSION_STATE = "session_state" // "IDLE", "WARMUP", "MEDITATING", "PAUSED", "FINISHED"
    const val KEY_WARMUP_END_TIME = "warmup_end_time"
    const val KEY_SESSION_START_TIME = "session_start_time"
    const val KEY_SESSION_END_TIME = "session_end_time"
    const val KEY_TOTAL_SECONDS_SET = "total_seconds_set"
    const val KEY_WARMUP_SECONDS_SET = "warmup_seconds_set"
    const val KEY_PAUSED_SECONDS_LEFT = "paused_seconds_left"
    const val KEY_PAUSED_MILLIS_LEFT = "paused_millis_left"
    const val KEY_WAS_IN_WARMUP = "was_in_warmup"
    const val KEY_WARMUP_BELL_PLAYED = "warmup_bell_played"
    const val KEY_LAST_INTERVAL_INDEX = "last_interval_index"
    const val KEY_SAVED_DND_FILTER = "saved_dnd_filter"
    const val KEY_SESSION_RECORDED = "session_recorded"
    const val KEY_BELL_VOLUME = "bell_volume"
    const val KEY_SAVED_ALARM_VOLUME = "saved_system_alarm_volume"
    const val KEY_BELL_SEQUENCE_ID = "bell_sequence_id"
    const val KEY_BELL_SEQUENCE_END_TIME = "bell_sequence_end_time"

    fun startSession(context: Context, state: MeditationState? = null) {
        // Oprim orice sunet activ și garantăm restaurarea volumului
        stopAudio(context)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val totalTime = prefs.getInt("total_time", 600).let { if (it <= 0) 600 else it }
        val warmupTime = prefs.getInt("warmup_time", 10).let { if (it < 0) 0 else it }
        val now = System.currentTimeMillis()

        // 1. Activăm Do Not Disturb dacă este configurat
        activateDnd(context, prefs)

        // 2. Curățăm orice alarmă rămasă dinainte
        cancelAllAlarms(context)

        // 3. Configurăm starea sesiunii
        if (warmupTime > 0) {
            val warmupEnd = now + (warmupTime * 1000L)
            val sessionEnd = warmupEnd + (totalTime * 1000L)

            prefs.edit()
                .putString(KEY_SESSION_STATE, "WARMUP")
                .putLong(KEY_WARMUP_END_TIME, warmupEnd)
                .putLong(KEY_SESSION_START_TIME, warmupEnd)
                .putLong(KEY_SESSION_END_TIME, sessionEnd)
                .putInt(KEY_TOTAL_SECONDS_SET, totalTime)
                .putInt(KEY_WARMUP_SECONDS_SET, warmupTime)
                .putBoolean(KEY_SESSION_RECORDED, false)
                .putBoolean("history_recorded_for_session", false)
                .putBoolean(KEY_WAS_IN_WARMUP, true)
                .putBoolean(KEY_WARMUP_BELL_PLAYED, false)
                .putInt(KEY_LAST_INTERVAL_INDEX, 0)
                .apply()

            state?.let {
                it.totalSecondsSet = totalTime
                it.secondsLeft = totalTime
                it.warmupSecondsSet = warmupTime
                it.currentWarmupSeconds = warmupTime
                it.isWarmupActive = true
                it.setRunningInternal(true)
                it.setPausedInternal(false)
                it.setFinishedInternal(false)
            }

            // Programăm alarma pentru sfârșitul perioadei de warmup
            scheduleAlarm(context, ACTION_WARMUP_END, 1, warmupEnd)
            // Pre-programăm alarma finală ca plasă de siguranță
            scheduleAlarm(context, ACTION_SESSION_END, 3, sessionEnd)
        } else {
            val sessionEnd = now + (totalTime * 1000L)

            prefs.edit()
                .putString(KEY_SESSION_STATE, "MEDITATING")
                .putLong(KEY_SESSION_START_TIME, now)
                .putLong(KEY_SESSION_END_TIME, sessionEnd)
                .putInt(KEY_TOTAL_SECONDS_SET, totalTime)
                .putInt(KEY_WARMUP_SECONDS_SET, 0)
                .putBoolean(KEY_SESSION_RECORDED, false)
                .putBoolean("history_recorded_for_session", false)
                .putBoolean(KEY_WAS_IN_WARMUP, false)
                .putBoolean(KEY_WARMUP_BELL_PLAYED, true)
                .putInt(KEY_LAST_INTERVAL_INDEX, 0)
                .apply()

            state?.let {
                it.totalSecondsSet = totalTime
                it.secondsLeft = totalTime
                it.warmupSecondsSet = 0
                it.currentWarmupSeconds = 0
                it.isWarmupActive = false
                it.setRunningInternal(true)
                it.setPausedInternal(false)
                it.setFinishedInternal(false)
            }

            // Fără warmup: sună gongul de start imediat
            playBellAudio(context, 1)

            // Programăm alarma de final de sesiune
            scheduleAlarm(context, ACTION_SESSION_END, 3, sessionEnd)

            // Programăm primul gong intermediar dacă este activat
            scheduleNextIntervalBell(context, prefs, now, sessionEnd)
        }
    }

    fun pauseSession(context: Context, state: MeditationState? = null) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sessionState = prefs.getString(KEY_SESSION_STATE, "IDLE") ?: "IDLE"
        if (sessionState != "WARMUP" && sessionState != "MEDITATING") return

        val now = System.currentTimeMillis()
        val wasInWarmup = (sessionState == "WARMUP")

        val remainingMs = if (wasInWarmup) {
            val warmupEnd = prefs.getLong(KEY_WARMUP_END_TIME, now)
            maxOf(0L, warmupEnd - now)
        } else {
            val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, now)
            maxOf(0L, sessionEnd - now)
        }
        val remainingSec = maxOf(0, ((remainingMs + 999) / 1000).toInt())

        prefs.edit()
            .putString(KEY_SESSION_STATE, "PAUSED")
            .putInt(KEY_PAUSED_SECONDS_LEFT, remainingSec)
            .putLong(KEY_PAUSED_MILLIS_LEFT, remainingMs)
            .putBoolean(KEY_WAS_IN_WARMUP, wasInWarmup)
            .apply()

        cancelSessionAlarms(context)

        state?.let {
            it.setPausedInternal(true)
            if (wasInWarmup) {
                it.currentWarmupSeconds = remainingSec
            } else {
                it.secondsLeft = remainingSec
            }
        }
    }

    fun resumeSession(context: Context, state: MeditationState? = null) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(KEY_SESSION_STATE, "IDLE") != "PAUSED") return

        val wasInWarmup = prefs.getBoolean(KEY_WAS_IN_WARMUP, false)
        val pausedSec = prefs.getInt(KEY_PAUSED_SECONDS_LEFT, 0)
        val pausedMs = prefs.getLong(KEY_PAUSED_MILLIS_LEFT, pausedSec * 1000L)
        val totalSeconds = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)
        val now = System.currentTimeMillis()

        if (wasInWarmup) {
            val warmupEnd = now + pausedMs
            val sessionEnd = warmupEnd + (totalSeconds * 1000L)

            prefs.edit()
                .putString(KEY_SESSION_STATE, "WARMUP")
                .putLong(KEY_WARMUP_END_TIME, warmupEnd)
                .putLong(KEY_SESSION_START_TIME, warmupEnd)
                .putLong(KEY_SESSION_END_TIME, sessionEnd)
                .putBoolean(KEY_WAS_IN_WARMUP, true)
                .putBoolean(KEY_WARMUP_BELL_PLAYED, false)
                .putInt(KEY_LAST_INTERVAL_INDEX, 0)
                .apply()

            state?.let {
                it.setPausedInternal(false)
                it.isWarmupActive = true
                it.currentWarmupSeconds = pausedSec
            }

            scheduleAlarm(context, ACTION_WARMUP_END, 1, warmupEnd)
            scheduleAlarm(context, ACTION_SESSION_END, 3, sessionEnd)
        } else {
            val sessionEnd = now + pausedMs
            val elapsedMs = maxOf(0L, (totalSeconds * 1000L) - pausedMs)
            val virtualStartTime = now - elapsedMs
            val intervalMinutes = prefs.getInt("interval_minutes", 15)
            val elapsedSec = (elapsedMs / 1000L).toInt()
            val currentIntervalIndex = if (intervalMinutes > 0) elapsedSec / (intervalMinutes * 60) else 0

            prefs.edit()
                .putString(KEY_SESSION_STATE, "MEDITATING")
                .putLong(KEY_SESSION_START_TIME, virtualStartTime)
                .putLong(KEY_SESSION_END_TIME, sessionEnd)
                .putBoolean(KEY_WAS_IN_WARMUP, false)
                .putBoolean(KEY_WARMUP_BELL_PLAYED, true)
                .putInt(KEY_LAST_INTERVAL_INDEX, currentIntervalIndex)
                .apply()

            state?.let {
                it.setPausedInternal(false)
                it.isWarmupActive = false
                it.secondsLeft = pausedSec
            }

            scheduleAlarm(context, ACTION_SESSION_END, 3, sessionEnd)
            scheduleNextIntervalBell(context, prefs, virtualStartTime, sessionEnd)
        }
    }

    fun stopSession(context: Context, state: MeditationState? = null) {
        stopAudio(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        cancelAllAlarms(context)
        restoreDnd(context, prefs)

        prefs.edit()
            .putString(KEY_SESSION_STATE, "IDLE")
            .putBoolean(KEY_SESSION_RECORDED, false)
            .putBoolean("history_recorded_for_session", false)
            .putBoolean(KEY_WARMUP_BELL_PLAYED, false)
            .putInt(KEY_LAST_INTERVAL_INDEX, 0)
            .apply()

        state?.let {
            it.setRunningInternal(false)
            it.setPausedInternal(false)
            it.isWarmupActive = false
            it.setFinishedInternal(false)
            it.syncFromPrefs(context)
        }
    }

    fun resetSession(context: Context, state: MeditationState? = null) {
        stopAudio(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SESSION_STATE, "IDLE")
            .putBoolean(KEY_SESSION_RECORDED, false)
            .putBoolean("history_recorded_for_session", false)
            .putBoolean(KEY_WARMUP_BELL_PLAYED, false)
            .putInt(KEY_LAST_INTERVAL_INDEX, 0)
            .apply()

        state?.let {
            it.setRunningInternal(false)
            it.setPausedInternal(false)
            it.isWarmupActive = false
            it.setFinishedInternal(false)
            it.syncFromPrefs(context)
        }
    }

    fun reconcile(context: Context, state: MeditationState) {
        restoreSavedSystemAlarmVolume(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sessionState = prefs.getString(KEY_SESSION_STATE, "IDLE") ?: "IDLE"
        val now = System.currentTimeMillis()

        when (sessionState) {
            "IDLE" -> {
                state.setRunningInternal(false)
                state.setPausedInternal(false)
                state.isWarmupActive = false
                state.setFinishedInternal(false)
                state.syncFromPrefs(context)
            }
            "PAUSED" -> {
                val wasInWarmup = prefs.getBoolean(KEY_WAS_IN_WARMUP, false)
                val pausedSec = prefs.getInt(KEY_PAUSED_SECONDS_LEFT, 0)
                state.setRunningInternal(true)
                state.setPausedInternal(true)
                state.setFinishedInternal(false)
                state.totalSecondsSet = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)
                if (wasInWarmup) {
                    state.isWarmupActive = true
                    state.warmupSecondsSet = prefs.getInt(KEY_WARMUP_SECONDS_SET, 10)
                    state.currentWarmupSeconds = pausedSec
                    state.secondsLeft = state.totalSecondsSet
                } else {
                    state.isWarmupActive = false
                    state.secondsLeft = pausedSec
                }
            }
            "FINISHED" -> {
                state.setRunningInternal(false)
                state.setPausedInternal(false)
                state.isWarmupActive = false
                state.setFinishedInternal(true)
                state.secondsLeft = 0
                state.totalSecondsSet = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)
            }
            "WARMUP" -> {
                val warmupEnd = prefs.getLong(KEY_WARMUP_END_TIME, 0L)
                val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, 0L)
                state.totalSecondsSet = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)
                state.warmupSecondsSet = prefs.getInt(KEY_WARMUP_SECONDS_SET, 10)

                if (now < warmupEnd) {
                    state.setRunningInternal(true)
                    state.setPausedInternal(false)
                    state.isWarmupActive = true
                    state.setFinishedInternal(false)
                    state.currentWarmupSeconds = maxOf(0, ((warmupEnd - now + 999) / 1000).toInt())
                    state.secondsLeft = state.totalSecondsSet
                } else if (now < sessionEnd) {
                    state.setRunningInternal(true)
                    state.setPausedInternal(false)
                    state.isWarmupActive = false
                    state.setFinishedInternal(false)
                    state.currentWarmupSeconds = 0
                    state.secondsLeft = maxOf(0, ((sessionEnd - now + 999) / 1000).toInt())
                    if (!prefs.getBoolean(KEY_WARMUP_BELL_PLAYED, false)) {
                        val appContext = context.applicationContext
                        CoroutineScope(Dispatchers.Default).launch {
                            handleWarmupEnd(appContext)
                        }
                    } else {
                        prefs.edit().putString(KEY_SESSION_STATE, "MEDITATING").apply()
                    }
                } else {
                    finalizeFinishedSession(context, prefs)
                    state.setRunningInternal(false)
                    state.setPausedInternal(false)
                    state.isWarmupActive = false
                    state.setFinishedInternal(true)
                    state.secondsLeft = 0
                }
            }
            "MEDITATING" -> {
                val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, 0L)
                state.totalSecondsSet = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)

                if (now < sessionEnd) {
                    state.setRunningInternal(true)
                    state.setPausedInternal(false)
                    state.isWarmupActive = false
                    state.setFinishedInternal(false)
                    state.secondsLeft = maxOf(0, ((sessionEnd - now + 999) / 1000).toInt())
                } else {
                    finalizeFinishedSession(context, prefs)
                    state.setRunningInternal(false)
                    state.setPausedInternal(false)
                    state.isWarmupActive = false
                    state.setFinishedInternal(true)
                    state.secondsLeft = 0
                }
            }
        }
    }

    fun updateStateFromClock(context: Context, state: MeditationState): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sessionState = prefs.getString(KEY_SESSION_STATE, "IDLE") ?: "IDLE"
        val now = System.currentTimeMillis()

        if (sessionState == "WARMUP") {
            val warmupEnd = prefs.getLong(KEY_WARMUP_END_TIME, 0L)
            val remainingWarmupMs = warmupEnd - now
            val remainingWarmup = ((remainingWarmupMs + 999) / 1000).toInt()
            if (remainingWarmup > 0) {
                state.currentWarmupSeconds = remainingWarmup
                state.isWarmupActive = true
                val millisUntilNext = ((remainingWarmupMs - 1) % 1000L) + 1L
                return (millisUntilNext + 20L).coerceIn(50L, 1050L)
            } else {
                state.currentWarmupSeconds = 0
                state.isWarmupActive = false

                if (!prefs.getBoolean(KEY_WARMUP_BELL_PLAYED, false)) {
                    val appContext = context.applicationContext
                    CoroutineScope(Dispatchers.Default).launch {
                        handleWarmupEnd(appContext)
                    }
                } else {
                    prefs.edit().putString(KEY_SESSION_STATE, "MEDITATING").apply()
                }

                val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, 0L)
                val remainingSessionMs = sessionEnd - now
                val remainingSec = maxOf(0, ((remainingSessionMs + 999) / 1000).toInt())
                state.secondsLeft = remainingSec
                val millisUntilNext = if (remainingSessionMs > 0) {
                    ((remainingSessionMs - 1) % 1000L) + 1L
                } else {
                    1000L
                }
                return (millisUntilNext + 20L).coerceIn(50L, 1050L)
            }
        } else if (sessionState == "MEDITATING") {
            val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, 0L)
            val totalSeconds = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)
            val remainingSessionMs = sessionEnd - now
            val remainingSec = ((remainingSessionMs + 999) / 1000).toInt()
            if (remainingSec > 0) {
                state.secondsLeft = remainingSec
                state.isWarmupActive = false

                // Verificăm dacă a sosit momentul pentru un gong intermediar pe ecran
                val useIntervalBell = prefs.getBoolean("interval_bell", false)
                val intervalMinutes = prefs.getInt("interval_minutes", 15)
                if (useIntervalBell && intervalMinutes > 0 && remainingSec > 5) {
                    val intervalSec = intervalMinutes * 60
                    val elapsedSec = totalSeconds - remainingSec
                    if (elapsedSec > 0) {
                        val intervalIndex = elapsedSec / intervalSec
                        val lastIndex = prefs.getInt(KEY_LAST_INTERVAL_INDEX, 0)
                        if (intervalIndex > lastIndex) {
                            prefs.edit().putInt(KEY_LAST_INTERVAL_INDEX, intervalIndex).apply()
                            playBellAudio(context, 1)
                        }
                    }
                }

                val millisUntilNext = ((remainingSessionMs - 1) % 1000L) + 1L
                return (millisUntilNext + 20L).coerceIn(50L, 1050L)
            } else {
                state.secondsLeft = 0
                state.setRunningInternal(false)
                state.setFinishedInternal(true)
                if (!prefs.getBoolean(KEY_SESSION_RECORDED, false)) {
                    val appContext = context.applicationContext
                    CoroutineScope(Dispatchers.Default).launch {
                        handleSessionEnd(appContext)
                    }
                }
                return 1000L
            }
        }
        return 500L
    }

    suspend fun handleWarmupEnd(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        synchronized(this) {
            val sessionState = prefs.getString(KEY_SESSION_STATE, "IDLE") ?: "IDLE"
            val wasInWarmup = prefs.getBoolean(KEY_WAS_IN_WARMUP, false)
            val warmupBellPlayed = prefs.getBoolean(KEY_WARMUP_BELL_PLAYED, false)
            if (warmupBellPlayed) return
            if (sessionState != "WARMUP" && !wasInWarmup && sessionState != "MEDITATING") return

            // 1. Trecem sesiunea în starea MEDITATING și marcăm că s-a terminat warmup
            prefs.edit()
                .putString(KEY_SESSION_STATE, "MEDITATING")
                .putBoolean(KEY_WAS_IN_WARMUP, false)
                .putBoolean(KEY_WARMUP_BELL_PLAYED, true)
                .commit()
        }

        // 2. Timpul de final (KEY_SESSION_END_TIME) este DEJA calculat corect din startSession (warmupEnd + totalSeconds).
        // Nu recalculăm sessionEnd = now + totalSeconds pentru a nu da timpul peste cap!
        val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, 0L)
        val sessionStart = prefs.getLong(KEY_SESSION_START_TIME, prefs.getLong(KEY_WARMUP_END_TIME, System.currentTimeMillis()))

        // 3. Programăm primul gong intermediar dacă este activat
        scheduleNextIntervalBell(appContext, prefs, sessionStart, sessionEnd)

        // 4. Pornim imediat gongul (mp.start() înainte de pendingResult.finish())
        // și programăm restaurarea volumului prin AlarmManager dacă a fost ridicat temporar.
        triggerSingleBell(appContext)
    }

    suspend fun handleIntervalBell(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(KEY_SESSION_STATE, "IDLE") != "MEDITATING") return

        val now = System.currentTimeMillis()
        val sessionStart = prefs.getLong(KEY_SESSION_START_TIME, now)
        val sessionEnd = prefs.getLong(KEY_SESSION_END_TIME, 0L)
        val intervalMinutes = prefs.getInt("interval_minutes", 15)
        if (intervalMinutes <= 0 || sessionEnd <= now) return

        val intervalMs = intervalMinutes * 60 * 1000L
        val elapsedMs = maxOf(0L, now - sessionStart)
        val currentIndex = ((elapsedMs + (intervalMs / 2)) / intervalMs).toInt()
        val lastIndex = prefs.getInt(KEY_LAST_INTERVAL_INDEX, 0)

        // Sunăm gongul intermediar dacă nu a fost deja sunat de UI pe ecran
        if (currentIndex > lastIndex && now < sessionEnd - 5000L) {
            prefs.edit().putInt(KEY_LAST_INTERVAL_INDEX, currentIndex).apply()
            triggerSingleBell(appContext)
        }

        // Programăm următorul interval ancorat întotdeauna de sessionStart (fără drift cumulativ!)
        val nextIndex = maxOf(currentIndex + 1, lastIndex + 1)
        val nextTrigger = sessionStart + (nextIndex * intervalMs)
        if (nextTrigger < sessionEnd - 5000L) {
            scheduleAlarm(appContext, ACTION_INTERVAL_BELL, REQUEST_CODE_INTERVAL_BELL, nextTrigger)
        }
    }

    suspend fun handleSessionEnd(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        synchronized(this) {
            val sessionState = prefs.getString(KEY_SESSION_STATE, "IDLE") ?: "IDLE"
            if (sessionState != "MEDITATING" && sessionState != "WARMUP" && sessionState != "FINISHED") return
            if (prefs.getBoolean(KEY_SESSION_RECORDED, false)) return
            // Marcăm imediat sesiunea ca înregistrată pentru a evita apeluri multiple
            prefs.edit().putBoolean(KEY_SESSION_RECORDED, true).commit()
        }

        // 1. Înregistrăm sesiunea în istoric și salvăm restul stării (stare FINISHED, alarme anulate, DND restaurat)
        finalizeFinishedSession(appContext, prefs)

        // 2. Pornim gongul 1 imediat și programăm gongurile 2, 3 (și restaurarea volumului dacă e necesară)
        // prin AlarmManager, ca să nu fie înghețate de Android App Freezer / Samsung Freecess după pendingResult.finish().
        startFinalBellSequence(appContext)
    }

    fun handleFinalBellStep(context: Context, sequenceId: Long) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        synchronized(this) {
            val activeSequenceId = prefs.getLong(KEY_BELL_SEQUENCE_ID, 0L)
            if (sequenceId == 0L || activeSequenceId != sequenceId) {
                return
            }
            val (_, fineVolume) = prepareVolumeAndGetFineVolume(appContext, prefs)
            val trackDurationMs = startSingleBellPlayer(appContext, fineVolume, releaseWakeLockOnComplete = false)
            acquireOrRefreshWakeLock(appContext, trackDurationMs + 2000L)
        }
    }

    fun handleRestoreVolume(context: Context, sequenceId: Long) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        synchronized(this) {
            val activeSequenceId = prefs.getLong(KEY_BELL_SEQUENCE_ID, 0L)
            if (activeSequenceId != 0L && sequenceId != 0L && activeSequenceId != sequenceId) {
                return
            }
            prefs.edit()
                .remove(KEY_BELL_SEQUENCE_END_TIME)
                .remove(KEY_BELL_SEQUENCE_ID)
                .commit()
            releaseAllPlayers()
            releaseWakeLock()
            restoreSavedSystemAlarmVolume(appContext, force = true)
        }
    }

    fun scheduleNextIntervalBell(context: Context, prefs: SharedPreferences, sessionStartTime: Long, sessionEndTime: Long) {
        val useIntervalBell = prefs.getBoolean("interval_bell", false)
        val intervalMinutes = prefs.getInt("interval_minutes", 15)
        if (!useIntervalBell || intervalMinutes <= 0) return

        val intervalMs = intervalMinutes * 60 * 1000L
        val now = System.currentTimeMillis()
        val elapsedMs = maxOf(0L, now - sessionStartTime)
        val nextIndex = (elapsedMs / intervalMs).toInt() + 1
        val nextTrigger = sessionStartTime + (nextIndex * intervalMs)

        if (nextTrigger < sessionEndTime - 5000L) {
            scheduleAlarm(context, ACTION_INTERVAL_BELL, 2, nextTrigger)
        }
    }

    fun scheduleAlarm(
        context: Context,
        action: String,
        requestCode: Int,
        triggerAtMillis: Long,
        sequenceId: Long = 0L
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, MeditationAlarmReceiver::class.java).apply {
            this.action = action
            if (sequenceId != 0L) {
                putExtra(EXTRA_BELL_SEQUENCE_ID, sequenceId)
            }
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val showPendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent)
                    alarmManager.setAlarmClock(info, pendingIntent)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else {
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent)
                alarmManager.setAlarmClock(info, pendingIntent)
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (e2: Exception) {
                e2.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun canUseExactAlarmClock(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }

    private fun cancelAlarmList(context: Context, actions: List<Pair<String, Int>>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for ((action, code) in actions) {
            try {
                val intent = Intent(context, MeditationAlarmReceiver::class.java).apply {
                    this.action = action
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    code,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pendingIntent != null) {
                    alarmManager.cancel(pendingIntent)
                    pendingIntent.cancel()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun cancelSessionAlarms(context: Context) {
        cancelAlarmList(
            context,
            listOf(
                ACTION_WARMUP_END to REQUEST_CODE_WARMUP_END,
                ACTION_INTERVAL_BELL to REQUEST_CODE_INTERVAL_BELL,
                ACTION_SESSION_END to REQUEST_CODE_SESSION_END
            )
        )
    }

    fun cancelBellSequenceAlarms(context: Context) {
        cancelAlarmList(
            context,
            listOf(
                ACTION_FINAL_BELL_2 to REQUEST_CODE_FINAL_BELL_2,
                ACTION_FINAL_BELL_3 to REQUEST_CODE_FINAL_BELL_3,
                ACTION_RESTORE_VOLUME to REQUEST_CODE_RESTORE_VOLUME
            )
        )
    }

    fun cancelAllAlarms(context: Context) {
        cancelSessionAlarms(context)
        cancelBellSequenceAlarms(context)
    }

    fun finalizeFinishedSession(context: Context, prefs: SharedPreferences) {
        if (!prefs.getBoolean("history_recorded_for_session", false)) {
            recordSessionHistory(prefs)
            prefs.edit().putBoolean("history_recorded_for_session", true).apply()
        }
        restoreDnd(context, prefs)
        cancelAllAlarms(context)
        prefs.edit()
            .putString(KEY_SESSION_STATE, "FINISHED")
            .putBoolean(KEY_SESSION_RECORDED, true)
            .apply()
    }

    fun recordSessionHistory(prefs: SharedPreferences) {
        val totalSeconds = prefs.getInt(KEY_TOTAL_SECONDS_SET, 600)
        val history = prefs.getString("all_sessions_list", "") ?: ""
        val entry = "${System.currentTimeMillis()},$totalSeconds"
        val newHistory = if (history.isEmpty()) entry else "$history|$entry"
        val minutesToAdd = totalSeconds / 60
        val currentMinutes = prefs.getInt("total_minutes", 0)
        val currentCount = prefs.getInt("sessions_count", 0)

        prefs.edit()
            .putInt("total_minutes", currentMinutes + minutesToAdd)
            .putInt("sessions_count", currentCount + 1)
            .putString("all_sessions_list", newHistory)
            .putBoolean(KEY_SESSION_RECORDED, true)
            .apply()
    }

    fun activateDnd(context: Context, prefs: SharedPreferences) {
        val useDND = prefs.getBoolean("use_dnd", false)
        if (!useDND) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            try {
                if (nm.isNotificationPolicyAccessGranted) {
                    val currentFilter = nm.currentInterruptionFilter
                    prefs.edit().putInt(KEY_SAVED_DND_FILTER, currentFilter).apply()
                    nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun restoreDnd(context: Context, prefs: SharedPreferences) {
        val useDND = prefs.getBoolean("use_dnd", false)
        if (!useDND) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            try {
                if (nm.isNotificationPolicyAccessGranted) {
                    val savedFilter = prefs.getInt(KEY_SAVED_DND_FILTER, NotificationManager.INTERRUPTION_FILTER_ALL)
                    nm.setInterruptionFilter(savedFilter)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun isAudioActive(context: Context? = null): Boolean {
        if (activeAudioJob?.isActive == true) return true
        if (synchronized(activeMediaPlayers) { activeMediaPlayers.isNotEmpty() }) return true
        if (context != null) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (System.currentTimeMillis() < prefs.getLong(KEY_BELL_SEQUENCE_END_TIME, 0L)) {
                return true
            }
        }
        return false
    }

    private fun acquireOrRefreshWakeLock(context: Context, timeoutMs: Long) {
        try {
            val wl = activeWakeLock ?: run {
                val powerManager = context.applicationContext.getSystemService(Context.POWER_SERVICE) as PowerManager
                powerManager.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "JustSitting::BellSuspendingWakeLock"
                ).apply {
                    setReferenceCounted(false)
                }.also {
                    activeWakeLock = it
                }
            }
            wl.acquire(timeoutMs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun releaseWakeLock() {
        try {
            activeWakeLock?.let {
                if (it.isHeld) {
                    it.release()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun releasePlayer(mp: MediaPlayer) {
        val removed = synchronized(activeMediaPlayers) {
            activeMediaPlayers.remove(mp)
        }
        if (removed) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun releaseAllPlayers() {
        val playersToRelease = synchronized(activeMediaPlayers) {
            val copy = activeMediaPlayers.toList()
            activeMediaPlayers.clear()
            copy
        }
        for (mp in playersToRelease) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun hasSavedSystemAlarmVolume(prefs: SharedPreferences): Boolean {
        return originalSystemAlarmVolume != null || prefs.contains(KEY_SAVED_ALARM_VOLUME)
    }

    private fun prepareVolumeAndGetFineVolume(
        context: Context,
        prefs: SharedPreferences,
        volumePercentOverride: Int? = null
    ): Pair<Boolean, Float> {
        val bellVolumePercent = (volumePercentOverride ?: prefs.getInt(KEY_BELL_VOLUME, 80)).coerceIn(1, 100)
        val desiredFraction = bellVolumePercent / 100f

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxAlarmVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        val currentAlarmVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        val currentFraction = currentAlarmVolume.toFloat() / maxAlarmVolume.coerceAtLeast(1)

        if (currentFraction >= desiredFraction && currentAlarmVolume > 0) {
            // Volumul alarmei telefonului este deja suficient (ex: 100%, iar gongul e setat la 50%).
            // NU atingem volumul de sistem al telefonului! Calibrăm doar volumul intern MediaPlayer.
            val fineVolume = (desiredFraction / currentFraction).coerceIn(0.01f, 1.0f)
            return Pair(false, fineVolume)
        }

        // Volumul alarmei telefonului este mai mic decât volumul dorit pentru gong (sau este pe 0/mute).
        // Doar în acest caz ridicăm temporar stream-ul de alarmă pentru a garanta audibilitatea gongului.
        val targetAlarmVolume = (maxAlarmVolume * desiredFraction).roundToInt().coerceIn(1, maxAlarmVolume)

        // Salvăm volumul original DOAR dacă nu a fost deja salvat anterior
        if (originalSystemAlarmVolume == null) {
            val savedFromPrefs = if (prefs.contains(KEY_SAVED_ALARM_VOLUME)) {
                prefs.getInt(KEY_SAVED_ALARM_VOLUME, currentAlarmVolume)
            } else null
            val originalToSave = savedFromPrefs ?: currentAlarmVolume
            originalSystemAlarmVolume = originalToSave
            prefs.edit().putInt(KEY_SAVED_ALARM_VOLUME, originalToSave).commit()
        }

        var changedSystemVolume = false
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, targetAlarmVolume, 0)
            changedSystemVolume = true
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val activeStream = audioManager.getStreamVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
        val activeFraction = activeStream.toFloat() / maxAlarmVolume.coerceAtLeast(1)
        val fineVolume = (desiredFraction / activeFraction).coerceIn(0.01f, 1.0f)
        return Pair(changedSystemVolume, fineVolume)
    }

    private fun startSingleBellPlayer(
        context: Context,
        fineVolume: Float,
        releaseWakeLockOnComplete: Boolean,
        completionSignal: CompletableDeferred<Unit>? = null
    ): Long {
        var trackDurationMs = DEFAULT_BELL_DURATION_MS
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val mp = MediaPlayer.create(context.applicationContext, R.raw.bell, audioAttributes, 0)
            if (mp != null) {
                synchronized(activeMediaPlayers) {
                    activeMediaPlayers.add(mp)
                }
                val dur = mp.duration
                if (dur > 0) {
                    trackDurationMs = dur.toLong()
                }
                mp.setVolume(fineVolume, fineVolume)
                mp.setOnCompletionListener { player ->
                    releasePlayer(player)
                    if (releaseWakeLockOnComplete && !isAudioActive(context)) {
                        releaseWakeLock()
                    }
                    completionSignal?.complete(Unit)
                }
                mp.setOnErrorListener { player, _, _ ->
                    releasePlayer(player)
                    if (releaseWakeLockOnComplete && !isAudioActive(context)) {
                        releaseWakeLock()
                    }
                    completionSignal?.complete(Unit)
                    true
                }
                mp.start()
            } else {
                completionSignal?.complete(Unit)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            completionSignal?.complete(Unit)
        }
        return trackDurationMs
    }

    fun triggerSingleBell(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        synchronized(this) {
            val now = System.currentTimeMillis()
            val sequenceId = if (now == 0L) 1L else now
            cancelBellSequenceAlarms(appContext)
            acquireOrRefreshWakeLock(appContext, 15_000L)

            val (_, fineVolume) = prepareVolumeAndGetFineVolume(appContext, prefs)
            val trackDurationMs = startSingleBellPlayer(appContext, fineVolume, releaseWakeLockOnComplete = true)
            val endTime = now + trackDurationMs + VOLUME_RESTORE_BUFFER_MS

            prefs.edit()
                .putLong(KEY_BELL_SEQUENCE_ID, sequenceId)
                .putLong(KEY_BELL_SEQUENCE_END_TIME, endTime)
                .commit()

            if (hasSavedSystemAlarmVolume(prefs)) {
                scheduleAlarm(appContext, ACTION_RESTORE_VOLUME, REQUEST_CODE_RESTORE_VOLUME, endTime, sequenceId)
            }
        }
    }

    fun startFinalBellSequence(context: Context) {
        val appContext = context.applicationContext
        if (!canUseExactAlarmClock(appContext)) {
            // Fallback rar (API 31-32 fără permisiune de alarme exacte)
            playBellAudio(appContext, 3)
            return
        }

        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        synchronized(this) {
            val now = System.currentTimeMillis()
            val sequenceId = if (now == 0L) 1L else now
            cancelBellSequenceAlarms(appContext)

            val estimatedEndTime = now + (2 * FINAL_BELL_GAP_MS) + DEFAULT_BELL_DURATION_MS + VOLUME_RESTORE_BUFFER_MS
            prefs.edit()
                .putLong(KEY_BELL_SEQUENCE_ID, sequenceId)
                .putLong(KEY_BELL_SEQUENCE_END_TIME, estimatedEndTime)
                .commit()

            acquireOrRefreshWakeLock(appContext, 20_000L)
            val (_, fineVolume) = prepareVolumeAndGetFineVolume(appContext, prefs)
            val trackDurationMs = startSingleBellPlayer(appContext, fineVolume, releaseWakeLockOnComplete = false)
            val bellStartTime = System.currentTimeMillis()
            val sequenceEndTime = bellStartTime + (2 * FINAL_BELL_GAP_MS) + trackDurationMs + VOLUME_RESTORE_BUFFER_MS

            if (sequenceEndTime != estimatedEndTime) {
                prefs.edit().putLong(KEY_BELL_SEQUENCE_END_TIME, sequenceEndTime).commit()
            }

            // Programăm gongul 2 și gongul 3 via AlarmManager (setAlarmClock), imune la Doze și Samsung/Android App Freezer
            scheduleAlarm(appContext, ACTION_FINAL_BELL_2, REQUEST_CODE_FINAL_BELL_2, bellStartTime + FINAL_BELL_GAP_MS, sequenceId)
            scheduleAlarm(appContext, ACTION_FINAL_BELL_3, REQUEST_CODE_FINAL_BELL_3, bellStartTime + (2 * FINAL_BELL_GAP_MS), sequenceId)

            if (hasSavedSystemAlarmVolume(prefs)) {
                scheduleAlarm(appContext, ACTION_RESTORE_VOLUME, REQUEST_CODE_RESTORE_VOLUME, sequenceEndTime, sequenceId)
            }
        }
    }

    fun stopAudio(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        synchronized(this) {
            cancelBellSequenceAlarms(appContext)
            prefs.edit()
                .remove(KEY_BELL_SEQUENCE_ID)
                .remove(KEY_BELL_SEQUENCE_END_TIME)
                .commit()
            try {
                activeAudioJob?.cancel()
                activeAudioJob = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
            releaseAllPlayers()
            releaseWakeLock()
            restoreSavedSystemAlarmVolume(appContext, force = true)
        }
    }

    fun restoreSavedSystemAlarmVolume(context: Context, force: Boolean = false) {
        if (!force && isAudioActive(context)) {
            // Nu restaurăm volumul telefonului în timp ce gongurile sunt în plină redare (ex: când utilizatorul aprinde ecranul)
            return
        }

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val volumeToRestore = originalSystemAlarmVolume ?: run {
            if (prefs.contains(KEY_SAVED_ALARM_VOLUME)) {
                prefs.getInt(KEY_SAVED_ALARM_VOLUME, -1).takeIf { it >= 0 }
            } else null
        }

        if (volumeToRestore != null) {
            try {
                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                val safeVolume = volumeToRestore.coerceIn(0, maxVolume)
                audioManager.setStreamVolume(AudioManager.STREAM_ALARM, safeVolume, 0)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                originalSystemAlarmVolume = null
                prefs.edit().remove(KEY_SAVED_ALARM_VOLUME).apply()
            }
        }
    }

    fun playBellAudio(context: Context, times: Int = 1) {
        val appContext = context.applicationContext
        val job = CoroutineScope(Dispatchers.Default).launch {
            if (times > 1 && canUseExactAlarmClock(appContext)) {
                startFinalBellSequence(appContext)
            } else {
                playBellAudioSuspending(appContext, times)
            }
        }
        activeAudioJob = job
    }

    suspend fun playBellAudioSuspending(
        context: Context,
        times: Int = 1,
        volumePercentOverride: Int? = null
    ) {
        val appContext = context.applicationContext
        audioMutex.withLock {
            val durationMs = if (times > 1) 50_000L else 15_000L
            acquireOrRefreshWakeLock(appContext, durationMs)

            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val (changedSystemVolume, fineVolume) = prepareVolumeAndGetFineVolume(appContext, prefs, volumePercentOverride)

            try {
                repeat(times) { index ->
                    if (!coroutineContext.isActive) return@repeat

                    val completionSignal = CompletableDeferred<Unit>()
                    val trackDurationMs = startSingleBellPlayer(
                        context = appContext,
                        fineVolume = fineVolume,
                        releaseWakeLockOnComplete = false,
                        completionSignal = completionSignal
                    )

                    if (index < times - 1) {
                        // Distanță egală și muzicală între gongurile de final (FINAL_BELL_GAP_MS).
                        // Gongul anterior continuă să rezoneze armonios în fundal fără să fie tăiat brusc.
                        delay(FINAL_BELL_GAP_MS)
                    } else {
                        // Pentru ultimul gong, așteptăm să își termine întreaga vibrație sonoră înainte de a restaura volumul
                        withTimeoutOrNull(trackDurationMs + VOLUME_RESTORE_BUFFER_MS) {
                            completionSignal.await()
                        }
                    }
                }
            } finally {
                releaseAllPlayers()
                // Restaurăm volumul original al alarmei dacă a fost modificat temporar
                if (changedSystemVolume) {
                    restoreSavedSystemAlarmVolume(appContext, force = true)
                }
                releaseWakeLock()
            }
        }
    }
}

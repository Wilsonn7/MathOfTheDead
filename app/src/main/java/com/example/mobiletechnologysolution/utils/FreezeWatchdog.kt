package com.example.mobiletechnologysolution.utils

import android.app.AlertDialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.ScrollView
import android.widget.TextView
import com.badlogic.gdx.Gdx
import java.io.File
import java.io.FileWriter

/**
 * Native Android Thread Watchdog.
 * Runs on a dedicated daemon thread to monitor OpenGL Render Thread heartbeats.
 * If render thread heartbeats freeze for > 3 seconds, captures all thread stack traces,
 * flushes them to freeze_dump.txt, and displays a native Android AlertDialog on the main UI thread.
 */
object FreezeWatchdog {

    @Volatile
    private var lastRenderHeartbeatMs: Long = System.currentTimeMillis()

    @Volatile
    private var isMonitoring: Boolean = false

    private var androidContext: Context? = null
    private var watchdogThread: Thread? = null

    fun init(context: Context) {
        this.androidContext = context.applicationContext
        checkAndShowPreviousDump(context)
        startWatchdog()
    }

    fun onRenderHeartbeat() {
        lastRenderHeartbeatMs = System.currentTimeMillis()
    }

    private fun startWatchdog() {
        if (isMonitoring) return
        isMonitoring = true

        watchdogThread = Thread {
            while (isMonitoring) {
                try {
                    Thread.sleep(1000L)
                    val now = System.currentTimeMillis()
                    val diff = now - lastRenderHeartbeatMs

                    if (diff > 3000L) {
                        Gdx.app?.error("FreezeWatchdog", "RENDER THREAD FREEZE DETECTED! (${diff}ms since last heartbeat)")
                        captureAndDumpStackTraces()
                        Thread.sleep(5000L) // Prevent repeated dialog popups
                    }
                } catch (_: InterruptedException) {
                    break
                } catch (e: Throwable) {
                    Gdx.app?.error("FreezeWatchdog", "Error in watchdog thread: ${e.localizedMessage}")
                }
            }
        }.apply {
            isDaemon = true
            name = "FreezeWatchdogThread"
            start()
        }
    }

    private fun captureAndDumpStackTraces() {
        val stackMap = Thread.getAllStackTraces()
        val sb = StringBuilder()
        sb.append("=== MATH OF THE DEAD FREEZE STACK DUMP ===\n")
        sb.append("Freeze Duration: ${System.currentTimeMillis() - lastRenderHeartbeatMs}ms\n\n")

        for ((thread, stack) in stackMap) {
            sb.append("Thread [${thread.name}] (State: ${thread.state}):\n")
            for (elem in stack) {
                sb.append("    at $elem\n")
            }
            sb.append("\n")
        }

        val dumpText = sb.toString()

        // 1. Write to freeze_dump.txt with immediate flush
        try {
            val ctx = androidContext
            if (ctx != null) {
                val dir = ctx.getExternalFilesDir(null) ?: ctx.filesDir
                val file = File(dir, "freeze_dump.txt")
                val writer = FileWriter(file, false)
                writer.write(dumpText)
                writer.flush()
                writer.close()
            }
        } catch (_: Throwable) {
        }

        // 2. Display native Android AlertDialog on Main Looper UI thread
        val ctx = androidContext ?: return
        Handler(Looper.getMainLooper()).post {
            try {
                val tv = TextView(ctx).apply {
                    text = dumpText
                    setPadding(30, 20, 30, 20)
                    textSize = 12f
                }
                val sv = ScrollView(ctx).apply {
                    addView(tv)
                }

                AlertDialog.Builder(ctx)
                    .setTitle("CRITICAL FREEZE DETECTED (>3s)")
                    .setView(sv)
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .setCancelable(true)
                    .create()
                    .apply {
                        window?.setType(android.view.WindowManager.LayoutParams.TYPE_APPLICATION_PANEL)
                    }
                    .show()
            } catch (_: Throwable) {
                // Ignore dialog window manager exceptions if activity is detached
            }
        }
    }

    private fun checkAndShowPreviousDump(context: Context) {
        try {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            val file = File(dir, "freeze_dump.txt")
            if (file.exists() && file.length() > 0) {
                val dumpText = file.readText()
                Gdx.app?.error("FreezeWatchdog", "Found previous freeze_dump.txt:\n$dumpText")
            }
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        isMonitoring = false
        watchdogThread?.interrupt()
        watchdogThread = null
    }
}

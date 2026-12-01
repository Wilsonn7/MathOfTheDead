package com.example.mobiletechnologysolution

import android.os.Bundle
import android.util.Log
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.example.mobiletechnologysolution.audio.MusicManager
import com.example.mobiletechnologysolution.db.AppDatabaseHelper
import com.example.mobiletechnologysolution.utils.FreezeWatchdog
import com.example.mobiletechnologysolution.utils.InsetsProvider

class MainActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize MusicManager Singleton using applicationContext
        MusicManager.init(applicationContext)

        // Capture uncaught startup exceptions for diagnostic logging
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("MathOfTheDead", "CRITICAL UNCAUGHT EXCEPTION on thread ${thread.name}", throwable)
        }

        // Window Insets Listener for System Navigation Bars & Display Cutouts
        try {
            ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { _, insets ->
                val sysBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
                )
                InsetsProvider.androidInsetLeft = sysBars.left
                InsetsProvider.androidInsetRight = sysBars.right
                InsetsProvider.androidInsetTop = sysBars.top
                InsetsProvider.androidInsetBottom = sysBars.bottom
                insets
            }
        } catch (e: Throwable) {
            Log.w("MathOfTheDead", "WindowInsets listener failed", e)
        }

        // Configuration for libGDX Android launcher
        val config = AndroidApplicationConfiguration().apply {
            useAccelerometer = false
            useCompass = false
            useGyroscope = false
            useImmersiveMode = true // Enable full immersive mode
            useGL30 = false // GL ES 2.0 fallback compatibility for all GPUs

            r = 8
            g = 8
            b = 8
            a = 8
            depth = 16
            stencil = 0
            numSamples = 0
        }

        try {
            // Initialize FreezeWatchdog for native thread freeze diagnostics
            FreezeWatchdog.init(applicationContext)

            // Instantiate Non-Null SQLite/Room AppDatabaseHelper before initialize()
            val dbHelper = AppDatabaseHelper(applicationContext)
            initialize(MathOfTheDeadGame(dbHelper, dbHelper, dbHelper, dbHelper), config)
        } catch (e: Throwable) {
            Log.e("MathOfTheDead", "Failed to initialize libGDX Game Application & Database Helper", e)
            throw e
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.onPause()
    }

    override fun onResume() {
        super.onResume()
        MusicManager.onResume()
    }

    override fun onDestroy() {
        FreezeWatchdog.stop()
        MusicManager.release()
        super.onDestroy()
    }
}

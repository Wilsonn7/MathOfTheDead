package com.example.mobiletechnologysolution.utils

import com.badlogic.gdx.Gdx
import java.io.File
import java.io.FileWriter

/**
 * Real-time Step Trace Utility.
 * Writes each step to bootlog.txt with immediate flush() BEFORE execution,
 * and maintains lastStepName for on-screen diagnostic overlays.
 */
object StepTrace {

    var lastStepName: String = "StepTrace: Ready"
        private set

    fun log(name: String) {
        lastStepName = name
        Gdx.app?.log("StepTrace", "[STEP] $name")
        BootLog.addStep(name)
        BootLog.startStep(name)

        try {
            val fileHandle = Gdx.files?.local("bootlog.txt")
            if (fileHandle != null) {
                val file = fileHandle.file()
                val writer = FileWriter(file, true)
                writer.write("[${System.currentTimeMillis()}] $name\n")
                writer.flush()
                writer.close()
            }
        } catch (_: Throwable) {
        }
    }
}

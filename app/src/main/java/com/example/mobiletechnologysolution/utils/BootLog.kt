package com.example.mobiletechnologysolution.utils

import com.badlogic.gdx.Gdx

object BootLog {

    enum class StepStatus {
        PENDING,
        RUNNING,
        OK,
        FAIL,
        STUCK
    }

    data class LogStep(
        val name: String,
        var status: StepStatus = StepStatus.PENDING,
        var startTimeMs: Long = 0L,
        var durationMs: Long = 0L,
        var errorMsg: String = ""
    )

    private val steps = mutableListOf<LogStep>()
    var lastError: String = ""
        private set

    init {
        // Register default steps
        addStep("01_SpriteBatch_Font")
        addStep("02_ProgressManager")
        addStep("03_AudioManager")
        addStep("04_UIStyleFactory")
        addStep("05_ModelBatch")
        addStep("06_Environment")
        addStep("07_ZombieModelFactory")
        addStep("08_ProceduralWorldBuilder")
        addStep("09_ParticleSystem3D")
        addStep("10_ScreenManager")
        addStep("11_SplashScreen")
    }

    fun addStep(name: String) {
        synchronized(steps) {
            if (steps.none { it.name == name }) {
                steps.add(LogStep(name))
            }
        }
    }

    fun startStep(name: String) {
        synchronized(steps) {
            val step = steps.find { it.name == name } ?: LogStep(name).also { steps.add(it) }
            step.status = StepStatus.RUNNING
            step.startTimeMs = System.currentTimeMillis()
            Gdx.app?.log("BootLog", "[RUNNING] $name")
        }
    }

    fun logOk(name: String) {
        synchronized(steps) {
            val step = steps.find { it.name == name } ?: LogStep(name).also { steps.add(it) }
            step.status = StepStatus.OK
            step.durationMs = System.currentTimeMillis() - step.startTimeMs
            Gdx.app?.log("BootLog", "[OK] $name (${step.durationMs}ms)")
        }
        writeLogToFile()
    }

    fun logFail(name: String, throwable: Throwable) {
        val msg = throwable.localizedMessage ?: throwable.toString()
        synchronized(steps) {
            val step = steps.find { it.name == name } ?: LogStep(name).also { steps.add(it) }
            step.status = StepStatus.FAIL
            step.errorMsg = msg
            step.durationMs = System.currentTimeMillis() - step.startTimeMs
            lastError = "$name: $msg"
            Gdx.app?.error("BootLog", "[FAIL] $name - $msg", throwable)
        }
        writeLogToFile()
    }

    fun updateStuckCheck() {
        val now = System.currentTimeMillis()
        synchronized(steps) {
            for (step in steps) {
                if (step.status == StepStatus.RUNNING && (now - step.startTimeMs) > 3000L) {
                    step.status = StepStatus.STUCK
                    lastError = "${step.name} STUCK (>3s)"
                    Gdx.app?.error("BootLog", "[STUCK] ${step.name} exceeded 3000ms")
                }
            }
        }
    }

    fun getSteps(): List<LogStep> {
        synchronized(steps) {
            return steps.map { it.copy() }
        }
    }

    private fun writeLogToFile() {
        try {
            val sb = StringBuilder()
            sb.append("=== MATH OF THE DEAD BOOT LOG ===\n")
            synchronized(steps) {
                for (s in steps) {
                    sb.append("${s.name} | ${s.status} | ${s.durationMs}ms | ${s.errorMsg}\n")
                }
            }
            sb.append("\nLast Error: $lastError\n")

            // Write to local internal storage
            Gdx.files?.local("bootlog.txt")?.writeString(sb.toString(), false)
        } catch (_: Throwable) {
            // Ignore file write errors
        }
    }
}

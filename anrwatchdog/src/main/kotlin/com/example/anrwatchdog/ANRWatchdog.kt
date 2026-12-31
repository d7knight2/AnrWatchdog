package com.example.anrwatchdog

import android.app.Application
import android.util.Log
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.debug.DebugProbes

class ANRWatchdog private constructor(private val application: Application) {
    private var timeout: Long = 5000L
    private var logLevel: Int = Log.INFO
    private var callback: ((Thread) -> Unit)? = null
    private var running = false
    private var thread: Thread? = null

    companion object {
        private var instance: ANRWatchdog? = null
        @OptIn(ExperimentalCoroutinesApi::class)
        fun initialize(application: Application): ANRWatchdog {
            if (instance == null) {
                instance = ANRWatchdog(application)
                installCoroutineDebugProbes()
            }
            return instance!!
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        private fun installCoroutineDebugProbes() {
            try {
                DebugProbes.install()
                DebugProbes.enableCreationStackTraces = true
            } catch (error: Throwable) {
                // kotlinx-coroutines-debug installs a JVM agent that needs
                // java.lang.management.ManagementFactory, which Android does not provide.
                Log.w("ANRWatchdog", "Coroutine debug probes unavailable: ${error.message}")
            }
        }
    }

    fun setTimeout(timeout: Long): ANRWatchdog {
        this.timeout = timeout
        return this
    }

    fun setLogLevel(level: Int): ANRWatchdog {
        this.logLevel = level
        return this
    }

    fun setCallback(callback: (Thread) -> Unit): ANRWatchdog {
        this.callback = callback
        return this
    }

    fun start(): ANRWatchdog {
        if (running) return this
        running = true
        thread = Thread {
            while (running) {
                try {
                    Thread.sleep(timeout)
                    // Simulate ANR detection for demo
                    callback?.invoke(Thread.currentThread())
                    if (logLevel <= Log.DEBUG) {
                        Log.d("ANRWatchdog", "ANR detected (simulated)")
                    }
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
        thread?.start()
        return this
    }

    fun stop() {
        running = false
        thread?.interrupt()
    }
}

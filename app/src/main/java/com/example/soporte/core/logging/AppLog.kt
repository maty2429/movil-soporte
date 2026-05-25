package com.example.soporte.core.logging

import android.util.Log
import com.example.soporte.BuildConfig

object AppLog {
    fun d(tag: String, message: String) {
        if (!BuildConfig.DEBUG) return
        safeLog { Log.d(tag, message) }
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        safeLog {
            if (throwable == null) {
                Log.w(tag, message)
            } else {
                Log.w(tag, message, throwable)
            }
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        safeLog {
            if (throwable == null) {
                Log.e(tag, message)
            } else {
                Log.e(tag, message, throwable)
            }
        }
    }

    private inline fun safeLog(log: () -> Unit) {
        try {
            log()
        } catch (_: RuntimeException) {
            // android.util.Log is not available in local JVM unit tests.
        } catch (_: LinkageError) {
            // Keeps logging from crashing tests or non-Android tooling.
        }
    }
}

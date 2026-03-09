package com.example.iwash

import android.app.Application
import android.util.Log
import android.widget.Toast

class IWashApp : Application() {

    companion object {
        private const val TAG = "IWashApp"
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "IWashApp onCreate - setting up global crash handler")

        // Global uncaught exception handler to catch ALL crashes
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e(TAG, "=== UNCAUGHT EXCEPTION ===", throwable)
            Log.e(TAG, "Thread: ${thread.name}")
            Log.e(TAG, "Exception: ${throwable.javaClass.simpleName}: ${throwable.message}")
            Log.e(TAG, "Stack trace:", throwable)

            // Try to show a toast (might not work on non-main thread)
            try {
                android.os.Handler(mainLooper).post {
                    Toast.makeText(
                        this@IWashApp,
                        "[CRASH] ${throwable.javaClass.simpleName}: ${throwable.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to show crash toast", e)
            }

            // Delegate to default handler (will show crash dialog)
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}

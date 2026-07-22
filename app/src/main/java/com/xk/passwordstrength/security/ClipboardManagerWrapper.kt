package com.xk.passwordstrength.security

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Manages copying passwords to the clipboard with a configurable auto-clear timeout.
 *
 * Uses two mechanisms:
 *  1. A long-running in-process coroutine that clears the clipboard after the timeout.
 *  2. A WorkManager OneTimeWorkRequest as a backup clear trigger.
 */
class ClipboardManagerWrapper(
    private val context: Context,
    private val clipboard: ClipboardManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /**
     * Copy [text] to the system clipboard using the X-K label prefix, then schedule
     * an auto-clear after [timeoutSeconds] seconds (0 = no auto-clear).
     */
    fun copyWithAutoClear(text: String, timeoutSeconds: Int) {
        val labeled = ClipboardClearWorker.XK_CLIP_PREFIX + text
        clipboard.setPrimaryClip(ClipData.newPlainText("X-K", labeled))
        if (timeoutSeconds <= 0) return

        scope.launch {
            delay(timeoutSeconds * 1000L)
            clearIfStillOurs()
        }

        // Backup WorkManager clear.
        val request = OneTimeWorkRequestBuilder<ClipboardClearWorker>()
            .setInitialDelay(timeoutSeconds.toLong(), TimeUnit.SECONDS)
            .setInputData(workDataOf())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            ClipboardClearWorker.WORK_NAME,
            androidx.work.ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun clearIfStillOurs() {
        val current = clipboard.primaryClip
        if (current != null && current.itemCount > 0) {
            val text = current.getItemAt(0).text?.toString() ?: ""
            if (text.startsWith(ClipboardClearWorker.XK_CLIP_PREFIX)) {
                clipboard.setPrimaryClip(ClipData.newPlainText("X-K", ""))
            }
        }
    }
}

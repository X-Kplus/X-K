package com.xk.passwordstrength.security

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * WorkManager worker that clears the system clipboard of any X-K-managed copy.
 * It replaces the current clip with an empty placeholder after the configured delay.
 */
class ClipboardClearWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val clipboard = applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        // Only clear if the current clip was set by X-K (we use a specific label).
        val current = clipboard.primaryClip
        if (current != null && current.itemCount > 0) {
            val text = current.getItemAt(0).text?.toString() ?: ""
            if (text.startsWith(XK_CLIP_PREFIX)) {
                clipboard.setPrimaryClip(ClipData.newPlainText("X-K", ""))
            }
        }
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "xk_clipboard_clear_work"
        const val XK_CLIP_PREFIX = "XK::"
    }
}

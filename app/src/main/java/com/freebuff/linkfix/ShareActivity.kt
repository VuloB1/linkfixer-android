package com.freebuff.linkfix

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle

/**
 * Invisible share target. The activity has no window (Theme.NoDisplay).
 * It fixes the link, copies it, posts a small notification, updates the counter
 * and finishes.
 */
class ShareActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent?.getStringExtra(Intent.EXTRA_TEXT)
            ?: intent?.getStringExtra(Intent.EXTRA_SUBJECT)
        if (intent?.action != Intent.ACTION_SEND || text.isNullOrBlank()) {
            Notifier.notifyResult(this, false, null, "No recibí ningún link.")
        } else {
            val result = LinkFixer.fix(text)
            val fixed = result.fixed
            if (fixed == null) {
                Notifier.notifyResult(this, false, null, result.message ?: "No se pudo arreglar el link.")
            } else {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("link arreglado", fixed))
                Stats.record(this, result.platform)
                Notifier.notifyResult(this, true, result.platform, fixed)
            }
        }
        finish()
    }
}

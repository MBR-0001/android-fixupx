package dev.fixupx.clipfix

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.util.Log
import android.widget.Toast

/** Transparent activity: reads the clipboard once it has focus, rewrites it, and closes. */
class RewriteActivity : Activity() {

    private var done = false

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || done) return
        done = true
        rewriteClipboard()
        finish()
        overridePendingTransition(0, 0)
    }

    private fun rewriteClipboard() {
        val cm = getSystemService(ClipboardManager::class.java)
        val original = cm.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(this)?.toString()
        if (original == null) {
            Log.w(TAG, "Clipboard empty or unreadable")
            toast("Clipboard is empty")
            return
        }
        val rewritten = LinkRewriter.rewrite(original)
        if (rewritten == null) {
            Log.i(TAG, "No x.com/twitter.com link in clip, nothing to do")
            toast("No X/Twitter link in clipboard")
            return
        }
        cm.setPrimaryClip(ClipData.newPlainText("fixupx", rewritten))
        Log.i(TAG, "Rewrote clip: \"$original\" -> \"$rewritten\"")
        toast("Link fixed")
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        const val TAG = "FixupX"
    }
}

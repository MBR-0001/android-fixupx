package dev.fixupx.clipfix

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dp = resources.displayMetrics.density
        fun px(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(px(24), px(24), px(24), px(24))
            setOnApplyWindowInsetsListener { v, insets ->
                val b = insets.getInsets(WindowInsets.Type.systemBars())
                v.setPadding(px(24) + b.left, px(24) + b.top, px(24) + b.right, px(24) + b.bottom)
                insets
            }
        }
        fun text(size: Float, bold: Boolean = false, s: String) = TextView(this).apply {
            textSize = size
            text = s
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, px(12), 0, px(12))
        }

        root.addView(text(24f, true, "FixupX"))
        root.addView(text(16f, s = "Copy an x.com / twitter.com link, then tap the \"Fix X link\" tile " +
            "in Quick Settings. The link in your clipboard is rewritten to fixupx.com " +
            "(query and fragment removed).\n\n" +
            "Android 10+ doesn't let background apps read the clipboard, so a tap is needed each time."))

        root.addView(Button(this).apply {
            text = "Add tile to Quick Settings"
            setOnClickListener { addTile() }
        })
        setContentView(root)
    }

    private fun addTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            getSystemService(StatusBarManager::class.java).requestAddTileService(
                ComponentName(this, RewriteTileService::class.java),
                "Fix X link",
                Icon.createWithResource(this, R.drawable.ic_tile),
                mainExecutor
            ) { }
        } else {
            Toast.makeText(this, "Edit Quick Settings and drag \"Fix X link\" in", Toast.LENGTH_LONG).show()
        }
    }
}

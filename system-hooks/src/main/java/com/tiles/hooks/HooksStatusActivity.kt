package com.tiles.hooks

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class HooksStatusActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(48, 96, 48, 48)
            gravity = Gravity.START
        }
        root.addView(TextView(this).apply {
            text = "SYSTEM HOOKS"
            textSize = 13f
            setTextColor(Color.parseColor("#0050EF"))
        })
        root.addView(TextView(this).apply {
            text = "tiles wp 8.1"
            textSize = 42f
            setTextColor(Color.WHITE)
            setPadding(0, 8, 0, 24)
        })
        root.addView(TextView(this).apply {
            text = "1. Enable this module in LSPosed.\n" +
                "2. Check scope: System Framework (android) & System UI.\n" +
                "3. Enable RRO: com.tiles.overlay.framework\n" +
                "   (cmd overlay enable com.tiles.overlay.framework)\n" +
                "4. Install Magisk/KernelSU module:\n" +
                "   tiles-selawik-font-v1.zip\n" +
                "5. Reboot emulator / device.\n\n" +
                "Safe: all hooks are try/catch guarded."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            setLineSpacing(6f, 1.15f)
        })
        setContentView(root)
    }
}

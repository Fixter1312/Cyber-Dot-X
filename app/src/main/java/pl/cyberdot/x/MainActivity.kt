package pl.cyberdot.x

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 20)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 20)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(android.graphics.Color.rgb(8, 13, 20))
        }
        root.addView(TextView(this).apply {
            text = "CYBER DOT X"
            textSize = 30f
            setTextColor(android.graphics.Color.rgb(244, 234, 50))
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
        })
        root.addView(TextView(this).apply {
            text = "SIX GLYPH MATRIX TOYS\nMUSIC / AGENDA / BATTERY\nSYSTEM / TIMER / NOTES"
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(35, 221, 235))
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 32)
            typeface = android.graphics.Typeface.MONOSPACE
        })
        root.addView(Button(this).apply {
            text = "OPEN GLYPH TOY MANAGER"
            setOnClickListener {
                startActivity(Intent().setComponent(ComponentName(
                    "com.nothing.thirdparty",
                    "com.nothing.thirdparty.matrix.toys.manager.ToysManagerActivity"
                )))
            }
        })
        setContentView(root)
    }
}
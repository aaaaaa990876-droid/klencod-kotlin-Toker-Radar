
package com.toker.pubgradar

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.min

class MainActivity : Activity() {

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(7, 13, 18)
        window.navigationBarColor = Color.rgb(7, 13, 18)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(7, 13, 18))
            setPadding(dp(12), dp(28), dp(12), dp(12))
        }

        val title = TextView(this).apply {
            text = "TOKER PUBG RADAR"
            textSize = 27f
            gravity = Gravity.CENTER
            letterSpacing = 0.015f
            setTextColor(Color.rgb(77, 255, 166))
        }

        val subtitle = TextView(this).apply {
            text = "TACTICAL RADAR SYSTEM"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(125, 130, 138))
        }

        root.addView(title)
        root.addView(subtitle)

        val radar = RadarView()
        root.addView(
            radar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val footer = TextView(this).apply {
            text = "RADAR ONLINE  |  DEMO MODE"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(0, 255, 40))
            setPadding(0, dp(8), 0, dp(12))
        }

        root.addView(footer)

        setContentView(root)
    }

    private inner class RadarView : View(this@MainActivity) {

        private val grid = Paint(Paint.ANTI_ALIAS_FLAG)
        private val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = dp(15).toFloat()
            textAlign = Paint.Align.CENTER
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            canvas.drawColor(Color.rgb(7, 13, 18))

            val cx = width / 2f
            val cy = height / 2f

            val radius = min(width, height) * 0.43f

            if (radius <= 0f) return

            // Radar circles
            grid.apply {
                color = Color.rgb(35, 91, 72)
                style = Paint.Style.STROKE
                strokeWidth = dp(1.3f).toFloat()
            }

            canvas.drawCircle(cx, cy, radius, grid)
            canvas.drawCircle(cx, cy, radius * 0.66f, grid)
            canvas.drawCircle(cx, cy, radius * 0.33f, grid)

            // Radar directions
            canvas.drawLine(
                cx - radius, cy,
                cx + radius, cy, grid
            )

            canvas.drawLine(
                cx, cy - radius,
                cx, cy + radius, grid
            )

            // Direction labels
            text.color = Color.WHITE
            text.textSize = dp(15).toFloat()

            canvas.drawText("N", cx, cy - radius - dp(12), text)
            canvas.drawText("S", cx, cy + radius + dp(24), text)
            canvas.drawText("W", cx - radius - dp(17), cy + dp(6), text)
            canvas.drawText("E", cx + radius + dp(17), cy + dp(6), text)

            // Simulated radar contacts
            val contacts = arrayOf(
                Pair(0.18f, -0.42f),
                Pair(0.68f, 0.00f),
                Pair(-0.58f, 0.55f),
                Pair(0.23f, 0.48f),
                Pair(-0.22f, -0.22f)
            )

            dot.apply {
                color = Color.rgb(255, 0, 0)
                style = Paint.Style.FILL
            }

            contacts.forEach { contact ->
                val x = cx + radius * contact.first
                val y = cy + radius * contact.second

                canvas.drawCircle(
                    x, y, dp(7).toFloat(), dot
                )
            }

            // Player position
            dot.color = Color.rgb(0, 255, 30)

            canvas.drawCircle(
                cx, cy, dp(9).toFloat(), dot
            )
        }
    }
}

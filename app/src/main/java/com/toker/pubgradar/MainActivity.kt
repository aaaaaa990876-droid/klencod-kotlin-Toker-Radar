package com.toker.pubgradar

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class MainActivity : Activity() {

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(7, 13, 18)
        window.navigationBarColor = Color.rgb(7, 13, 18)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(14), dp(24), dp(14), dp(12))
            setBackgroundColor(Color.rgb(7, 13, 18))
        }

        val title = TextView(this).apply {
            text = "TOKER PUBG RADAR"
            textSize = 25f
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            letterSpacing = 0.04f
            setTextColor(Color.rgb(77, 255, 166))
        }

        val subtitle = TextView(this).apply {
            text = "TACTICAL RADAR  /  DEMO"
            textSize = 11f
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
            setTextColor(Color.rgb(126, 157, 153))
        }

        root.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(subtitle, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(5) })

        val radar = RadarView()
        root.addView(radar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply {
            topMargin = dp(18)
            bottomMargin = dp(12)
        })

        val status = TextView(this).apply {
            text = "● RADAR ONLINE"
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(77, 255, 166))
        }

        val note = TextView(this).apply {
            text = "SIMULATED CONTACTS ONLY  •  DEMO MODE"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(126, 157, 153))
        }

        root.addView(status, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(note, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(6) })

        setContentView(root)
    }

    private inner class RadarView : View(this@MainActivity) {

        private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(35, 100, 76)
            style = Paint.Style.STROKE
            strokeWidth = dp(1).toFloat()
        }

        private val sweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 77, 255, 166)
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
            strokeCap = Paint.Cap.ROUND
        }

        private val contactPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 75, 75)
            style = Paint.Style.FILL
        }

        private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(77, 255, 166)
            style = Paint.Style.FILL
        }

        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(180, 215, 200)
            textSize = dp(12).toFloat()
            textAlign = Paint.Align.CENTER
        }

        private val radarBounds = RectF()

        // Fixed demo positions: normalized coordinates within the radar circle.
        private val contacts = listOf(
            Contact(-0.18f, -0.62f, "A"),
            Contact(0.58f, -0.22f, "B"),
            Contact(0.42f, 0.48f, "C"),
            Contact(-0.60f, 0.35f, "D"),
            Contact(-0.24f, -0.12f, "E")
        )

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawColor(Color.rgb(9, 18, 23))

            val cx = width / 2f
            val cy = height / 2f
            val radius = min(width, height) * 0.40f
            if (radius <= 0f) return

            // Concentric radar rings.
            canvas.drawCircle(cx, cy, radius, gridPaint)
            canvas.drawCircle(cx, cy, radius * 0.75f, gridPaint)
            canvas.drawCircle(cx, cy, radius * 0.50f, gridPaint)
            canvas.drawCircle(cx, cy, radius * 0.25f, gridPaint)

            // Crosshair.
            canvas.drawLine(cx - radius, cy, cx + radius, cy, gridPaint)
            canvas.drawLine(cx, cy - radius, cx, cy + radius, gridPaint)

            // Compass labels.
            labelPaint.textSize = dp(13).toFloat()
            canvas.drawText("N", cx, cy - radius - dp(12), labelPaint)
            canvas.drawText("S", cx, cy + radius + dp(22), labelPaint)
            canvas.drawText("W", cx - radius - dp(15), cy + dp(4), labelPaint)
            canvas.drawText("E", cx + radius + dp(15), cy + dp(4), labelPaint)

            // Rotating sweep line (visual demo only).
            val elapsed = System.currentTimeMillis() % 6000L
            val angle = (elapsed.toFloat() / 6000f) * (2f * Math.PI.toFloat())
            val sweepX = cx + cos(angle.toDouble()).toFloat() * radius
            val sweepY = cy + sin(angle.toDouble()).toFloat() * radius
            canvas.drawLine(cx, cy, sweepX, sweepY, sweepPaint)

            // Simulated red contacts.
            contacts.forEach { contact ->
                val x = cx + contact.x * radius
                val y = cy + contact.y * radius
                canvas.drawCircle(x, y, dp(5).toFloat(), contactPaint)
                labelPaint.textSize = dp(10).toFloat()
                labelPaint.textAlign = Paint.Align.LEFT
                labelPaint.color = Color.rgb(255, 170, 160)
                canvas.drawText(contact.label, x + dp(8), y + dp(4), labelPaint)
                labelPaint.textAlign = Paint.Align.CENTER
                labelPaint.color = Color.rgb(180, 215, 200)
            }

            // Center marker.
            canvas.drawCircle(cx, cy, dp(7).toFloat(), playerPaint)
            canvas.drawCircle(cx, cy, dp(13).toFloat(), gridPaint)

            // Keep the sweep animated.
            postInvalidateDelayed(50L)
        }

        private data class Contact(
            val x: Float,
            val y: Float,
            val label: String
        )
    }
}

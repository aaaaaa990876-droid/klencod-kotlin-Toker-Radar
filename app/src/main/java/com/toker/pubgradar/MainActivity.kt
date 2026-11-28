// Kotlin, Android — TOKER X radar dashboard; standalone demo UI with interactive feature switches
package com.toker.pubgradar

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class MainActivity : Activity() {
    private lateinit var radar: RadarView
    private lateinit var status: TextView
    private val enabled = linkedMapOf(
        "RADAR" to true,
        "GRID" to true,
        "DIST" to true,
        "LABELS" to true,
        "ALERT" to false
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 13, 18)
        window.navigationBarColor = Color.rgb(7, 13, 18)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            setBackgroundColor(Color.rgb(7, 13, 18))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "TOKER X"
            textSize = 27f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            letterSpacing = 0.12f
            setTextColor(Color.rgb(77, 255, 166))
        }
        val version = TextView(this).apply {
            text = "  RADAR  /  v1.1"
            textSize = 11f
            setTextColor(Color.rgb(126, 157, 153))
        }
        header.addView(brand)
        header.addView(version)
        page.addView(header)

        page.addView(label("CONTROL PANEL", 11f, Color.rgb(126, 157, 153)), margin(0, 5, 0, 8))

        val switchScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val switchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        enabled.keys.forEach { key ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setBackgroundColor(Color.rgb(19, 29, 35))
            }
            val toggle = Switch(this).apply {
                text = key
                textSize = 11f
                showText = false
                isChecked = enabled[key] == true
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.rgb(77, 255, 166))
                setOnCheckedChangeListener { _, checked ->
                    enabled[key] = checked
                    radar.invalidate()
                    updateStatus()
                }
            }
            item.addView(toggle)
            item.addView(label(key, 10f, Color.rgb(180, 205, 197)))
            val params = LinearLayout.LayoutParams(dp(94), dp(76))
            params.setMargins(0, 0, dp(8), 0)
            switchRow.addView(item, params)
        }
        switchScroll.addView(switchRow)
        page.addView(switchScroll)

        val section = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        section.addView(label("LIVE RADAR", 13f, Color.WHITE))
        val spacer = View(this)
        section.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        status = label("DEMO DATA", 10f, Color.rgb(77, 255, 166))
        section.addView(status)
        page.addView(section, margin(0, 18, 0, 8))

        radar = RadarView()
        page.addView(radar, LinearLayout.LayoutParams(-1, dp(420)).apply {
            topMargin = dp(4)
            bottomMargin = dp(12)
        })

        val footer = label(
            "TRAINING DISPLAY  •  SIMULATED CONTACTS ONLY",
            10f,
            Color.rgb(126, 157, 153)
        )
        footer.gravity = Gravity.CENTER
        page.addView(footer, margin(0, 4, 0, 2))

        val scroll = ScrollView(this)
        scroll.addView(page)
        setContentView(scroll)
        updateStatus()
    }

    private fun updateStatus() {
        val count = enabled.values.count { it }
        status.text = "$count / ${enabled.size} ACTIVE"
    }

    private fun label(value: String, size: Float, color: Int) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
        }

    private fun margin(l: Int, t: Int, r: Int, b: Int) =
        LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(l), dp(t), dp(r), dp(b))
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private inner class RadarView : View(this@MainActivity) {
        private val line = Paint(Paint.ANTI_ALIAS_FLAG)
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(157, 195, 181)
            textSize = dp(11).toFloat()
        }
        private val contacts = listOf(
            Contact(28.0, 0.38, "A", 84),
            Contact(102.0, 0.68, "B", 156),
            Contact(165.0, 0.51, "C", 112),
            Contact(238.0, 0.78, "D", 201),
            Contact(318.0, 0.29, "E", 63)
        )

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val radius = min(width, height) * 0.39f
            if (radius <= 0f) return

            canvas.drawColor(Color.rgb(9, 18, 23))
            if (enabled["RADAR"] != true) {
                text.textAlign = Paint.Align.CENTER
                canvas.drawText("RADAR PAUSED", cx, cy, text)
                return
            }

            line.color = Color.rgb(35, 91, 72)
            line.style = Paint.Style.STROKE
            line.strokeWidth = dp(1).toFloat()
            if (enabled["GRID"] == true) {
                canvas.drawCircle(cx, cy, radius, line)
                canvas.drawCircle(cx, cy, radius * 0.66f, line)
                canvas.drawCircle(cx, cy, radius * 0.33f, line)
                canvas.drawLine(cx - radius, cy, cx + radius, cy, line)
                canvas.drawLine(cx, cy - radius, cx, cy + radius, line)
            } else {
                canvas.drawCircle(cx, cy, radius, line)
            }

            text.textAlign = Paint.Align.CENTER
            canvas.drawText("N", cx, cy - radius - dp(9), text)
            canvas.drawText("S", cx, cy + radius + dp(18), text)
            canvas.drawText("W", cx - radius - dp(12), cy + dp(4), text)
            canvas.drawText("E", cx + radius + dp(12), cy + dp(4), text)

            contacts.forEach { contact ->
                val angle = Math.toRadians(contact.bearing - 90.0)
                val x = cx + cos(angle).toFloat() * radius * contact.range
                val y = cy + sin(angle).toFloat() * radius * contact.range
                fill.style = Paint.Style.FILL
                fill.color = Color.rgb(255, 85, 78)
                canvas.drawCircle(x, y, dp(5).toFloat(), fill)

                if (enabled["LABELS"] == true) {
                    text.textAlign = Paint.Align.LEFT
                    text.color = Color.rgb(255, 180, 160)
                    canvas.drawText(contact.name, x + dp(8), y - dp(4), text)
                }
                if (enabled["DIST"] == true) {
                    text.textAlign = Paint.Align.LEFT
                    text.color = Color.rgb(157, 195, 181)
                    canvas.drawText("${contact.meters}m", x + dp(8), y + dp(10), text)
                }
            }

            fill.color = Color.rgb(77, 255, 166)
            canvas.drawCircle(cx, cy, dp(6).toFloat(), fill)
            if (enabled["ALERT"] == true) {
                line.color = Color.rgb(255, 190, 65)
                line.style = Paint.Style.STROKE
                line.strokeWidth = dp(2).toFloat()
                canvas.drawCircle(cx, cy, radius * 0.92f, line)
            }
        }

        private data class Contact(
            val bearing: Double,
            val range: Double,
            val name: String,
            val meters: Int
        )
    }
}

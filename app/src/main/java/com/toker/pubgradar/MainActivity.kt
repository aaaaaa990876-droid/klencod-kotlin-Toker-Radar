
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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.min

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 30, 20, 20)
            setBackgroundColor(Color.rgb(8, 14, 19))
        }

        val title = TextView(this).apply {
            text = "TOKER PUBG RADAR"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(70, 255, 160))
        }

        val subtitle = TextView(this).apply {
            text = "TACTICAL RADAR SYSTEM"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
        }

        val radar = RadarView()

        val status = TextView(this).apply {
            text = "RADAR ONLINE  |  DEMO MODE"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(radar, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))
        layout.addView(status)

        setContentView(layout)
    }

    inner class RadarView : View(this@MainActivity) {
        private val paint = Paint(3)

        private val contacts = listOf(
            Pair(25f, 0.4f),
            Pair(90f, 0.7f),
            Pair(155f, 0.55f),
            Pair(230f, 0.8f),
            Pair(315f, 0.3f)
        )

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width / 2f
            val cy = height / 2f
            val r = min(width, height) * 0.40f

            paint.color = Color.rgb(30, 100, 75)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f

            canvas.drawCircle(cx, cy, r, paint)
            canvas.drawCircle(cx, cy, r * 0.66f, paint)
            canvas.drawCircle(cx, cy, r * 0.33f, paint)

            canvas.drawLine(cx-r, cy, cx+r, cy, paint)
            canvas.drawLine(cx, cy-r, cx, cy+r, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.GREEN

            canvas.drawCircle(cx, cy, 9f, paint)

            for ((angle, distance) in contacts) {
                val rad = Math.toRadians(
                    (angle - 90).toDouble()
                )

                val x = cx + cos(rad).toFloat() * r * distance
                val y = cy + sin(rad).toFloat() * r * distance

                paint.color = Color.RED
                canvas.drawCircle(x, y, 9f, paint)
            }

            paint.color = Color.WHITE
            paint.textSize = 25f
            canvas.drawText("N", cx-8, cy-r-15, paint)
            canvas.drawText("S", cx-8, cy+r+35, paint)
            canvas.drawText("E", cx+r+15, cy+8, paint)
            canvas.drawText("W", cx-r-35, cy+8, paint)
        }
    }
}

package com.fefe.volumeturbo

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        val prefs = getSharedPreferences("p", MODE_PRIVATE)
        val pad = (24 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }
        val title = TextView(this).apply { text = "Volume Turbo"; textSize = 30f }
        val label = TextView(this).apply { textSize = 20f; setPadding(0, pad, 0, pad / 2) }
        val seek = SeekBar(this).apply { max = 100; progress = prefs.getInt("p", 0) }
        val warn = TextView(this).apply {
            text = "Use junto com o volume do celular no máximo. Reforço alto demais distorce o som e pode danificar o alto-falante e a audição. Suba aos poucos."
            textSize = 14f
            setPadding(0, pad, 0, pad)
        }
        val off = Button(this).apply { text = "Desligar" }

        fun update(p: Int) { label.text = "Reforço: $p%" }
        fun send(p: Int) {
            prefs.edit().putInt("p", p).apply()
            if (p == 0) {
                stopService(Intent(this, BoostService::class.java))
            } else {
                startForegroundService(
                    Intent(this, BoostService::class.java).putExtra("gain", p * 15)
                )
            }
        }

        update(seek.progress)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar, p: Int, fromUser: Boolean) = update(p)
            override fun onStartTrackingTouch(s: SeekBar) {}
            override fun onStopTrackingTouch(s: SeekBar) = send(s.progress)
        })
        off.setOnClickListener { seek.progress = 0; send(0) }

        root.addView(title); root.addView(label); root.addView(seek)
        root.addView(warn); root.addView(off)
        setContentView(root)
    }
}

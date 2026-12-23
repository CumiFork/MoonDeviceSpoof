package com.cumifork.moondevicespoof

import android.app.Activity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val keys = PresetManager.PRESETS.keys.toList()
        val labels = keys.map { "${PresetManager.PRESETS[it]!!.label} (${it.uppercase()})" }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, labels)
        }

        val status = TextView(this).apply {
            textSize = 13f
            setPadding(0, 32, 0, 32)
        }

        fun refreshView() {
            val p = PresetManager.getPrefs(this)
            status.text = """
                Negara Aktif : ${p.getString("country", "-")} (${p.getString("operator_name", "-")})
                Device Spoof : ${p.getString("dev_brand", "-")} ${p.getString("dev_model", "-")} (${p.getString("dev_device", "-")})
                MCC/MNC      : ${p.getString("mcc_mnc", "-")} | ISO: ${p.getString("iso", "-")}
                Timezone     : ${p.getString("timezone", "-")} | Locale: ${p.getString("locale_tag", "-")}
                Android ID   : ${p.getString("android_id", "-")}
                Widevine ID  : ${p.getString("widevine_id", "-")}
                Serial       : ${p.getString("serial", "-")}
            """.trimIndent()
        }

        val btn = Button(this).apply {
            text = "Acak Device + ID & Terapkan Negara (Tanpa Reboot)"
            setOnClickListener {
                val code = keys[spinner.selectedItemPosition]
                PresetManager.rotate(this@MainActivity, code)
                refreshView()
            }
        }

        layout.addView(spinner)
        layout.addView(btn)
        layout.addView(status)
        setContentView(layout)

        val prefs = PresetManager.getPrefs(this)
        if (!prefs.contains("android_id")) {
            PresetManager.rotate(this, "ml")
        }
        refreshView()
    }
}

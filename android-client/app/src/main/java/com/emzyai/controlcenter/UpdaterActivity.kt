package com.emzyai.controlcenter

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class UpdaterActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20) }
        val urlEdit = EditText(this).apply { hint = "Server update endpoint (https://host/api/updates/latest)" }
        val btnCheck = Button(this).apply { text = "Check for updates" }
        val status = TextView(this).apply { text = "Status: idle" }

        btnCheck.setOnClickListener {
            val url = urlEdit.text.toString().trim()
            if (url.isEmpty()) { status.text = "Set update URL"; return@setOnClickListener }
            status.text = "Checking..."
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).enqueue(object: Callback {
                override fun onFailure(call: Call, e: IOException) { runOnUiThread { status.text = "Check failed: ${e.message}" } }
                override fun onResponse(call: Call, response: Response) {
                    val body = response.body()?.string() ?: ""
                    runOnUiThread {
                        status.text = "Response: ${response.code()}"
                        // if response contains { apk: url, bundle: url }
                        // simple heuristic: open in browser to download
                        try {
                            val api = com.google.gson.JsonParser.parseString(body).asJsonObject
                            if (api.has("apk")) {
                                val apkUrl = api.get("apk").asString
                                val i = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))
                                startActivity(i)
                            }
                        } catch (ex: Exception) { /* ignore */ }
                    }
                }
            })
        }

        layout.addView(urlEdit)
        layout.addView(btnCheck)
        layout.addView(status)
        setContentView(layout)
    }
}

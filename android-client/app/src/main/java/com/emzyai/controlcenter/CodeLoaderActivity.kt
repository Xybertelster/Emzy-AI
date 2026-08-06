package com.emzyai.controlcenter

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class CodeLoaderActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20) }
        val urlEdit = EditText(this).apply { hint = "URL for code bundle (raw JSON)" }
        val btnLoad = Button(this).apply { text = "Load Code" }
        val status = TextView(this).apply { text = "Status: idle" }

        btnLoad.setOnClickListener {
            val url = urlEdit.text.toString().trim()
            if (url.isEmpty()) { status.text = "Enter URL"; return@setOnClickListener }
            status.text = "Downloading..."
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).enqueue(object: Callback {
                override fun onFailure(call: Call, e: IOException) { runOnUiThread { status.text = "Download failed: ${e.message}" } }
                override fun onResponse(call: Call, response: Response) {
                    val body = response.body()?.string() ?: ""
                    runOnUiThread {
                        if (response.isSuccessful) {
                            // save to local bundle and load
                            openFileOutput("active_bundle.json", MODE_PRIVATE).use { it.write(body.toByteArray()) }
                            status.text = "Bundle loaded"
                        } else {
                            status.text = "Server error: ${response.code()}"
                        }
                    }
                }
            })
        }

        layout.addView(urlEdit)
        layout.addView(btnLoad)
        layout.addView(status)
        setContentView(layout)
    }
}

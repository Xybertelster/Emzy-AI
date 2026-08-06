package com.emzyai.controlcenter

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class BroadcastActivity : AppCompatActivity() {
    private lateinit var messageEdit: EditText
    private lateinit var sendButton: Button
    private lateinit var statusView: TextView
    private lateinit var targetBotsView: EditText
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20) }
        messageEdit = EditText(this).apply { hint = "Broadcast message"; minLines = 4 }
        targetBotsView = EditText(this).apply { hint = "Bot IDs (comma-separated) or leave empty for all" }
        sendButton = Button(this).apply { text = "Send Broadcast" }
        statusView = TextView(this).apply { text = "Status: idle" }

        layout.addView(messageEdit)
        layout.addView(targetBotsView)
        layout.addView(sendButton)
        layout.addView(statusView)

        setContentView(layout)

        sendButton.setOnClickListener { sendBroadcast() }
    }

    private fun sendBroadcast() {
        val prefs = getSharedPreferences("emzy_prefs", MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "") ?: ""
        if (endpoint.isBlank()) { statusView.text = "Set endpoint in main settings first"; return }
        val message = messageEdit.text.toString().trim()
        if (message.isEmpty()) { statusView.text = "Enter a message"; return }
        val bots = targetBotsView.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val channel = prefs.getString("channel_link", "https://whatsapp.com/channel/0029Vb7oP6vFCCoSftPqPG1n")

        val payload = HashMap<String, Any>()
        payload["message"] = message
        payload["bots"] = bots
        payload["channel"] = channel ?: ""

        val gson = com.google.gson.Gson()
        val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), gson.toJson(payload))
        val req = Request.Builder().url(endpoint + "/api/broadcast").post(body)
        val apiKey = prefs.getString("apikey", "")
        if (!apiKey.isNullOrEmpty()) req.addHeader("x-qroq-key", apiKey)
        val request = req.build()

        statusView.text = "Sending broadcast..."
        client.newCall(request).enqueue(object: Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { statusView.text = "Broadcast failed: ${e.message}" }
            }
            override fun onResponse(call: Call, response: Response) {
                val r = response.body()?.string() ?: "(no body)"
                runOnUiThread { statusView.text = "Broadcast response: ${response.code()} ${r.take(200)}" }
            }
        })
    }
}

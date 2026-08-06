package com.emzyai.controlcenter

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class AgentManagerActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,20,20,20) }
        val info = TextView(this).apply { text = "Agent Manager - 5 training agents available" }
        val agentIdEdit = EditText(this).apply { hint = "Agent ID (eg: agent-1)" }
        val cmdEdit = EditText(this).apply { hint = "Command or URL to train (paste link or code)" }
        val btnSend = Button(this).apply { text = "Send to Agent" }
        val status = TextView(this).apply { text = "Status: idle" }

        btnSend.setOnClickListener {
            val agentId = agentIdEdit.text.toString().trim()
            val payload = cmdEdit.text.toString().trim()
            if (agentId.isEmpty() || payload.isEmpty()) { status.text = "Provide agent id and payload"; return@setOnClickListener }
            // send to server agent endpoint
            val prefs = getSharedPreferences("emzy_prefs", MODE_PRIVATE)
            val endpoint = prefs.getString("endpoint", "")
            if (endpoint.isNullOrEmpty()) { status.text = "Set server endpoint in main settings"; return@setOnClickListener }
            val url = endpoint + "/api/agents/" + agentId + "/train"
            val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), "{\"payload\":\"" + payload.replace("\"","\\\"") + "\"}")
            val req = Request.Builder().url(url).post(body).build()
            status.text = "Sending..."
            client.newCall(req).enqueue(object: Callback {
                override fun onFailure(call: Call, e: IOException) { runOnUiThread { status.text = "Failed: ${e.message}" } }
                override fun onResponse(call: Call, response: Response) { runOnUiThread { status.text = "Sent: ${response.code()}" } }
            })
        }

        layout.addView(info)
        layout.addView(agentIdEdit)
        layout.addView(cmdEdit)
        layout.addView(btnSend)
        layout.addView(status)
        setContentView(layout)
    }
}

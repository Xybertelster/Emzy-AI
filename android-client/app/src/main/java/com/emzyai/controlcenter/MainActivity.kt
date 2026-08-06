package com.emzyai.controlcenter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.File
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var endpointEdit: EditText
    private lateinit var apiKeyEdit: EditText
    private lateinit var codeEdit: EditText
    private lateinit var statusView: TextView
    private val PREFS = "emzy_prefs"
    private val BUNDLE_FILE = "active_bundle.json"
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24,24,24,24)
        }

        val title = TextView(this).apply { text = "EMZY AI Control Center"; textSize = 20f }
        val subtitle = TextView(this).apply { text = "Creator: xybertelster"; textSize = 12f }
        layout.addView(title)
        layout.addView(subtitle)

        endpointEdit = EditText(this).apply { hint = "Host API endpoint (https://...)" }
        apiKeyEdit = EditText(this).apply { hint = "EMZY AI API Key (Qrow placeholder)" }
        codeEdit = EditText(this).apply { hint = "Paste code bundle (JSON or ZIP base64) here"; minLines = 12 }
        statusView = TextView(this).apply { text = "Status: idle" }

        val btnSave = Button(this).apply { text = "Save"; setOnClickListener { saveBundle() } }
        val btnLoad = Button(this).apply { text = "Load"; setOnClickListener { loadBundle() } }
        val btnExport = Button(this).apply { text = "Export"; setOnClickListener { exportBundle() } }
        val btnDeploy = Button(this).apply { text = "Deploy"; setOnClickListener { deployBundle() } }

        val activationInput = EditText(this).apply { hint = "Enter activation code" }
        val btnActivate = Button(this).apply { text = "Activate"; setOnClickListener { activateCode(activationInput.text.toString()) } }

        layout.addView(endpointEdit)
        layout.addView(apiKeyEdit)
        layout.addView(codeEdit)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(btnSave)
        row.addView(btnLoad)
        row.addView(btnExport)
        row.addView(btnDeploy)
        layout.addView(row)

        layout.addView(activationInput)
        layout.addView(btnActivate)
        layout.addView(statusView)

        setContentView(layout)

        restoreSettings()
        loadBundle()
    }

    private fun restoreSettings() {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        endpointEdit.setText(prefs.getString("endpoint", ""))
        apiKeyEdit.setText(prefs.getString("apikey", ""))
    }

    private fun saveSettings() {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        prefs.putString("endpoint", endpointEdit.text.toString())
        prefs.putString("apikey", apiKeyEdit.text.toString())
        prefs.apply()
    }

    private fun saveBundle() {
        try {
            val text = codeEdit.text.toString()
            openFileOutput(BUNDLE_FILE, Context.MODE_PRIVATE).use { it.write(text.toByteArray()) }
            saveSettings()
            statusView.text = "Status: bundle saved"
        } catch (e: Exception) {
            statusView.text = "Error saving bundle: ${e.message}"
        }
    }

    private fun loadBundle() {
        try {
            val f = File(filesDir, BUNDLE_FILE)
            if (f.exists()) {
                val text = f.readText()
                codeEdit.setText(text)
                statusView.text = "Status: bundle loaded"
            } else {
                statusView.text = "Status: no bundle present"
            }
        } catch (e: Exception) {
            statusView.text = "Error loading bundle: ${e.message}"
        }
    }

    private fun exportBundle() {
        try {
            val f = File(filesDir, BUNDLE_FILE)
            if (!f.exists()) { statusView.text = "No bundle to export"; return }
            val uri = Uri.fromFile(f)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
            }
            startActivity(Intent.createChooser(share, "Export bundle"))
        } catch (e: Exception) {
            statusView.text = "Error exporting: ${e.message}"
        }
    }

    private fun deployBundle() {
        val endpoint = endpointEdit.text.toString().trim()
        if (endpoint.isEmpty()) { statusView.text = "Set endpoint first"; return }
        val text = codeEdit.text.toString()
        if (text.isEmpty()) { statusView.text = "No bundle to deploy"; return }
        statusView.text = "Deploying..."
        val apikey = apiKeyEdit.text.toString()

        val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), text)
        val req = Request.Builder().url(endpoint).post(body)
        if (apikey.isNotEmpty()) req.addHeader("x-emzy-key", apikey)
        val request = req.build()
        client.newCall(request).enqueue(object: Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { statusView.text = "Deploy failed: ${e.message}" }
            }
            override fun onResponse(call: Call, response: Response) {
                val r = response.body()?.string() ?: "(no body)"
                runOnUiThread { statusView.text = "Deploy response: ${response.code()} ${r.take(200)}" }
            }
        })
    }

    private fun activateCode(code: String) {
        if (code.isEmpty()) { statusView.text = "Enter a code"; return }
        // For this scaffold activation is local only: store one used code in prefs
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val used = prefs.getStringSet("used_codes", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        if (used.contains(code)) { statusView.text = "Code already used on this device"; return }
        used.add(code)
        prefs.edit().putStringSet("used_codes", used).apply()
        statusView.text = "Activated with code: $code"
    }
}

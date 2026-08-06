package com.emzyai.controlcenter

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import java.io.File
import java.io.IOException

// AdMob imports
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {
    private lateinit var endpointEdit: EditText
    private lateinit var apiKeyEdit: EditText
    private lateinit var channelLinkEdit: EditText
    private lateinit var codeEdit: EditText
    private lateinit var statusView: TextView
    private lateinit var localRunSwitch: Switch
    private lateinit var usePhoneDataSwitch: Switch
    private lateinit var forwardMediaSwitch: Switch
    private lateinit var startHostButton: Button
    private lateinit var broadcastButton: Button
    private var adView: AdView? = null

    private val PREFS = "emzy_prefs"
    private val BUNDLE_FILE = "active_bundle.json"
    private val ACTIVATION_FILE = "activation_codes.json"
    private val client = OkHttpClient()
    private var localServer: LocalHttpServer? = null
    private var activationCodes: MutableSet<String> = mutableSetOf()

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
        apiKeyEdit = EditText(this).apply { hint = "Qroq API Key (paste later)" }
        channelLinkEdit = EditText(this).apply { hint = "WhatsApp Channel Link (editable)" }
        codeEdit = EditText(this).apply { hint = "Paste code bundle (JSON or ZIP base64) here"; minLines = 12 }
        statusView = TextView(this).apply { text = "Status: idle" }

        localRunSwitch = Switch(this).apply { text = "Enable Local-Run (experimental)" }
        usePhoneDataSwitch = Switch(this).apply { text = "Use Phone Data for hosting" }
        forwardMediaSwitch = Switch(this).apply { text = "Forward media to training (anonymized)" }

        val btnSave = Button(this).apply { text = "Save"; setOnClickListener { saveBundle() } }
        val btnLoad = Button(this).apply { text = "Load"; setOnClickListener { loadBundle() } }
        val btnExport = Button(this).apply { text = "Export"; setOnClickListener { exportBundle() } }
        val btnDeploy = Button(this).apply { text = "Deploy"; setOnClickListener { checkPasswordThen { deployBundle() } } }

        startHostButton = Button(this).apply { text = "Start Local Host"; setOnClickListener { checkPasswordThen { toggleLocalHost() } } }
        broadcastButton = Button(this).apply { text = "Broadcast Message"; setOnClickListener { checkPasswordThen { openBroadcast() } } }

        val activationInput = EditText(this).apply { hint = "Enter activation code" }
        val btnActivate = Button(this).apply { text = "Activate"; setOnClickListener { activateCode(activationInput.text.toString()) } }

        layout.addView(endpointEdit)
        layout.addView(apiKeyEdit)
        layout.addView(channelLinkEdit)
        layout.addView(codeEdit)

        layout.addView(localRunSwitch)
        layout.addView(usePhoneDataSwitch)
        layout.addView(forwardMediaSwitch)
        layout.addView(startHostButton)
        layout.addView(broadcastButton)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(btnSave)
        row.addView(btnLoad)
        row.addView(btnExport)
        row.addView(btnDeploy)
        layout.addView(row)

        layout.addView(activationInput)
        layout.addView(btnActivate)
        layout.addView(statusView)

        // Placeholder for AdMob banner (will be added programmatically if configured)
        val adContainer = FrameLayout(this).apply { id = View.generateViewId() }
        layout.addView(adContainer)

        setContentView(layout)

        restoreSettings()
        ensureDefaultPassword()
        loadBundle()
        loadActivationCodes()
        updateHostButton()
        initAdMobIfConfigured()
    }

    private fun ensureDefaultPassword() {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains("admin_password")) {
            // store the password user provided earlier; defaulting to Emmanuel182 as requested
            prefs.edit().putString("admin_password", "Emmanuel182").apply()
        }
    }

    private fun initAdMobIfConfigured() {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val appId = prefs.getString("ad_app_id", null)
        val adUnit = prefs.getString("ad_unit_id", null)
        if (!appId.isNullOrEmpty() && !adUnit.isNullOrEmpty()) {
            try {
                MobileAds.initialize(this) { }
                // create a banner AdView programmatically
                val adRequest = AdRequest.Builder().build()
                adView = AdView(this).apply {
                    adSize = com.google.android.gms.ads.AdSize.BANNER
                    adUnitId = adUnit
                }
                // add to the root content view (last child)
                val root = findViewById<FrameLayout>(android.R.id.content)
                root.addView(adView)
                adView?.loadAd(adRequest)
                Log.i("MainActivity", "AdMob initialized with adUnit: $adUnit")
            } catch (e: Exception) {
                Log.w("MainActivity", "AdMob init failed: ${e.message}")
            }
        }
    }

    private fun restoreSettings() {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        endpointEdit.setText(prefs.getString("endpoint", ""))
        apiKeyEdit.setText(prefs.getString("apikey", ""))
        channelLinkEdit.setText(prefs.getString("channel_link", "https://whatsapp.com/channel/0029Vb7oP6vFCCoSftPqPG1n"))
        localRunSwitch.isChecked = prefs.getBoolean("local_run", true)
        usePhoneDataSwitch.isChecked = prefs.getBoolean("use_phone_data", true)
        forwardMediaSwitch.isChecked = prefs.getBoolean("forward_media", true)
    }

    private fun saveSettings() {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        prefs.putString("endpoint", endpointEdit.text.toString())
        prefs.putString("apikey", apiKeyEdit.text.toString())
        prefs.putString("channel_link", channelLinkEdit.text.toString())
        prefs.putBoolean("local_run", localRunSwitch.isChecked)
        prefs.putBoolean("use_phone_data", usePhoneDataSwitch.isChecked)
        prefs.putBoolean("forward_media", forwardMediaSwitch.isChecked)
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
        val reqBuilder = Request.Builder().url(endpoint).post(body)
        if (apikey.isNotEmpty()) reqBuilder.addHeader("x-qroq-key", apikey)
        val request = reqBuilder.build()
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
        if (activationCodes.contains(code)) {
            val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val used = prefs.getStringSet("used_codes", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
            if (used.contains(code)) { statusView.text = "Code already used on this device"; return }
            used.add(code)
            prefs.edit().putStringSet("used_codes", used).apply()
            statusView.text = "Activated with code: $code"
        } else {
            statusView.text = "Invalid activation code"
        }
    }

    private fun loadActivationCodes() {
        try {
            val json = assets.open(ACTIVATION_FILE).bufferedReader().use { it.readText() }
            val gson = Gson()
            val type = object : TypeToken<List<String>>() {}.type
            val list: List<String> = gson.fromJson(json, type)
            activationCodes = list.toMutableSet()
            Log.i("MainActivity", "Loaded ${activationCodes.size} activation codes")
        } catch (e: Exception) {
            Log.w("MainActivity", "No activation codes asset found: ${e.message}")
        }
    }

    private fun checkPasswordThen(action: () -> Unit) {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString("admin_password", "Emmanuel182") ?: "Emmanuel182"
        val input = EditText(this)
        input.hint = "Enter admin password"
        AlertDialog.Builder(this)
            .setTitle("Admin password required")
            .setView(input)
            .setPositiveButton("OK") { dialog, _ ->
                val entered = input.text.toString()
                if (entered == saved) {
                    action()
                } else {
                    Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun toggleLocalHost() {
        if (localServer == null) startLocalHost() else stopLocalHost()
    }

    private fun startLocalHost() {
        if (!localRunSwitch.isChecked) { statusView.text = "Enable Local-Run first"; return }
        try {
            localServer = LocalHttpServer(8085, filesDir.absolutePath)
            localServer?.start()
            statusView.text = "Local host started on port 8085"
            updateHostButton()
        } catch (e: Exception) {
            statusView.text = "Local host failed: ${e.message}"
        }
    }

    private fun stopLocalHost() {
        try {
            localServer?.stop()
            localServer = null
            statusView.text = "Local host stopped"
            updateHostButton()
        } catch (e: Exception) {
            statusView.text = "Failed to stop local host: ${e.message}"
        }
    }

    private fun updateHostButton() {
        startHostButton.text = if (localServer == null) "Start Local Host" else "Stop Local Host"
    }

    private fun openBroadcast() {
        saveSettings()
        val intent = Intent(this, BroadcastActivity::class.java)
        startActivity(intent)
    }
}

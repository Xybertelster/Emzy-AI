package com.emzyai.controlcenter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    private val SPLASH_MS = 2500L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this)
        tv.textSize = 18f
        tv.text = "Made by Emzy\nFollow: https://whatsapp.com/channel/0029Vb7oP6vFCCoSftPqPG1n\nSupport: +254108936602"
        tv.setPadding(40,40,40,40)
        tv.setOnClickListener {
            // open channel link
            val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://whatsapp.com/channel/0029Vb7oP6vFCCoSftPqPG1n"))
            startActivity(i)
        }
        setContentView(tv)

        Handler(mainLooper).postDelayed({
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
            finish()
        }, SPLASH_MS)
    }
}

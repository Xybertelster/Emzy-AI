// Simple command registry activity (list view) that loads commands_seed.json from assets
package com.emzyai.controlcenter

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader

class CommandRegistryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val listView = ListView(this)
        setContentView(listView)

        val input = assets.open("commands_seed.json")
        val reader = InputStreamReader(input)
        val gson = Gson()
        val type = object : TypeToken<List<Command>>() {}.type
        val commands: List<Command> = gson.fromJson(reader, type)

        val names = commands.map { "${it.name} - ${it.description}" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        listView.adapter = adapter
    }
}

data class Command(val id: String, val name: String, val description: String, val enabled: Boolean)

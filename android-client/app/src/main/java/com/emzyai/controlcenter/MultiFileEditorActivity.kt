package com.emzyai.controlcenter

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import java.io.File

class MultiFileEditorActivity : AppCompatActivity() {
    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager
    private lateinit var adapter: EditorPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_multifile_editor)

        tabLayout = findViewById(R.id.tabLayout)
        viewPager = findViewById(R.id.viewPager)

        adapter = EditorPagerAdapter()
        viewPager.adapter = adapter
        tabLayout.setupWithViewPager(viewPager)

        // Load existing bundle files from storage
        val dir = File(filesDir, "bundles")
        if (!dir.exists()) dir.mkdirs()
        val files = dir.listFiles() ?: arrayOf()
        if (files.isEmpty()) {
            // create a default file
            val f = File(dir, "main.js")
            if (!f.exists()) f.writeText("// EMZY bundle main.js\nfunction handle(ctx) { return { reply: 'Hello from main' } }")
            addEditorTab("main.js", f.readText())
        } else {
            files.forEach { addEditorTab(it.name, it.readText()) }
        }

        findViewById<Button>(R.id.btnAddFile).setOnClickListener { onAddFile() }
        findViewById<Button>(R.id.btnSaveAll).setOnClickListener { onSaveAll() }
        findViewById<Button>(R.id.btnSnapshots).setOnClickListener { onSnapshots() }
    }

    private fun addEditorTab(filename: String, content: String) {
        adapter.addPage(filename, content)
        adapter.notifyDataSetChanged()
        tabLayout.getTabAt(adapter.count - 1)?.select()
    }

    private fun onAddFile() {
        val name = "file_${System.currentTimeMillis()}.js"
        addEditorTab(name, "// new file")
    }

    private fun onSaveAll() {
        val dir = File(filesDir, "bundles")
        if (!dir.exists()) dir.mkdirs()
        for (i in 0 until adapter.count) {
            val filename = adapter.getTitle(i)
            val content = adapter.getContent(i)
            File(dir, filename).writeText(content)
        }
        Toast.makeText(this, "Saved ${adapter.count} files", Toast.LENGTH_SHORT).show()
    }

    private fun onSnapshots() {
        SnapshotManager.saveSnapshot(filesDir, "latest_bundle")
        Toast.makeText(this, "Snapshot saved", Toast.LENGTH_SHORT).show()
    }

    inner class EditorPagerAdapter : PagerAdapter() {
        private val titles = mutableListOf<String>()
        private val contents = mutableListOf<String>()

        fun addPage(title: String, content: String) {
            titles.add(title)
            contents.add(content)
        }

        override fun instantiateItem(container: android.view.ViewGroup, position: Int): Any {
            val layout = layoutInflater.inflate(R.layout.editor_page, container, false)
            val titleView = layout.findViewById<TextView>(R.id.editorTitle)
            val edit = layout.findViewById<EditText>(R.id.editorContent)
            titleView.text = titles[position]
            edit.setText(contents[position])
            container.addView(layout)
            return layout
        }

        override fun destroyItem(container: android.view.ViewGroup, position: Int, `object`: Any) {
            container.removeView(`object` as View)
        }

        override fun isViewFromObject(view: View, `object`: Any): Boolean = view === `object`

        override fun getCount(): Int = titles.size
        override fun getPageTitle(position: Int): CharSequence = titles[position]

        fun getTitle(index: Int) = titles[index]
        fun getContent(index: Int): String {
            // find view and return content if present; fallback to stored list
            val vp = findViewById<ViewPager>(R.id.viewPager)
            val page = vp.getChildAt(index)
            val edit = page?.findViewById<EditText>(R.id.editorContent)
            return edit?.text?.toString() ?: contents[index]
        }
    }
}

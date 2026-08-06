package com.emzyai.controlcenter

import android.content.Context
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object SnapshotManager {
    fun saveSnapshot(filesDir: File, snapshotName: String) {
        val bundlesDir = File(filesDir, "bundles")
        if (!bundlesDir.exists()) return
        val snapshotDir = File(filesDir, "snapshots")
        if (!snapshotDir.exists()) snapshotDir.mkdirs()
        val out = File(snapshotDir, "$snapshotName.zip")
        ZipOutputStream(out.outputStream()).use { zos ->
            bundlesDir.listFiles()?.forEach { f ->
                zos.putNextEntry(ZipEntry(f.name))
                zos.write(f.readBytes())
                zos.closeEntry()
            }
        }
    }

    fun listSnapshots(filesDir: File): List<File> {
        val snapshotDir = File(filesDir, "snapshots")
        if (!snapshotDir.exists()) return emptyList()
        return snapshotDir.listFiles()?.toList() ?: emptyList()
    }

    fun restoreSnapshot(filesDir: File, snapshotFile: File) {
        // For brevity: just copy snapshot zip to bundles/restored.zip (detailed extract omitted)
        val target = File(filesDir, "restored_from_snapshot.zip")
        snapshotFile.copyTo(target, overwrite = true)
    }
}

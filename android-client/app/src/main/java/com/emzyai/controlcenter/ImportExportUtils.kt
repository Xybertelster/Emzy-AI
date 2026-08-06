package com.emzyai.controlcenter

import android.content.Context
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

object ImportExportUtils {
    fun importZip(context: Context, zipFile: File) {
        val bundlesDir = File(context.filesDir, "bundles")
        if (!bundlesDir.exists()) bundlesDir.mkdirs()
        ZipInputStream(zipFile.inputStream()).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                val outFile = File(bundlesDir, entry.name)
                outFile.outputStream().use { os ->
                    zis.copyTo(os)
                }
                entry = zis.nextEntry
            }
        }
    }

    fun exportZip(context: Context, outZip: File) {
        // implemented in SnapshotManager.saveSnapshot, reused
        SnapshotManager.saveSnapshot(context.filesDir, outZip.nameWithoutExtension)
    }
}

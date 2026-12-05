package com.gdgocwidyatama.sukiwalls.data.cache

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.data.remote.WallpaperJson
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

interface WallpaperCatalogCache {
    fun read(): List<Wallpaper>?
    fun write(items: List<Wallpaper>)
}

class FileWallpaperCatalogCache(private val file: File) : WallpaperCatalogCache {
    override fun read(): List<Wallpaper>? =
        if (file.exists()) WallpaperJson.decode(file.readText(Charsets.UTF_8)).items else null

    /** Finish the complete new file before replacing the previous good catalog. */
    override fun write(items: List<Wallpaper>) {
        val parent = file.absoluteFile.parentFile!!
        if (!parent.isDirectory && !parent.mkdirs()) throw IOException("Cannot create wallpaper cache directory")
        val temporary = File(parent, "${file.name}.tmp")
        try {
            FileOutputStream(temporary).use { stream ->
                stream.write(WallpaperJson.encode(items).toByteArray(Charsets.UTF_8))
                stream.fd.sync()
            }
            try {
                Files.move(temporary.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temporary.toPath(), file.toPath(), REPLACE_EXISTING)
            }
        } finally {
            if (temporary.isFile) temporary.delete()
        }
    }
}

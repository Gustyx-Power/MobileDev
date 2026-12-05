package com.gdgocwidyatama.sukiwalls.data.remote

import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import java.io.IOException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class WallpaperPage(val items: List<Wallpaper>, val nextCursor: String?)

class WallpaperPayloadException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** The service and on-disk cache share the same envelope; metadata is optional. */
object WallpaperJson {
    fun decode(text: String): WallpaperPage {
        try {
            val root = JSONObject(text)
            val records = root.getJSONArray("items")
            val items = buildList {
                for (index in 0 until records.length()) {
                    val record = records.optJSONObject(index) ?: continue
                    val id = record.text("id") ?: continue
                    val title = record.text("title") ?: continue
                    val image = record.image("imageUrl") ?: continue
                    val category = record.text("category") ?: "General"
                    add(Wallpaper(
                        id = id,
                        title = title,
                        author = record.text("author") ?: "GDGoC Community",
                        category = category,
                        imageUrl = image,
                        thumbUrl = record.image("thumbUrl") ?: image,
                        downloadUrl = record.image("downloadUrl") ?: image,
                        tags = listOf(category),
                    ))
                }
            }
            if (records.length() > 0 && items.isEmpty()) {
                throw WallpaperPayloadException("The wallpaper response contains no usable records")
            }
            if (!root.isNull("nextCursor") && root.opt("nextCursor") !is String) {
                throw WallpaperPayloadException("Invalid wallpaper pagination cursor")
            }
            return WallpaperPage(items.distinctBy { it.id }, root.text("nextCursor"))
        } catch (failure: JSONException) {
            throw WallpaperPayloadException("Invalid wallpaper response", failure)
        }
    }

    fun encode(items: List<Wallpaper>): String = JSONObject()
        .put("items", JSONArray().apply {
            items.forEach { wallpaper ->
                put(JSONObject()
                    .put("id", wallpaper.id)
                    .put("title", wallpaper.title)
                    .put("author", wallpaper.author)
                    .put("category", wallpaper.category)
                    .put("imageUrl", wallpaper.imageUrl)
                    .put("thumbUrl", wallpaper.thumbUrl)
                    .put("downloadUrl", wallpaper.downloadUrl))
            }
        })
        .toString()

    private fun JSONObject.text(key: String): String? =
        (opt(key) as? String)?.trim()?.takeIf { it.isNotEmpty() }

    private fun JSONObject.image(key: String): String? =
        text(key)?.takeIf { it.toHttpUrlOrNull()?.isHttps == true }
}

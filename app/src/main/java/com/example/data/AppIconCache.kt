package com.example.data

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppIconCache(private val context: Context) {
    private val cache = object : LruCache<String, ImageBitmap>(240) {}

    fun getCached(componentKey: String): ImageBitmap? = cache.get(componentKey)

    suspend fun loadIcon(packageName: String, activityName: String): ImageBitmap? {
        val key = "$packageName/$activityName"
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            loadSync(packageName, activityName)
        }
    }

    suspend fun prewarmIcons(apps: List<AppItem>, limit: Int = 36) = withContext(Dispatchers.IO) {
        coroutineScope {
            apps.take(limit).forEach { app ->
                if (cache.get(app.componentKey) == null) {
                    launch {
                        loadSync(app.packageName, app.activityName)
                    }
                }
            }
        }
    }

    private fun loadSync(packageName: String, activityName: String): ImageBitmap? {
        val key = "$packageName/$activityName"
        cache.get(key)?.let { return it }
        return try {
            val pm = context.packageManager
            val drawable: Drawable = try {
                pm.getActivityIcon(ComponentName(packageName, activityName))
            } catch (_: Exception) {
                pm.getApplicationIcon(packageName)
            }
            val bitmap = drawableToBitmap(drawable, sizePx = 144)
            val imageBitmap = bitmap.asImageBitmap()
            cache.put(key, imageBitmap)
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    fun evictPackage(packageName: String) {
        val snapshotKeys = cache.snapshot().keys.filter { it.startsWith("$packageName/") }
        snapshotKeys.forEach { cache.remove(it) }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            if (bmp.width in (sizePx - 32)..(sizePx + 64) && bmp.height in (sizePx - 32)..(sizePx + 64)) {
                return bmp
            }
            return Bitmap.createScaledBitmap(bmp, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}

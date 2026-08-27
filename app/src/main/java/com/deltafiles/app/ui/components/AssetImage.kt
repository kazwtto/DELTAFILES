package com.deltafiles.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Movie
import android.graphics.Paint
import android.os.SystemClock
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.deltafiles.app.ui.settings.LocalAnimationsEnabled
import kotlinx.coroutines.delay
import kotlin.math.min

private object BitmapAssetCache : LruCache<String, Bitmap>(16 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int =
        (value.allocationByteCount / 1024).coerceAtLeast(1)
}

@Composable
fun AssetImage(
    path: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    grayscale: Boolean = false,
    alpha: Float = 1f
) {
    if (path == null) return
    val context = LocalContext.current
    val bitmap = remember(path) {
        BitmapAssetCache.get(path) ?: decodeAssetBitmap(context, path)
            ?.also { BitmapAssetCache.put(path, it) }
    }
    val colorFilter = remember(grayscale) {
        if (grayscale) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    }
    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            alpha = alpha,
            colorFilter = colorFilter,
            filterQuality = FilterQuality.None
        )
    }
}


private fun decodeAssetBitmap(context: android.content.Context, path: String): Bitmap? = runCatching {
    if (path.endsWith(".gif", ignoreCase = true)) {
        val movie = context.assets.open(path).use { Movie.decodeStream(it) } ?: return@runCatching null
        if (movie.width() <= 0 || movie.height() <= 0) return@runCatching null
        Bitmap.createBitmap(movie.width(), movie.height(), Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = AndroidCanvas(bitmap)
            val paint = Paint().apply { isFilterBitmap = false; isAntiAlias = false }
            movie.setTime(0)
            movie.draw(canvas, 0f, 0f, paint)
        }
    } else {
        context.assets.open(path).use { BitmapFactory.decodeStream(it) }
    }
}.getOrNull()

@Composable
fun AnimatedAssetImage(
    path: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    if (path == null) return
    val animationsEnabled = LocalAnimationsEnabled.current
    if (!path.endsWith(".gif", ignoreCase = true) || !animationsEnabled) {
        AssetImage(path, contentDescription, modifier)
        return
    }

    val context = LocalContext.current
    val movie = remember(path) {
        runCatching { context.assets.open(path).use { Movie.decodeStream(it) } }.getOrNull()
    }
    if (movie == null || movie.width() <= 0 || movie.height() <= 0) {
        AssetImage(path, contentDescription, modifier)
        return
    }

    var frameTime by remember(movie) { mutableStateOf(SystemClock.uptimeMillis()) }
    LaunchedEffect(movie) {
        while (true) {
            frameTime = SystemClock.uptimeMillis()
            delay(83L)
        }
    }
    val paint = remember { Paint().apply { isFilterBitmap = false; isAntiAlias = false } }

    Canvas(modifier = modifier) {
        val duration = movie.duration().takeIf { it > 0 } ?: 1000
        movie.setTime((frameTime % duration).toInt())
        val scale = min(size.width / movie.width().toFloat(), size.height / movie.height().toFloat())
        val drawWidth = movie.width() * scale
        val drawHeight = movie.height() * scale
        val topLeft = Offset((size.width - drawWidth) / 2f, (size.height - drawHeight) / 2f)
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            native.save()
            native.translate(topLeft.x, topLeft.y)
            native.scale(scale, scale)
            movie.draw(native, 0f, 0f, paint)
            native.restore()
        }
    }
}

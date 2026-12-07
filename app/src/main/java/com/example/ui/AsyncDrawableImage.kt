package com.example.ui

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object AsyncDrawableCache {
  private val cache = LruCache<String, ImageBitmap>(12)

  fun get(key: String): ImageBitmap? = synchronized(cache) { cache.get(key) }

  fun put(key: String, bitmap: ImageBitmap) {
    synchronized(cache) {
      cache.put(key, bitmap)
    }
  }
}

private fun decodeSampledDrawable(
  resources: Resources,
  @DrawableRes resId: Int,
  maxDimPx: Int,
): ImageBitmap? {
  return try {
    val bounds = BitmapFactory.Options().apply {
      inJustDecodeBounds = true
    }
    BitmapFactory.decodeResource(resources, resId, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
      return null
    }
    var sampleSize = 1
    val target = maxDimPx.coerceAtLeast(64)
    while (
      (bounds.outWidth / (sampleSize * 2)) >= target ||
      (bounds.outHeight / (sampleSize * 2)) >= target
    ) {
      sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply {
      inSampleSize = sampleSize
      inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
    }
    BitmapFactory.decodeResource(resources, resId, decodeOpts)?.asImageBitmap()
  } catch (_: OutOfMemoryError) {
    null
  } catch (_: Throwable) {
    null
  }
}

@Composable
fun rememberAsyncDrawableBitmap(
  @DrawableRes resId: Int,
  maxDimPx: Int = 720,
): ImageBitmap? {
  val context = LocalContext.current
  val resources = context.resources
  val cacheKey = "${resId}_$maxDimPx"
  val cached = AsyncDrawableCache.get(cacheKey)
  val bitmap by produceState<ImageBitmap?>(
    initialValue = cached,
    key1 = cacheKey,
  ) {
    if (value != null) return@produceState
    val decoded = withContext(Dispatchers.IO) {
      AsyncDrawableCache.get(cacheKey) ?: decodeSampledDrawable(resources, resId, maxDimPx)?.also {
        AsyncDrawableCache.put(cacheKey, it)
      }
    }
    if (decoded != null) {
      value = decoded
    }
  }
  return bitmap
}

@Composable
fun AsyncDrawableImage(
  @DrawableRes resId: Int,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  maxDimPx: Int = 720,
) {
  val bitmap = rememberAsyncDrawableBitmap(resId = resId, maxDimPx = maxDimPx)
  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = contentDescription,
      contentScale = contentScale,
      modifier = modifier,
    )
  } else {
    Spacer(modifier = modifier)
  }
}

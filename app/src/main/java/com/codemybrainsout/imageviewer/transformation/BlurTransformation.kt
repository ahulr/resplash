package com.codemybrainsout.imageviewer.transformation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.renderscript.RSRuntimeException

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import com.codemybrainsout.imageviewer.utility.ImageUtils

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * Created by ahulr on 10-06-2017.
 *
 *
 * Updated for Glide 4: extends [BitmapTransformation] instead of the removed
 * Glide 3 `com.bumptech.glide.load.Transformation` API.
 */
class BlurTransformation(
    context: Context,
    private val radius: Int = MAX_RADIUS,
    private val sampling: Int = DEFAULT_DOWN_SAMPLING
) : BitmapTransformation() {

    private val appContext: Context = context.applicationContext

    override fun transform(pool: BitmapPool, toTransform: Bitmap, outWidth: Int, outHeight: Int): Bitmap {
        val scaledWidth = toTransform.width / sampling
        val scaledHeight = toTransform.height / sampling

        var bitmap = pool.get(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)

        val canvas = Canvas(bitmap)
        canvas.scale(1 / sampling.toFloat(), 1 / sampling.toFloat())
        val paint = Paint().apply { flags = Paint.FILTER_BITMAP_FLAG }
        canvas.drawBitmap(toTransform, 0f, 0f, paint)

        try {
            bitmap = ImageUtils.blur(appContext, bitmap, radius) ?: bitmap
        } catch (e: RSRuntimeException) {
            e.printStackTrace()
        }

        return bitmap
    }

    override fun equals(o: Any?): Boolean =
        o is BlurTransformation && o.radius == radius && o.sampling == sampling

    override fun hashCode(): Int = (ID + "(" + radius + "," + sampling + ")").hashCode()

    override fun updateDiskCacheKey(messageDigest: java.security.MessageDigest) {
        messageDigest.update((ID + "(" + radius + "," + sampling + ")").toByteArray(CHARSET))
    }

    companion object {
        private val CHARSET = StandardCharsets.UTF_8
        private const val ID = "com.codemybrainsout.imageviewer.transformation.BlurTransformation"
        private const val MAX_RADIUS = 25
        private const val DEFAULT_DOWN_SAMPLING = 1
    }
}
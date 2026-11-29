package com.muscleplay.app.feature.diet.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import android.graphics.Matrix
import kotlin.math.roundToInt

object GalleryImageDecoder {

    private const val MAX_IMAGE_SIZE = 1280

    fun decode(
        context: Context,
        uri: Uri
    ): Bitmap {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decodeModern(context, uri)
        } else {
            decodeLegacy(context, uri)
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.P)
    private fun decodeModern(
        context: Context,
        uri: Uri
    ): Bitmap {

        val source = ImageDecoder.createSource(
            context.contentResolver,
            uri
        )

        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->

            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE

            val width = info.size.width
            val height = info.size.height

            val scale = minOf(
                1f,
                MAX_IMAGE_SIZE.toFloat() / maxOf(width, height)
            )

            decoder.setTargetSize(
                (width * scale).roundToInt().coerceAtLeast(1),
                (height * scale).roundToInt().coerceAtLeast(1)
            )
        }.let { bitmap ->

            if (bitmap.config == Bitmap.Config.ARGB_8888) {
                bitmap
            } else {
                try {
                    bitmap.copy(Bitmap.Config.ARGB_8888, false)
                        ?: error("Unable to convert image")
                } finally {
                    bitmap.recycle()
                }
            }
        }
    }

    private fun decodeLegacy(
        context: Context,
        uri: Uri
    ): Bitmap {

        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Invalid image dimensions"
        }

        var sampleSize = 1

        while (
            maxOf(bounds.outWidth, bounds.outHeight) /
            sampleSize > MAX_IMAGE_SIZE
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("Unable to decode selected image")

        return try {
            val orientation = resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val matrix = Matrix()

            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                    matrix.setScale(-1f, 1f)

                ExifInterface.ORIENTATION_ROTATE_180 ->
                    matrix.setRotate(180f)

                ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                    matrix.setScale(1f, -1f)

                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.setRotate(90f)
                    matrix.postScale(-1f, 1f)
                }

                ExifInterface.ORIENTATION_ROTATE_90 ->
                    matrix.setRotate(90f)

                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.setRotate(-90f)
                    matrix.postScale(-1f, 1f)
                }

                ExifInterface.ORIENTATION_ROTATE_270 ->
                    matrix.setRotate(-90f)
            }

            if (matrix.isIdentity) {
                bitmap
            } else {
                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                ).also {
                    if (it !== bitmap) bitmap.recycle()
                }
            }

        } catch (e: Exception) {
            bitmap.recycle()
            throw e
        }
    }
}
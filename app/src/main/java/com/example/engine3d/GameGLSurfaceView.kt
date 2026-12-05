package com.example.engine3d

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.PixelCopy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

class GameGLSurfaceView(
    context: Context,
    val renderer: GameRenderer
) : GLSurfaceView(context) {
    init {
        setEGLContextClientVersion(3)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun capturePhotoToGallery(onResult: (Boolean, String) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || width <= 0 || height <= 0) {
            onResult(false, "Perangkat tidak mendukung tangkapan frame.")
            return
        }
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        PixelCopy.request(
            this,
            bmp,
            { copyResult ->
                if (copyResult == PixelCopy.SUCCESS) {
                    val saved = saveBitmapToMediaStore(context, bmp)
                    bmp.recycle()
                    if (saved) onResult(true, "Foto sinematik tersimpan di Galeri (Pictures/DragDriveCity)!")
                    else onResult(false, "Gagal menyimpan foto ke Galeri.")
                } else {
                    bmp.recycle()
                    onResult(false, "Gagal menangkap layar 3D.")
                }
            },
            Handler(Looper.getMainLooper())
        )
    }

    private fun saveBitmapToMediaStore(context: Context, bitmap: Bitmap): Boolean {
        return try {
            val filename = "DragDrive_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DragDriveCity")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun Game3DViewport(
    surfaceView: GameGLSurfaceView,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { surfaceView },
        modifier = modifier
    )
}

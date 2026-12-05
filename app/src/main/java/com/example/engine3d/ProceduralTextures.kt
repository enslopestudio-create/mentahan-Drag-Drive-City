package com.example.engine3d

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.opengl.GLES30
import android.opengl.GLUtils
import kotlin.random.Random

class ProceduralTextures {
    var asphaltTex = 0
    var grassTex = 0
    var dirtTex = 0
    var sandTex = 0
    var waterTex = 0
    var buildingTex = 0
    var warungTex = 0
    var houseTex = 0
    var palmBarkTex = 0
    var palmLeafTex = 0
    var dragStripTex = 0
    var sidewalkTex = 0

    fun initAll() {
        asphaltTex = uploadBitmap(makeAsphaltBitmap(isDragStrip = false))
        dragStripTex = uploadBitmap(makeAsphaltBitmap(isDragStrip = true))
        sidewalkTex = uploadBitmap(makeSidewalkBitmap())
        grassTex = uploadBitmap(makeGrassBitmap())
        dirtTex = uploadBitmap(makeDirtBitmap())
        sandTex = uploadBitmap(makeSandBitmap())
        waterTex = uploadBitmap(makeWaterBitmap())
        buildingTex = uploadBitmap(makeBuildingBitmap())
        warungTex = uploadBitmap(makeWarungBitmap())
        houseTex = uploadBitmap(makeHouseBitmap())
        palmBarkTex = uploadBitmap(makePalmBarkBitmap())
        palmLeafTex = uploadBitmap(makePalmLeafBitmap())
    }

    private fun uploadBitmap(bmp: Bitmap): Int {
        val ids = IntArray(1)
        GLES30.glGenTextures(1, ids, 0)
        val id = ids[0]
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_REPEAT)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_REPEAT)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bmp, 0)
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        bmp.recycle()
        return id
    }

    private fun makeAsphaltBitmap(isDragStrip: Boolean): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(38, 42, 49))
        val p = Paint()
        val rnd = Random(42)
        for (i in 0 until 3200) {
            val v = rnd.nextInt(28, 62)
            p.color = Color.rgb(v, v + 2, v + 5)
            val rx = rnd.nextInt(size).toFloat()
            val ry = rnd.nextInt(size).toFloat()
            c.drawRect(rx, ry, rx + 2.5f, ry + 2.5f, p)
        }
        // Subtle worn tire tracks along both lanes
        p.color = Color.argb(48, 18, 20, 24)
        c.drawRect(48f, 0f, 92f, size.toFloat(), p)
        c.drawRect(164f, 0f, 208f, size.toFloat(), p)

        // Outer road shoulder edge lines (crisp Indonesian road yellow-white markings)
        p.color = Color.rgb(245, 196, 42)
        c.drawRect(6f, 0f, 15f, size.toFloat(), p)
        c.drawRect(size - 15f, 0f, size - 6f, size.toFloat(), p)

        // Center dashed line along V axis
        p.color = if (isDragStrip) Color.rgb(0, 229, 255) else Color.rgb(245, 248, 252)
        c.drawRect(size / 2f - 5f, 14f, size / 2f + 5f, 112f, p)
        c.drawRect(size / 2f - 5f, 144f, size / 2f + 5f, 242f, p)
        if (isDragStrip) {
            p.color = Color.argb(110, 12, 14, 18)
            c.drawRect(36f, 0f, 98f, size.toFloat(), p)
            c.drawRect(158f, 0f, 220f, size.toFloat(), p)
        }
        return bmp
    }

    private fun makeSidewalkBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(156, 162, 170))
        val p = Paint()
        p.color = Color.rgb(122, 128, 136)
        for (i in 0 until size step 32) {
            c.drawRect(i.toFloat(), 0f, i + 3f, size.toFloat(), p)
            c.drawRect(0f, i.toFloat(), size.toFloat(), i + 3f, p)
        }
        return bmp
    }

    private fun makeGrassBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(54, 122, 58))
        val p = Paint()
        val rnd = Random(11)
        for (i in 0 until 1800) {
            p.color = Color.rgb(rnd.nextInt(36, 78), rnd.nextInt(100, 152), rnd.nextInt(38, 72))
            val x = rnd.nextInt(size).toFloat()
            val y = rnd.nextInt(size).toFloat()
            c.drawRect(x, y, x + 5f, y + 5f, p)
        }
        return bmp
    }

    private fun makeDirtBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(112, 82, 54))
        val p = Paint()
        val rnd = Random(77)
        for (i in 0 until 1600) {
            val r = rnd.nextInt(88, 138)
            p.color = Color.rgb(r, (r * 0.72f).toInt(), (r * 0.48f).toInt())
            val x = rnd.nextInt(size).toFloat()
            val y = rnd.nextInt(size).toFloat()
            c.drawCircle(x, y, rnd.nextInt(2, 6).toFloat(), p)
        }
        return bmp
    }

    private fun makeSandBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(218, 198, 148))
        val p = Paint()
        val rnd = Random(9)
        for (i in 0 until 600) {
            p.color = Color.rgb(rnd.nextInt(196, 232), rnd.nextInt(178, 212), rnd.nextInt(128, 165))
            val x = rnd.nextInt(size).toFloat()
            val y = rnd.nextInt(size).toFloat()
            c.drawRect(x, y, x + 3f, y + 3f, p)
        }
        return bmp
    }

    private fun makeWaterBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(16, 102, 158))
        val p = Paint()
        val rnd = Random(5)
        for (i in 0 until 90) {
            p.color = Color.argb(65, 135, 225, 255)
            val x = rnd.nextInt(size).toFloat()
            val y = rnd.nextInt(size).toFloat()
            c.drawRect(x, y, x + rnd.nextInt(18, 52), y + 4f, p)
        }
        return bmp
    }

    private fun makeBuildingBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(198, 206, 218))
        val p = Paint()
        // Concrete floor bands
        p.color = Color.rgb(142, 154, 170)
        for (row in 0 until 4) {
            c.drawRect(0f, row * 64f, size.toFloat(), row * 64f + 8f, p)
        }
        // Glass windows
        for (row in 0 until 4) {
            for (col in 0 until 4) {
                p.color = if ((row + col) % 3 == 0) Color.rgb(255, 230, 145) else Color.rgb(44, 78, 114)
                val x = col * 64f + 12f
                val y = row * 64f + 16f
                c.drawRect(x, y, x + 40f, y + 38f, p)
            }
        }
        return bmp
    }

    private fun makeWarungBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(235, 218, 184))
        val p = Paint()
        // Indonesian Warung green/yellow banner stripe
        p.color = Color.rgb(16, 155, 92)
        c.drawRect(0f, 18f, size.toFloat(), 74f, p)
        p.color = Color.rgb(255, 195, 20)
        c.drawRect(0f, 74f, size.toFloat(), 90f, p)
        // Serving counter window
        p.color = Color.rgb(72, 46, 26)
        c.drawRect(28f, 112f, size - 28f, 200f, p)
        p.color = Color.rgb(255, 210, 120)
        c.drawRect(38f, 122f, size - 38f, 178f, p)
        return bmp
    }

    private fun makeHouseBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(240, 232, 214))
        val p = Paint()
        // Wood plinth
        p.color = Color.rgb(118, 82, 54)
        c.drawRect(0f, 210f, size.toFloat(), size.toFloat(), p)
        // Door & windows
        p.color = Color.rgb(92, 58, 36)
        c.drawRect(98f, 110f, 158f, 256f, p)
        p.color = Color.rgb(72, 134, 178)
        c.drawRect(24f, 96f, 76f, 160f, p)
        c.drawRect(180f, 96f, 232f, 160f, p)
        return bmp
    }

    private fun makePalmBarkBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(112, 84, 58))
        val p = Paint()
        for (y in 0 until size step 14) {
            p.color = Color.rgb(78, 56, 38)
            c.drawRect(0f, y.toFloat(), size.toFloat(), (y + 5).toFloat(), p)
        }
        return bmp
    }

    private fun makePalmLeafBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(34, 138, 56))
        val p = Paint()
        p.color = Color.rgb(66, 176, 78)
        for (i in 0 until size step 12) {
            c.drawLine(0f, i.toFloat(), size.toFloat(), (i + 16).toFloat(), p)
        }
        return bmp
    }
}

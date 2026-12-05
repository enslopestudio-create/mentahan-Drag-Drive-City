package com.example.engine3d

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GlMesh(vertices: FloatArray) {
    private val vertexCount = vertices.size / 8
    private var vboId = 0

    init {
        val buf: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        buf.position(0)

        val vbos = IntArray(1)
        GLES30.glGenBuffers(1, vbos, 0)
        vboId = vbos[0]
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboId)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, vertices.size * 4, buf, GLES30.GL_STATIC_DRAW)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    fun draw() {
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboId)
        val stride = 8 * 4
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, stride, 6 * 4)

        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertexCount)

        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
        GLES30.glDisableVertexAttribArray(2)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }
}

object MeshBuilder {

    // Unit box from -0.5..0.5 in X/Z, 0..1 in Y (bottom-pivoted for easy building/props placement!)
    fun createUnitBox(uvRepeat: Float = 1f): GlMesh {
        val u = uvRepeat
        val data = floatArrayOf(
            // Front (+Z)
            -0.5f, 0f, 0.5f, 0f, 0f, 1f, 0f, u,
            0.5f, 0f, 0.5f, 0f, 0f, 1f, u, u,
            0.5f, 1f, 0.5f, 0f, 0f, 1f, u, 0f,
            -0.5f, 0f, 0.5f, 0f, 0f, 1f, 0f, u,
            0.5f, 1f, 0.5f, 0f, 0f, 1f, u, 0f,
            -0.5f, 1f, 0.5f, 0f, 0f, 1f, 0f, 0f,
            // Back (-Z)
            0.5f, 0f, -0.5f, 0f, 0f, -1f, 0f, u,
            -0.5f, 0f, -0.5f, 0f, 0f, -1f, u, u,
            -0.5f, 1f, -0.5f, 0f, 0f, -1f, u, 0f,
            0.5f, 0f, -0.5f, 0f, 0f, -1f, 0f, u,
            -0.5f, 1f, -0.5f, 0f, 0f, -1f, u, 0f,
            0.5f, 1f, -0.5f, 0f, 0f, -1f, 0f, 0f,
            // Left (-X)
            -0.5f, 0f, -0.5f, -1f, 0f, 0f, 0f, u,
            -0.5f, 0f, 0.5f, -1f, 0f, 0f, u, u,
            -0.5f, 1f, 0.5f, -1f, 0f, 0f, u, 0f,
            -0.5f, 0f, -0.5f, -1f, 0f, 0f, 0f, u,
            -0.5f, 1f, 0.5f, -1f, 0f, 0f, u, 0f,
            -0.5f, 1f, -0.5f, -1f, 0f, 0f, 0f, 0f,
            // Right (+X)
            0.5f, 0f, 0.5f, 1f, 0f, 0f, 0f, u,
            0.5f, 0f, -0.5f, 1f, 0f, 0f, u, u,
            0.5f, 1f, -0.5f, 1f, 0f, 0f, u, 0f,
            0.5f, 0f, 0.5f, 1f, 0f, 0f, 0f, u,
            0.5f, 1f, -0.5f, 1f, 0f, 0f, u, 0f,
            0.5f, 1f, 0.5f, 1f, 0f, 0f, 0f, 0f,
            // Top (+Y)
            -0.5f, 1f, 0.5f, 0f, 1f, 0f, 0f, u,
            0.5f, 1f, 0.5f, 0f, 1f, 0f, u, u,
            0.5f, 1f, -0.5f, 0f, 1f, 0f, u, 0f,
            -0.5f, 1f, 0.5f, 0f, 1f, 0f, 0f, u,
            0.5f, 1f, -0.5f, 0f, 1f, 0f, u, 0f,
            -0.5f, 1f, -0.5f, 0f, 1f, 0f, 0f, 0f,
            // Bottom (-Y)
            -0.5f, 0f, -0.5f, 0f, -1f, 0f, 0f, u,
            0.5f, 0f, -0.5f, 0f, -1f, 0f, u, u,
            0.5f, 0f, 0.5f, 0f, -1f, 0f, u, 0f,
            -0.5f, 0f, -0.5f, 0f, -1f, 0f, 0f, u,
            0.5f, 0f, 0.5f, 0f, -1f, 0f, u, 0f,
            -0.5f, 0f, 0.5f, 0f, -1f, 0f, 0f, 0f
        )
        return GlMesh(data)
    }

    fun createGroundQuad(repeatU: Float, repeatV: Float): GlMesh {
        val data = floatArrayOf(
            -0.5f, 0f, 0.5f, 0f, 1f, 0f, 0f, repeatV,
            0.5f, 0f, 0.5f, 0f, 1f, 0f, repeatU, repeatV,
            0.5f, 0f, -0.5f, 0f, 1f, 0f, repeatU, 0f,
            -0.5f, 0f, 0.5f, 0f, 1f, 0f, 0f, repeatV,
            0.5f, 0f, -0.5f, 0f, 1f, 0f, repeatU, 0f,
            -0.5f, 0f, -0.5f, 0f, 1f, 0f, 0f, 0f
        )
        return GlMesh(data)
    }

    fun createCylinder(segments: Int = 12): GlMesh {
        val verts = ArrayList<Float>(segments * 12 * 8)
        val r = 0.5f
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cos(a0) * r
            val z0 = sin(a0) * r
            val x1 = cos(a1) * r
            val z1 = sin(a1) * r
            val nx0 = cos(a0)
            val nz0 = sin(a0)
            val nx1 = cos(a1)
            val nz1 = sin(a1)
            val u0 = i.toFloat() / segments
            val u1 = (i + 1).toFloat() / segments

            // Side quad (2 tris)
            addVert(verts, x0, 0f, z0, nx0, 0f, nz0, u0, 1f)
            addVert(verts, x1, 0f, z1, nx1, 0f, nz1, u1, 1f)
            addVert(verts, x1, 1f, z1, nx1, 0f, nz1, u1, 0f)

            addVert(verts, x0, 0f, z0, nx0, 0f, nz0, u0, 1f)
            addVert(verts, x1, 1f, z1, nx1, 0f, nz1, u1, 0f)
            addVert(verts, x0, 1f, z0, nx0, 0f, nz0, u0, 0f)

            // Top cap
            addVert(verts, 0f, 1f, 0f, 0f, 1f, 0f, 0.5f, 0.5f)
            addVert(verts, x0, 1f, z0, 0f, 1f, 0f, 0.5f + x0, 0.5f + z0)
            addVert(verts, x1, 1f, z1, 0f, 1f, 0f, 0.5f + x1, 0.5f + z1)

            // Bottom cap
            addVert(verts, 0f, 0f, 0f, 0f, -1f, 0f, 0.5f, 0.5f)
            addVert(verts, x1, 0f, z1, 0f, -1f, 0f, 0.5f + x1, 0.5f + z1)
            addVert(verts, x0, 0f, z0, 0f, -1f, 0f, 0.5f + x0, 0.5f + z0)
        }
        return GlMesh(verts.toFloatArray())
    }

    fun createCone(segments: Int = 10): GlMesh {
        val verts = ArrayList<Float>(segments * 6 * 8)
        val r = 0.5f
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cos(a0) * r
            val z0 = sin(a0) * r
            val x1 = cos(a1) * r
            val z1 = sin(a1) * r
            val midA = (a0 + a1) * 0.5f
            val nx = cos(midA) * 0.85f
            val nz = sin(midA) * 0.85f

            addVert(verts, x0, 0f, z0, nx, 0.5f, nz, 0f, 1f)
            addVert(verts, x1, 0f, z1, nx, 0.5f, nz, 1f, 1f)
            addVert(verts, 0f, 1f, 0f, nx, 0.5f, nz, 0.5f, 0f)

            addVert(verts, 0f, 0f, 0f, 0f, -1f, 0f, 0.5f, 0.5f)
            addVert(verts, x1, 0f, z1, 0f, -1f, 0f, 1f, 0f)
            addVert(verts, x0, 0f, z0, 0f, -1f, 0f, 0f, 0f)
        }
        return GlMesh(verts.toFloatArray())
    }

    private fun addVert(
        list: MutableList<Float>,
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        u: Float, v: Float
    ) {
        list.add(x); list.add(y); list.add(z)
        list.add(nx); list.add(ny); list.add(nz)
        list.add(u); list.add(v)
    }
}

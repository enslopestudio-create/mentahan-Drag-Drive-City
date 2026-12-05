package com.example.engine3d

import android.opengl.GLES30
import android.util.Log

class ShaderProgram {
    var programId: Int = 0
        private set

    var uMvpMatrixLoc: Int = -1
    var uModelMatrixLoc: Int = -1
    var uColorLoc: Int = -1
    var uUseTextureLoc: Int = -1
    var uTextureLoc: Int = -1
    var uLightDirLoc: Int = -1
    var uFogColorLoc: Int = -1
    var uFogDensityLoc: Int = -1
    var uCameraPosLoc: Int = -1
    var uPbrBoostLoc: Int = -1
    var uUvScaleLoc: Int = -1

    fun init() {
        val vertexShaderCode = """
            #version 300 es
            layout(location = 0) in vec3 aPosition;
            layout(location = 1) in vec3 aNormal;
            layout(location = 2) in vec2 aTexCoord;

            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            uniform vec2 uUvScale;

            out vec3 vNormal;
            out vec2 vTexCoord;
            out vec3 vWorldPos;

            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vNormal = mat3(uModelMatrix) * aNormal;
                vTexCoord = aTexCoord * uUvScale;
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        val fragmentShaderCode = """
            #version 300 es
            precision mediump float;

            in vec3 vNormal;
            in vec2 vTexCoord;
            in vec3 vWorldPos;

            uniform vec4 uColor;
            uniform int uUseTexture;
            uniform sampler2D uTexture;
            uniform vec3 uLightDir;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform vec3 uCameraPos;
            uniform float uPbrBoost;

            out vec4 fragColor;

            void main() {
                vec4 baseColor = uColor;
                if (uUseTexture == 1) {
                    vec4 tex = texture(uTexture, vTexCoord);
                    baseColor = tex * uColor;
                }

                vec3 norm = normalize(vNormal);
                vec3 lightDir = normalize(uLightDir);
                float diff = max(dot(norm, lightDir), 0.0);
                float hemi = 0.38 + 0.14 * norm.y;

                vec3 viewDir = normalize(uCameraPos - vWorldPos);
                vec3 halfDir = normalize(lightDir + viewDir);
                float specPower = mix(16.0, 48.0, uPbrBoost);
                float spec = pow(max(dot(norm, halfDir), 0.0), specPower) * mix(0.18, 0.45, uPbrBoost);
                float rim = pow(1.0 - max(dot(norm, viewDir), 0.0), 3.0) * 0.16 * uPbrBoost;

                vec3 lit = baseColor.rgb * (hemi + diff * 0.68) + vec3(1.0, 0.96, 0.9) * (spec + rim);

                float dist = length(uCameraPos - vWorldPos);
                float fogFactor = exp(-pow(dist * uFogDensity, 1.6));
                fogFactor = clamp(fogFactor, 0.0, 1.0);

                vec3 finalColor = mix(uFogColor, lit, fogFactor);
                fragColor = vec4(finalColor, baseColor.a);
            }
        """.trimIndent()

        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertexShaderCode)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentShaderCode)

        programId = GLES30.glCreateProgram()
        GLES30.glAttachShader(programId, vs)
        GLES30.glAttachShader(programId, fs)
        GLES30.glLinkProgram(programId)

        uMvpMatrixLoc = GLES30.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrixLoc = GLES30.glGetUniformLocation(programId, "uModelMatrix")
        uColorLoc = GLES30.glGetUniformLocation(programId, "uColor")
        uUseTextureLoc = GLES30.glGetUniformLocation(programId, "uUseTexture")
        uTextureLoc = GLES30.glGetUniformLocation(programId, "uTexture")
        uLightDirLoc = GLES30.glGetUniformLocation(programId, "uLightDir")
        uFogColorLoc = GLES30.glGetUniformLocation(programId, "uFogColor")
        uFogDensityLoc = GLES30.glGetUniformLocation(programId, "uFogDensity")
        uCameraPosLoc = GLES30.glGetUniformLocation(programId, "uCameraPos")
        uPbrBoostLoc = GLES30.glGetUniformLocation(programId, "uPbrBoost")
        uUvScaleLoc = GLES30.glGetUniformLocation(programId, "uUvScale")
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, code)
        GLES30.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("ShaderProgram", "Shader compile error: ${GLES30.glGetShaderInfoLog(shader)}")
        }
        return shader
    }
}

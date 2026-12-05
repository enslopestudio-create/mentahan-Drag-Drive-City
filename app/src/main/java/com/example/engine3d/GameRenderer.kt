package com.example.engine3d

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.BikeFrameStyle
import com.example.data.model.BikeMod
import com.example.data.model.BikeSpec
import com.example.data.model.ExhaustType
import com.example.data.model.GameCatalog
import com.example.data.model.GameSettings
import com.example.data.model.PaintType
import com.example.data.model.PublicPlayer
import com.example.data.model.RenderApiMode
import com.example.data.model.RimType
import com.example.data.model.TireType
import com.example.data.model.WeatherType
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class GameRenderer(
    private val sim: GameWorldSimulation,
    private val onTelemetry: (HudTelemetry) -> Unit
) : GLSurfaceView.Renderer {

    private val shader = ShaderProgram()
    private val textures = ProceduralTextures()

    private lateinit var boxMesh: GlMesh
    private lateinit var unitQuad: GlMesh
    private lateinit var cylinderMesh: GlMesh
    private lateinit var coneMesh: GlMesh

    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var screenW = 1280
    private var screenH = 720
    private var lastFrameNs = System.nanoTime()
    private var fpsSmooth = 60f
    private var animTime = 0f
    private var lastTelemetryMs = 0L

    @Volatile var settings = GameSettings()
    @Volatile var weather = WeatherType.CERAH
    @Volatile var currentBikeSpec: BikeSpec = GameCatalog.getBike("mia_starter")
    @Volatile var currentBikeMod: BikeMod = BikeMod()
    @Volatile var remotePlayers: List<PublicPlayer> = emptyList()
    @Volatile var localUsername: String = "Pembalap"
    @Volatile var localIsAdmin: Boolean = false

    private val rainSeeds = FloatArray(180) { (it * 37 % 100) / 100f }
    private val npcBikeSpec = GameCatalog.getBike("mq_bike_01")
    private val npcBikeMod = BikeMod(bikeId = "mq_bike_01")

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        shader.init()
        textures.initAll()
        boxMesh = MeshBuilder.createUnitBox(1f)
        unitQuad = MeshBuilder.createGroundQuad(1f, 1f)
        cylinderMesh = MeshBuilder.createCylinder(12)
        coneMesh = MeshBuilder.createCone(10)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        screenW = width.coerceAtLeast(1)
        screenH = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, screenW, screenH)
        val ratio = screenW.toFloat() / screenH.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 58f, ratio, 0.5f, 900f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.08f)
        lastFrameNs = nowNs
        animTime += dt
        fpsSmooth = fpsSmooth * 0.9f + (1f / dt) * 0.1f

        sim.step(dt)

        // Sky & Weather lighting
        val (skyR, skyG, skyB, fogDens) = when (weather) {
            WeatherType.CERAH -> floatArrayOf(0.42f, 0.74f, 0.98f, 0.0015f)
            WeatherType.HUJAN -> floatArrayOf(0.22f, 0.28f, 0.36f, 0.0038f)
            WeatherType.KABUT_GUNUNG -> floatArrayOf(0.65f, 0.72f, 0.76f, 0.0050f)
            WeatherType.SENJA -> floatArrayOf(0.86f, 0.45f, 0.28f, 0.0021f)
        }
        GLES30.glClearColor(skyR, skyG, skyB, 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        GLES30.glUseProgram(shader.programId)

        // Camera setup (Third-Person Follow or Cinematic Orbit)
        val camX: Float
        val camY: Float
        val camZ: Float
        val lookX: Float
        val lookY: Float
        val lookZ: Float

        if (sim.cinematicMode) {
            val rad = Math.toRadians(sim.cinematicOrbitDeg.toDouble()).toFloat()
            val dist = sim.cinematicZoom
            camX = sim.playerX + sin(rad) * dist
            camZ = sim.playerZ + cos(rad) * dist
            camY = sim.playerY + 2.4f
            lookX = sim.playerX
            lookY = sim.playerY + 1.1f * sim.bodyScale
            lookZ = sim.playerZ
        } else {
            val backDist = if (sim.isRiding) 7.5f else 5.5f
            val camHeight = if (sim.isRiding) 3.4f else 2.8f
            camX = sim.playerX - sin(sim.playerHeading) * backDist
            camZ = sim.playerZ - cos(sim.playerHeading) * backDist
            camY = sim.playerY + camHeight + (sim.bodyScale - 1f) * 1.1f
            lookX = sim.playerX + sin(sim.playerHeading) * 6f
            lookY = sim.playerY + 1.2f * sim.bodyScale
            lookZ = sim.playerZ + cos(sim.playerHeading) * 6f
        }

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, lookX, lookY, lookZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES30.glUniform3f(shader.uLightDirLoc, 0.55f, 0.85f, 0.35f)
        GLES30.glUniform3f(shader.uFogColorLoc, skyR, skyG, skyB)
        GLES30.glUniform1f(shader.uFogDensityLoc, fogDens)
        GLES30.glUniform3f(shader.uCameraPosLoc, camX, camY, camZ)
        val pbrBoost = if (settings.renderApi == RenderApiMode.VULKAN_PBR) 1f else 0.15f
        GLES30.glUniform1f(shader.uPbrBoostLoc, pbrBoost)

        val lodMult = settings.lodDistanceMultiplier * settings.preset.lodScale.coerceAtLeast(0.5f)
        val maxDrawDist = settings.preset.drawDist
        var lodRendered = 0

        // 1. Ocean & River Channel
        drawTexturedPlane(textures.waterTex, 0f, -1.6f, 0f, 1800f, 1800f, 0.78f, 0.92f, 1f, uvScaleX = 64f, uvScaleY = 64f)

        // 2. Pulau Panci landmass
        drawTexturedPlane(textures.grassTex, -140f, -0.04f, -20f, 260f, 340f, 0.9f, 1f, 0.9f, uvScaleX = 24f, uvScaleY = 30f)
        // Batulicin city landmass
        drawTexturedPlane(textures.grassTex, 240f, -0.04f, 0f, 430f, 770f, 0.95f, 1f, 0.92f, uvScaleX = 36f, uvScaleY = 58f)
        // Kebun Sawit & Mountain foothills ground
        drawTexturedPlane(textures.dirtTex, -340f, -0.02f, 0f, 360f, 900f, 0.9f, 0.85f, 0.8f, uvScaleX = 28f, uvScaleY = 64f)
        // Coastal Sand strip along East & South ocean
        drawTexturedPlane(textures.sandTex, 445f, -0.01f, 0f, 32f, 780f, 1f, 1f, 1f, uvScaleX = 4f, uvScaleY = 56f)
        drawTexturedPlane(textures.sandTex, 150f, -0.01f, 375f, 640f, 30f, 1f, 1f, 1f, uvScaleX = 48f, uvScaleY = 4f)

        // 3. Full Asphalt Road Network + Concrete Sidewalks + Jembatan Pulau Panci
        for (road in sim.roadSegments) {
            val dist = hypot(road.centerX - camX, road.centerZ - camZ)
            // Always draw nearby or long highway corridors within extended distance
            if (dist > maxDrawDist + road.length * 0.55f) continue
            lodRendered++

            // Raised Concrete Sidewalk / Trotoar curb underneath asphalt
            drawRoadOrientedQuad(
                texId = textures.sidewalkTex,
                x = road.centerX,
                y = 0.02f,
                z = road.centerZ,
                width = road.width + 3.6f,
                length = road.length + 2.0f,
                isEastWest = road.isEastWest,
                r = 0.94f, g = 0.95f, b = 0.98f,
                uvScaleX = 2f,
                uvScaleY = (road.length / 8f).coerceAtLeast(1f)
            )

            // Crisp Asphalt Road Surface (rotated cleanly along driving direction!)
            val roadTex = if (road.isDragStrip) textures.dragStripTex else textures.asphaltTex
            val roadY = if (road.isDragStrip) 0.065f else if (road.isEastWest) 0.055f else 0.048f
            drawRoadOrientedQuad(
                texId = roadTex,
                x = road.centerX,
                y = roadY,
                z = road.centerZ,
                width = road.width,
                length = road.length,
                isEastWest = road.isEastWest,
                r = 1f, g = 1f, b = 1f,
                uvScaleX = 1f,
                uvScaleY = (road.length / 16f).coerceAtLeast(1f)
            )
        }

        // Bridge railings over river channel (x = -10..42)
        drawBox(textures.buildingTex, 16f, 0.05f, -19.5f, 54f, 1.4f, 1.0f, 0.85f, 0.85f, 0.9f)
        drawBox(textures.buildingTex, 16f, 0.05f, -0.5f, 54f, 1.4f, 1.0f, 0.85f, 0.85f, 0.9f)

        // 4. Gunung Meratus Mountain Peaks
        for ((mx, mz, mh) in sim.mountainPeaks) {
            val d = hypot(mx - camX, mz - camZ)
            if (d > maxDrawDist * 1.5f) continue
            drawCone(textures.dirtTex, mx, 0f, mz, mh * 1.35f, mh, mh * 1.35f, 0.42f, 0.62f, 0.38f)
            lodRendered++
        }

        // 5. Buildings with LOD0 / LOD1 / LOD2
        for (b in sim.buildings) {
            val dist = hypot(b.x - camX, b.z - camZ)
            if (dist > maxDrawDist) continue
            lodRendered++
            val lod0 = dist < 110f * lodMult
            val lod1 = dist < 240f * lodMult

            when (b.kind) {
                BuildingKind.HOME_WITH_GARAGE -> {
                    drawBox(textures.houseTex, b.x + 4f, 0f, b.z, b.w * 0.65f, b.h, b.d, b.colorR, b.colorG, b.colorB)
                    drawBox(textures.warungTex, b.x - 4f, 0f, b.z - 4.2f, 7f, 3.6f, 0.6f, 0.85f, 0.85f, 0.88f)
                    drawBox(0, b.x - 4f, 3.6f, b.z, 7.6f, 0.45f, 8.8f, 0.85f, 0.35f, 0.18f)
                    if (lod0) {
                        drawBox(0, b.x + 4f, b.h, b.z, b.w * 0.72f, 1.5f, b.d * 1.08f, 0.72f, 0.25f, 0.15f)
                    }
                }
                BuildingKind.WARUNG -> {
                    drawBox(textures.warungTex, b.x, 0f, b.z, b.w, b.h, b.d, 1f, 1f, 1f)
                    if (lod1) {
                        drawBox(0, b.x, b.h, b.z, b.w * 1.15f, 0.8f, b.d * 1.15f, 0.08f, 0.68f, 0.42f)
                    }
                }
                BuildingKind.BENGKEL -> {
                    drawBox(textures.buildingTex, b.x, 0f, b.z, b.w, b.h, b.d, 0.2f, 0.65f, 0.95f)
                    if (lod0) {
                        drawBox(0, b.x, b.h, b.z, b.w * 1.08f, 0.9f, b.d * 1.08f, 1f, 0.6f, 0f)
                    }
                }
                BuildingKind.SAMSAT -> {
                    drawBox(textures.buildingTex, b.x, 0f, b.z, b.w, b.h, b.d, 0.25f, 0.42f, 0.82f)
                    if (lod0) {
                        drawBox(0, b.x, b.h, b.z, b.w * 0.6f, 1.2f, 2f, 0.95f, 0.2f, 0.2f)
                    }
                }
                BuildingKind.DRAG_GANTRY -> {
                    drawBox(0, b.x - 8f, 0f, b.z, 1.2f, b.h, 1.2f, 0.9f, 0.9f, 0.92f)
                    drawBox(0, b.x + 8f, 0f, b.z, 1.2f, b.h, 1.2f, 0.9f, 0.9f, 0.92f)
                    drawBox(0, b.x, b.h - 1.5f, b.z, 17.5f, 1.4f, 1.4f, 1f, 0.58f, 0f)
                }
                BuildingKind.CITY_TOWER -> {
                    drawBox(textures.buildingTex, b.x, 0f, b.z, b.w, b.h, b.d, b.colorR, b.colorG, b.colorB)
                }
                BuildingKind.HOUSE -> {
                    drawBox(textures.houseTex, b.x, 0f, b.z, b.w, b.h, b.d, b.colorR, b.colorG, b.colorB)
                    if (lod1) {
                        drawCone(0, b.x, b.h, b.z, b.w * 1.25f, 2.5f, b.d * 1.25f, 0.72f, 0.28f, 0.18f)
                    }
                }
            }
        }

        // 6. Street Lamps along asphalt boulevards (LOD-culled)
        val lampWarmFactor = if (weather == WeatherType.SENJA || weather == WeatherType.HUJAN) 1.0f else 0.78f
        for (lamp in sim.streetLamps) {
            val dist = hypot(lamp.x - camX, lamp.z - camZ)
            if (dist > 190f * lodMult) continue
            lodRendered++
            drawCylinder(0, lamp.x, 0f, lamp.z, 0.28f, 6.2f, 0.28f, 0.35f, 0.38f, 0.44f)
            drawBox(0, lamp.x + lamp.armDirX * 1.1f, 6.0f, lamp.z + lamp.armDirZ * 1.1f, 0.35f + abs(lamp.armDirX) * 1.8f, 0.22f, 0.35f + abs(lamp.armDirZ) * 1.8f, 0.35f, 0.38f, 0.44f)
            drawBox(0, lamp.x + lamp.armDirX * 1.8f, 5.8f, lamp.z + lamp.armDirZ * 1.8f, 0.65f, 0.25f, 0.65f, 1f * lampWarmFactor, 0.88f * lampWarmFactor, 0.45f)
        }

        // 7. Roadside Urban Props (Traffic Lights, Warung Tents, Billboards, Parked Bikes, Boats)
        for (prop in sim.props) {
            val dist = hypot(prop.x - camX, prop.z - camZ)
            if (dist > maxDrawDist * 0.85f) continue
            lodRendered++
            when (prop.kind) {
                PropKind.TRAFFIC_LIGHT -> {
                    drawCylinder(0, prop.x, 0f, prop.z, 0.32f, 5.2f, 0.32f, 0.25f, 0.28f, 0.32f)
                    drawBox(0, prop.x, 4.2f, prop.z, 0.65f, 1.5f, 0.65f, 0.12f, 0.14f, 0.16f)
                    val lightCycle = (animTime.toInt() / 3) % 3
                    val lr = if (lightCycle == 0) 1f else 0.2f
                    val lg = if (lightCycle == 2) 1f else if (lightCycle == 1) 0.75f else 0.15f
                    drawBox(0, prop.x, 4.3f, prop.z + 0.36f, 0.35f, 0.35f, 0.12f, lr, lg, 0.12f)
                    drawBox(0, prop.x + 0.36f, 4.3f, prop.z, 0.12f, 0.35f, 0.35f, lr, lg, 0.12f)
                }
                PropKind.WARUNG_TENT -> {
                    drawBox(0, prop.x - 2.2f, 0f, prop.z - 1.5f, 0.2f, 2.6f, 0.2f, 0.85f, 0.85f, 0.88f)
                    drawBox(0, prop.x + 2.2f, 0f, prop.z - 1.5f, 0.2f, 2.6f, 0.2f, 0.85f, 0.85f, 0.88f)
                    drawBox(0, prop.x - 2.2f, 0f, prop.z + 1.5f, 0.2f, 2.6f, 0.2f, 0.85f, 0.85f, 0.88f)
                    drawBox(0, prop.x + 2.2f, 0f, prop.z + 1.5f, 0.2f, 2.6f, 0.2f, 0.85f, 0.85f, 0.88f)
                    drawBox(0, prop.x, 2.5f, prop.z, 5.2f, 0.35f, 3.8f, prop.colorR, prop.colorG, prop.colorB)
                    drawBox(0, prop.x, 0f, prop.z, 2.4f, 0.9f, 1.2f, 0.55f, 0.35f, 0.18f)
                }
                PropKind.BILLBOARD -> {
                    drawCylinder(0, prop.x - 2.6f, 0f, prop.z, 0.35f, 5.5f, 0.35f, 0.4f, 0.42f, 0.48f)
                    drawCylinder(0, prop.x + 2.6f, 0f, prop.z, 0.35f, 5.5f, 0.35f, 0.4f, 0.42f, 0.48f)
                    drawBox(0, prop.x, 4.8f, prop.z, 7.6f, 3.2f, 0.45f, prop.colorR, prop.colorG, prop.colorB)
                }
                PropKind.PARKED_BIKE -> {
                    drawDetailedMotorcycle(
                        x = prop.x, y = 0f, z = prop.z,
                        heading = prop.heading,
                        wheelieAngle = 0f,
                        spec = npcBikeSpec,
                        mod = npcBikeMod,
                        nosActive = false
                    )
                }
                PropKind.HARBOR_BOAT -> {
                    val bobY = -1.35f + sin(animTime * 2.0f + prop.z) * 0.18f
                    drawBox(0, prop.x, bobY, prop.z, 3.4f, 1.4f, 9.5f, prop.colorR, prop.colorG, prop.colorB)
                    drawBox(0, prop.x, bobY + 1.4f, prop.z - 1.2f, 2.4f, 1.3f, 3.2f, 0.96f, 0.96f, 0.98f)
                }
            }
        }

        // 8. Kebun Sawit & Boulevard Palms (LOD!)
        for ((px, pz) in sim.palmTrees) {
            val dist = hypot(px - camX, pz - camZ)
            if (dist > maxDrawDist * 0.85f) continue
            lodRendered++
            val baseY = sim.terrainHeightAt(px, pz).coerceAtLeast(0f)
            drawCylinder(textures.palmBarkTex, px, baseY, pz, 0.85f, 6.5f, 0.85f, 1f, 1f, 1f)
            if (dist < 140f * lodMult) {
                drawCone(textures.palmLeafTex, px, baseY + 5.8f, pz, 5.2f, 2.2f, 5.2f, 1f, 1f, 1f)
                drawCone(textures.palmLeafTex, px, baseY + 6.9f, pz, 3.8f, 1.8f, 3.8f, 0.85f, 1f, 0.85f)
            } else {
                drawBox(textures.palmLeafTex, px, baseY + 6.0f, pz, 3.6f, 1.6f, 3.6f, 0.9f, 1f, 0.9f)
            }
        }

        // 9. Moving Traffic (Cars, Angkot, Pickups, NPC Motorcyclists, Police Patrols)
        var nearbyTrafficCount = 0
        for (v in sim.vehicles) {
            val dPlayer = hypot(v.x - sim.playerX, v.z - sim.playerZ)
            if (dPlayer < 55f) nearbyTrafficCount++

            val dist = hypot(v.x - camX, v.z - camZ)
            if (dist > maxDrawDist * 0.95f) continue
            lodRendered++
            val vy = sim.terrainHeightAt(v.x, v.z).coerceAtLeast(0f)
            if (v.kind == VehicleKind.NPC_BIKE) {
                drawDetailedMotorcycle(
                    x = v.x, y = vy, z = v.z,
                    heading = v.heading,
                    wheelieAngle = 0f,
                    spec = npcBikeSpec,
                    mod = npcBikeMod,
                    nosActive = false
                )
                drawCharacter(
                    x = v.x, y = vy + 0.55f, z = v.z,
                    heading = v.heading,
                    scale = 1f,
                    shirtR = v.colorR, shirtG = v.colorG, shirtB = v.colorB,
                    isRiding = true,
                    walkPhase = 0f,
                    punchPhase = 0f,
                    poseIdx = 0
                )
            } else {
                drawTrafficCar(v, vy)
            }
        }

        // 10. Bustling Walking & Interactive NPCs
        for (npc in sim.npcs) {
            val dist = hypot(npc.x - camX, npc.z - camZ)
            if (dist > maxDrawDist * 0.75f || npc.knockedTimer > 0f) continue
            lodRendered++
            val ny = sim.terrainHeightAt(npc.x, npc.z).coerceAtLeast(0f)
            val walkAnim = if (npc.walkSpeed > 0f) animTime * 6.5f else animTime * 1.4f
            drawCharacter(
                x = npc.x, y = ny, z = npc.z,
                heading = npc.heading,
                scale = 1f,
                shirtR = if (npc.isThug) 0.85f else npc.shirtR,
                shirtG = if (npc.isThug) 0.18f else npc.shirtG,
                shirtB = if (npc.isThug) 0.22f else npc.shirtB,
                isRiding = false,
                walkPhase = walkAnim,
                punchPhase = 0f,
                poseIdx = 0
            )
        }

        // 11. Drifting Sky Clouds (adds depth & life to city skyline)
        for (i in 0 until 10) {
            val cx = -320f + ((i * 95f + animTime * 2.5f) % 820f)
            val cz = -280f + (i % 4) * 165f
            val cy = 92f + (i % 3) * 14f
            drawBox(0, cx, cy, cz, 28f + (i % 3) * 8f, 4.5f, 16f, 0.96f, 0.98f, 1f)
        }

        // 12. Active Quest Beacon
        val q = sim.activeQuest
        if (q != null) {
            val bx = if (sim.questStage == 0) q.targetX else q.goalX
            val bz = if (sim.questStage == 0) q.targetZ else q.goalZ
            val by = sim.terrainHeightAt(bx, bz).coerceAtLeast(0f)
            val pulse = 1.6f + sin(animTime * 5f) * 0.35f
            drawCylinder(0, bx, by, bz, pulse, 28f, pulse, 0f, 0.92f, 1f)
        }

        // 13. Local Player Motorcycle
        val bikeRenderX = if (sim.isRiding) sim.playerX else sim.bikeX
        val bikeRenderY = if (sim.isRiding) sim.playerY else sim.bikeY
        val bikeRenderZ = if (sim.isRiding) sim.playerZ else sim.bikeZ
        val bikeRenderH = if (sim.isRiding) sim.playerHeading else sim.bikeHeading
        drawDetailedMotorcycle(
            x = bikeRenderX,
            y = bikeRenderY,
            z = bikeRenderZ,
            heading = bikeRenderH,
            wheelieAngle = if (sim.isRiding) sim.wheelieAngle else 0f,
            spec = currentBikeSpec,
            mod = currentBikeMod,
            nosActive = sim.isNosActive
        )

        // 14. Local Player Character (with God Mode Body Scale!)
        drawCharacter(
            x = sim.playerX,
            y = if (sim.isRiding) sim.playerY + 0.55f else sim.playerY,
            z = sim.playerZ,
            heading = sim.playerHeading,
            scale = sim.bodyScale,
            shirtR = if (localIsAdmin) 1f else 0.98f,
            shirtG = if (localIsAdmin) 0.82f else 0.48f,
            shirtB = if (localIsAdmin) 0.1f else 0.08f,
            isRiding = sim.isRiding,
            walkPhase = sim.walkCycle,
            punchPhase = sim.punchAnimTimer,
            poseIdx = if (sim.cinematicMode) sim.cinematicPoseIndex else 0
        )

        // 15. Multiplayer Remote Players + Projected Name Tags
        val tags = mutableListOf<ProjectedTag>()
        val myTag = projectToScreen(
            sim.playerX,
            sim.playerY + 2.3f * sim.bodyScale,
            sim.playerZ
        )
        if (myTag != null) {
            tags += ProjectedTag(
                label = if (localIsAdmin) "[ADMIN] $localUsername" else localUsername,
                isAdmin = localIsAdmin,
                screenX = myTag.first,
                screenY = myTag.second
            )
        }

        for (rp in remotePlayers) {
            if (rp.username == localUsername) continue
            val rSpec = GameCatalog.getBike(rp.bikeId)
            drawDetailedMotorcycle(
                x = rp.posX.toFloat(),
                y = rp.posY.toFloat(),
                z = rp.posZ.toFloat(),
                heading = rp.heading.toFloat(),
                wheelieAngle = 0f,
                spec = rSpec,
                mod = BikeMod(bikeId = rSpec.id),
                nosActive = false
            )
            drawCharacter(
                x = rp.posX.toFloat(),
                y = rp.posY.toFloat() + 0.55f,
                z = rp.posZ.toFloat(),
                heading = rp.heading.toFloat(),
                scale = rp.bodyScale.toFloat().coerceIn(1f, 4f),
                shirtR = if (rp.adminBadge) 1f else 0.1f,
                shirtG = if (rp.adminBadge) 0.85f else 0.85f,
                shirtB = if (rp.adminBadge) 0.15f else 0.95f,
                isRiding = true,
                walkPhase = 0f,
                punchPhase = 0f,
                poseIdx = 0
            )
            val rpTag = projectToScreen(
                rp.posX.toFloat(),
                rp.posY.toFloat() + 2.4f * rp.bodyScale.toFloat(),
                rp.posZ.toFloat()
            )
            if (rpTag != null) {
                tags += ProjectedTag(
                    label = if (rp.adminBadge) "[ADMIN] ${rp.username}" else rp.username,
                    isAdmin = rp.adminBadge,
                    screenX = rpTag.first,
                    screenY = rpTag.second
                )
            }
        }

        // 16. Weather Rain Streaks
        if (weather == WeatherType.HUJAN && settings.weatherParticles) {
            for (i in 0 until 60) {
                val seed = rainSeeds[i * 3 % rainSeeds.size]
                val rx = sim.playerX + (seed - 0.5f) * 32f
                val rz = sim.playerZ + (((i * 29) % 100) / 100f - 0.5f) * 32f
                val ry = ((18f - ((animTime * 28f + i * 1.7f) % 18f))) + sim.playerY
                drawBox(0, rx, ry, rz, 0.05f, 1.1f, 0.05f, 0.72f, 0.86f, 1f)
            }
        }

        // Emit throttled HUD telemetry (~15Hz)
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastTelemetryMs > 65L) {
            lastTelemetryMs = nowMs
            val poi = sim.getNearbyPoi()
            val nearNpc = sim.npcs.firstOrNull {
                it.knockedTimer <= 0f && hypot(it.x - sim.playerX, it.z - sim.playerZ) < 6f
            }?.name
            val policeNear = sim.vehicles.any {
                it.isPolice && hypot(it.x - sim.playerX, it.z - sim.playerZ) < 35f
            }
            val qDist = sim.activeQuest?.let { aq ->
                val tx = if (sim.questStage == 0) aq.targetX else aq.goalX
                val tz = if (sim.questStage == 0) aq.targetZ else aq.goalZ
                hypot(tx - sim.playerX, tz - sim.playerZ).toInt()
            }
            val stageStr = sim.activeQuest?.let { aq ->
                when {
                    aq.kind == com.example.data.model.QuestKind.BRAWL_FIGHT ->
                        "Kalahkan Preman: ${sim.brawlKills}/${aq.targetCount}"
                    sim.questStage == 0 -> "Menuju Titik Start (${qDist}m)"
                    else -> "Menuju Garis Finish (${qDist}m)"
                }
            } ?: ""

            val inCity = sim.playerX in -220f..445f && sim.playerZ in -250f..250f

            onTelemetry(
                HudTelemetry(
                    speedKmh = abs(sim.speedMs) * 3.6f,
                    nosCharge = sim.nosCharge,
                    isRiding = sim.isRiding,
                    posX = sim.playerX,
                    posZ = sim.playerZ,
                    headingRad = sim.playerHeading,
                    nearbyPoiKind = poi?.first,
                    nearbyPoiName = poi?.second,
                    nearbyNpcName = nearNpc,
                    policeAlert = policeNear && !sim.hasSimAllDocs,
                    questDistanceM = qDist,
                    questStageLabel = stageStr,
                    brawlKills = sim.brawlKills,
                    lodRenderedCount = lodRendered,
                    fpsEstimate = fpsSmooth.toInt().coerceIn(15, 120),
                    nearbyTrafficCount = nearbyTrafficCount,
                    inCityZone = inCity,
                    playerTags = tags
                )
            )
        }
    }

    private fun drawDetailedMotorcycle(
        x: Float,
        y: Float,
        z: Float,
        heading: Float,
        wheelieAngle: Float,
        spec: BikeSpec,
        mod: BikeMod,
        nosActive: Boolean
    ) {
        val paintHex = if (mod.paintEnum() == PaintType.DEFAULT) spec.primaryColorHex else mod.paintEnum().colorHex
        val (pr, pg, pb) = hexToRgb(paintHex)
        val (ar, ag, ab) = hexToRgb(spec.accentColorHex)
        val (rr, rg, rb) = when (mod.rimEnum()) {
            RimType.STOCK -> Triple(0.65f, 0.68f, 0.72f)
            RimType.GOLD_ALLOY -> Triple(1.0f, 0.78f, 0.12f)
            RimType.RED_SPOKE -> Triple(0.95f, 0.15f, 0.22f)
            RimType.CHROME -> Triple(0.92f, 0.96f, 1.0f)
        }
        val tireWidth = when (mod.tireEnum()) {
            TireType.STREET -> 0.24f
            TireType.DRAG_SLICK -> 0.18f
            TireType.OFFROAD_KNOBBY -> 0.34f
        }
        val tireColor = if (mod.tireEnum() == TireType.OFFROAD_KNOBBY) 0.18f else 0.10f

        val deg = Math.toDegrees(heading.toDouble()).toFloat()
        val wDeg = Math.toDegrees(wheelieAngle.toDouble()).toFloat()

        fun drawBikePart(
            lx: Float, ly: Float, lz: Float,
            sx: Float, sy: Float, sz: Float,
            r: Float, g: Float, b: Float,
            isCyl: Boolean = false,
            rotX: Float = 0f,
            rotZ: Float = 0f
        ) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, x, y, z)
            Matrix.rotateM(modelMatrix, 0, deg, 0f, 1f, 0f)
            if (wDeg != 0f) Matrix.rotateM(modelMatrix, 0, -wDeg, 1f, 0f, 0f)
            Matrix.translateM(modelMatrix, 0, lx, ly, lz)
            if (rotX != 0f) Matrix.rotateM(modelMatrix, 0, rotX, 1f, 0f, 0f)
            if (rotZ != 0f) Matrix.rotateM(modelMatrix, 0, rotZ, 0f, 0f, 1f)
            Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
            drawWithCurrentModel(0, r, g, b, if (isCyl) cylinderMesh else boxMesh)
        }

        drawBikePart(0f, 0.34f, 0.85f, 0.68f, tireWidth, 0.68f, tireColor, tireColor, tireColor, isCyl = true, rotZ = 90f)
        drawBikePart(0f, 0.34f, -0.82f, 0.68f, tireWidth, 0.68f, tireColor, tireColor, tireColor, isCyl = true, rotZ = 90f)
        drawBikePart(0f, 0.34f, 0.85f, 0.42f, tireWidth + 0.04f, 0.42f, rr, rg, rb, isCyl = true, rotZ = 90f)
        drawBikePart(0f, 0.34f, -0.82f, 0.42f, tireWidth + 0.04f, 0.42f, rr, rg, rb, isCyl = true, rotZ = 90f)

        when (spec.frameStyle) {
            BikeFrameStyle.SCOOTER -> {
                drawBikePart(0f, 0.42f, 0f, 0.48f, 0.22f, 1.3f, pr, pg, pb)
                drawBikePart(0f, 0.62f, 0.62f, 0.46f, 0.68f, 0.42f, pr, pg, pb)
                drawBikePart(0f, 0.65f, -0.45f, 0.44f, 0.36f, 0.85f, pr, pg, pb)
            }
            BikeFrameStyle.UNDERBONE_DRAG -> {
                drawBikePart(0f, 0.56f, 0f, 0.26f, 0.24f, 1.65f, pr, pg, pb)
                drawBikePart(0f, 0.78f, 0.48f, 0.36f, 0.45f, 0.42f, ar, ag, ab)
                drawBikePart(0f, 0.72f, -0.52f, 0.28f, 0.2f, 0.72f, 0.1f, 0.1f, 0.12f)
            }
            BikeFrameStyle.TRAIL_OFFROAD -> {
                drawBikePart(0f, 0.68f, 0f, 0.32f, 0.32f, 1.65f, pr, pg, pb)
                drawBikePart(0f, 0.92f, 0.92f, 0.26f, 0.12f, 0.55f, ar, ag, ab)
                drawBikePart(0f, 0.85f, -0.4f, 0.3f, 0.18f, 0.8f, 0.15f, 0.15f, 0.17f)
            }
            BikeFrameStyle.SPORT_MAXI -> {
                drawBikePart(0f, 0.55f, 0.1f, 0.56f, 0.52f, 1.55f, pr, pg, pb)
                drawBikePart(0f, 0.86f, 0.68f, 0.52f, 0.48f, 0.58f, pr, pg, pb)
                drawBikePart(0f, 0.78f, -0.58f, 0.44f, 0.32f, 0.78f, ar, ag, ab)
            }
        }

        drawBikePart(0f, 0.82f, -0.35f, 0.34f, 0.14f, 0.72f, 0.12f, 0.12f, 0.14f)
        drawBikePart(0f, 1.18f, 0.68f, 0.82f, 0.08f, 0.08f, 0.82f, 0.85f, 0.9f)
        drawBikePart(0f, 0.95f, 0.92f, 0.24f, 0.18f, 0.12f, 1f, 0.96f, 0.65f)

        when (mod.exhaustEnum()) {
            ExhaustType.STOCK -> {
                drawBikePart(0.28f, 0.42f, -0.65f, 0.12f, 0.12f, 0.68f, 0.35f, 0.36f, 0.38f, isCyl = true, rotX = 85f)
            }
            ExhaustType.RACING -> {
                drawBikePart(0.32f, 0.52f, -0.75f, 0.16f, 0.16f, 0.85f, 0.82f, 0.85f, 0.9f, isCyl = true, rotX = 72f)
            }
            ExhaustType.TITANIUM -> {
                drawBikePart(0.33f, 0.54f, -0.78f, 0.18f, 0.18f, 0.92f, 0.25f, 0.75f, 1f, isCyl = true, rotX = 70f)
            }
        }

        if (mod.nosInstalled) {
            drawBikePart(-0.30f, 0.68f, -0.55f, 0.18f, 0.52f, 0.18f, 0f, 0.82f, 1f, isCyl = true, rotX = 25f)
            if (nosActive) {
                val flameLen = 0.7f + sin(animTime * 40f) * 0.25f
                drawBikePart(0.32f, 0.58f, -1.15f, 0.16f, 0.16f, flameLen, 0f, 0.95f, 1f)
            }
        }
    }

    private fun drawCharacter(
        x: Float,
        y: Float,
        z: Float,
        heading: Float,
        scale: Float,
        shirtR: Float,
        shirtG: Float,
        shirtB: Float,
        isRiding: Boolean,
        walkPhase: Float,
        punchPhase: Float,
        poseIdx: Int
    ) {
        val deg = Math.toDegrees(heading.toDouble()).toFloat()
        fun part(
            lx: Float, ly: Float, lz: Float,
            sx: Float, sy: Float, sz: Float,
            r: Float, g: Float, b: Float,
            rotX: Float = 0f,
            rotZ: Float = 0f
        ) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, x, y, z)
            Matrix.rotateM(modelMatrix, 0, deg, 0f, 1f, 0f)
            Matrix.scaleM(modelMatrix, 0, scale, scale, scale)
            Matrix.translateM(modelMatrix, 0, lx, ly, lz)
            if (rotX != 0f) Matrix.rotateM(modelMatrix, 0, rotX, 1f, 0f, 0f)
            if (rotZ != 0f) Matrix.rotateM(modelMatrix, 0, rotZ, 0f, 0f, 1f)
            Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
            drawWithCurrentModel(0, r, g, b, boxMesh)
        }

        val legSwing = if (isRiding) 35f else sin(walkPhase) * 28f
        val armPunch = if (punchPhase > 0f) -95f * sin((punchPhase / 0.28f) * 3.14f) else 0f
        val poseArmAngle = when (poseIdx) {
            1 -> -140f
            2 -> -45f
            else -> 0f
        }

        part(-0.14f, 0.1f, 0f, 0.18f, 0.7f, 0.2f, 0.15f, 0.22f, 0.35f, rotX = legSwing)
        part(0.14f, 0.1f, 0f, 0.18f, 0.7f, 0.2f, 0.15f, 0.22f, 0.35f, rotX = if (isRiding) legSwing else -legSwing)
        part(0f, 0.78f, 0f, 0.52f, 0.72f, 0.28f, shirtR, shirtG, shirtB)
        part(-0.36f, 0.84f, 0f, 0.16f, 0.62f, 0.18f, 0.92f, 0.76f, 0.62f, rotX = if (isRiding) -55f else poseArmAngle + (-legSwing * 0.6f))
        part(0.36f, 0.84f, 0f, 0.16f, 0.62f, 0.18f, 0.92f, 0.76f, 0.62f, rotX = if (isRiding) -55f else poseArmAngle + armPunch + (legSwing * 0.6f))
        part(0f, 1.54f, 0f, 0.36f, 0.36f, 0.36f, 0.94f, 0.78f, 0.64f)
        if (isRiding) {
            part(0f, 1.68f, 0f, 0.42f, 0.32f, 0.44f, 0.12f, 0.14f, 0.18f)
        } else {
            part(0f, 1.84f, 0f, 0.38f, 0.12f, 0.38f, 0.18f, 0.12f, 0.08f)
        }
    }

    private fun drawTrafficCar(v: TrafficVehicle, y: Float) {
        val deg = Math.toDegrees(v.heading.toDouble()).toFloat()
        fun cPart(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, v.x, y, v.z)
            Matrix.rotateM(modelMatrix, 0, deg, 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, lx, ly, lz)
            Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
            drawWithCurrentModel(0, r, g, b, boxMesh)
        }

        // Wheels
        cPart(-0.98f, 0.28f, 1.35f, 0.26f, 0.56f, 0.56f, 0.1f, 0.1f, 0.12f)
        cPart(0.98f, 0.28f, 1.35f, 0.26f, 0.56f, 0.56f, 0.1f, 0.1f, 0.12f)
        cPart(-0.98f, 0.28f, -1.35f, 0.26f, 0.56f, 0.56f, 0.1f, 0.1f, 0.12f)
        cPart(0.98f, 0.28f, -1.35f, 0.26f, 0.56f, 0.56f, 0.1f, 0.1f, 0.12f)

        when (v.kind) {
            VehicleKind.ANGKOT -> {
                cPart(0f, 0.35f, 0f, 2.0f, 0.92f, 4.3f, v.colorR, v.colorG, v.colorB)
                cPart(0f, 1.25f, -0.1f, 1.9f, 0.85f, 3.6f, 0.94f, 0.96f, 0.98f)
            }
            VehicleKind.PICKUP -> {
                cPart(0f, 0.38f, 0f, 2.15f, 0.82f, 4.8f, v.colorR, v.colorG, v.colorB)
                cPart(0f, 1.15f, 0.85f, 1.95f, 0.78f, 1.9f, v.colorR * 0.9f, v.colorG * 0.9f, v.colorB * 0.9f)
                cPart(0f, 0.92f, -1.2f, 1.85f, 0.35f, 2.0f, 0.28f, 0.3f, 0.34f)
            }
            else -> {
                cPart(0f, 0.35f, 0f, 2.1f, 0.78f, 4.4f, v.colorR, v.colorG, v.colorB)
                cPart(
                    0f, 1.12f, -0.2f, 1.8f, 0.68f, 2.4f,
                    if (v.isPolice) 0.95f else v.colorR * 0.85f,
                    if (v.isPolice) 0.96f else v.colorG * 0.85f,
                    if (v.isPolice) 1f else v.colorB * 0.85f
                )
            }
        }

        // Headlights & Taillights
        cPart(-0.68f, 0.55f, 2.22f, 0.36f, 0.22f, 0.08f, 1f, 0.96f, 0.72f)
        cPart(0.68f, 0.55f, 2.22f, 0.36f, 0.22f, 0.08f, 1f, 0.96f, 0.72f)
        cPart(-0.68f, 0.55f, -2.22f, 0.36f, 0.22f, 0.08f, 0.95f, 0.15f, 0.15f)
        cPart(0.68f, 0.55f, -2.22f, 0.36f, 0.22f, 0.08f, 0.95f, 0.15f, 0.15f)

        if (v.isPolice) {
            val flashRed = ((animTime * 8f).toInt() % 2 == 0)
            cPart(-0.45f, 1.82f, -0.2f, 0.55f, 0.22f, 0.35f, if (flashRed) 1f else 0.15f, 0.1f, if (flashRed) 0.15f else 1f)
            cPart(0.45f, 1.82f, -0.2f, 0.55f, 0.22f, 0.35f, if (flashRed) 0.15f else 1f, 0.1f, if (flashRed) 1f else 0.15f)
        }
    }

    private fun drawRoadOrientedQuad(
        texId: Int,
        x: Float,
        y: Float,
        z: Float,
        width: Float,
        length: Float,
        isEastWest: Boolean,
        r: Float,
        g: Float,
        b: Float,
        uvScaleX: Float,
        uvScaleY: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (isEastWest) {
            Matrix.rotateM(modelMatrix, 0, 90f, 0f, 1f, 0f)
        }
        Matrix.scaleM(modelMatrix, 0, width, 1f, length)
        drawWithCurrentModel(texId, r, g, b, unitQuad, uvScaleX, uvScaleY)
    }

    private fun drawTexturedPlane(
        texId: Int,
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sz: Float,
        r: Float,
        g: Float,
        b: Float,
        uvScaleX: Float = 32f,
        uvScaleY: Float = 32f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, 1f, sz)
        drawWithCurrentModel(texId, r, g, b, unitQuad, uvScaleX, uvScaleY)
    }

    private fun drawBox(texId: Int, x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        drawWithCurrentModel(texId, r, g, b, boxMesh)
    }

    private fun drawCylinder(texId: Int, x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        drawWithCurrentModel(texId, r, g, b, cylinderMesh)
    }

    private fun drawCone(texId: Int, x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        drawWithCurrentModel(texId, r, g, b, coneMesh)
    }

    private fun drawWithCurrentModel(
        texId: Int,
        r: Float,
        g: Float,
        b: Float,
        mesh: GlMesh,
        uvScaleX: Float = 1f,
        uvScaleY: Float = 1f
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES30.glUniformMatrix4fv(shader.uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(shader.uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES30.glUniform2f(shader.uUvScaleLoc, uvScaleX, uvScaleY)
        GLES30.glUniform4f(shader.uColorLoc, r, g, b, 1f)
        if (texId != 0) {
            GLES30.glUniform1i(shader.uUseTextureLoc, 1)
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
            GLES30.glUniform1i(shader.uTextureLoc, 0)
        } else {
            GLES30.glUniform1i(shader.uUseTextureLoc, 0)
        }
        mesh.draw()
    }

    private fun projectToScreen(wx: Float, wy: Float, wz: Float): Pair<Float, Float>? {
        val vec = floatArrayOf(wx, wy, wz, 1f)
        val out = FloatArray(4)
        Matrix.multiplyMV(out, 0, vpMatrix, 0, vec, 0)
        if (out[3] <= 0.1f) return null
        val ndcX = out[0] / out[3]
        val ndcY = out[1] / out[3]
        if (ndcX < -1.1f || ndcX > 1.1f || ndcY < -1.1f || ndcY > 1.1f) return null
        val sx = (ndcX + 1f) * 0.5f * screenW
        val sy = (1f - ndcY) * 0.5f * screenH
        return sx to sy
    }

    private fun hexToRgb(hex: Long): Triple<Float, Float, Float> {
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        return Triple(r, g, b)
    }
}

package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val money: Long = 5000L,
    val hp: Long = 100L,
    val hasSim: Boolean = false,
    val hasStnk: Boolean = false,
    val hasPajak: Boolean = false,
    val selectedBikeId: String = "mia_starter",
    val ownedBikes: List<String> = listOf("mia_starter"),
    val completedMainQuests: List<String> = emptyList(),
    val completedSideQuests: List<String> = emptyList(),
    val redeemedCodes: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ExhaustType(val label: String, val price: Long, val speedBonus: Float) {
    STOCK("Standar Pabrik", 0L, 0f),
    RACING("Knalpot Racing", 18000L, 12f),
    TITANIUM("Titanium Blue Tip", 42000L, 26f);

    companion object {
        fun fromRaw(raw: String): ExhaustType =
            entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class RimType(val label: String, val price: Long, val handlingBonus: Float) {
    STOCK("Velg Standar", 0L, 0f),
    GOLD_ALLOY("Velg Alloy Gold", 15000L, 0.1f),
    RED_SPOKE("Jari-Jari Racing Merah", 22000L, 0.16f),
    CHROME("Chrome Forged", 35000L, 0.24f);

    companion object {
        fun fromRaw(raw: String): RimType =
            entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class PaintType(val label: String, val price: Long, val colorHex: Long) {
    DEFAULT("Warna Bawaan", 0L, 0xFF000000L),
    CRIMSON("Merah Kalimantan", 10000L, 0xFFE11D48L),
    NEON_CYAN("Biru Nitro Cyan", 15000L, 0xFF00E5FFL),
    GOLD("Emas Sultan", 28000L, 0xFFFFB300L),
    MATTE_BLACK("Hitam Doff Stealth", 20000L, 0xFF1E293BL),
    EMERALD("Hijau Sawit Racing", 14000L, 0xFF10B981L);

    companion object {
        fun fromRaw(raw: String): PaintType =
            entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}

enum class EngineType(val label: String, val price: Long, val accelBonus: Float, val speedBonus: Float) {
    STOCK("Mesin Standar", 0L, 0f, 0f),
    BORE_UP_150("Bore-Up 150cc", 35000L, 0.28f, 22f),
    PRO_RACE_200("Pro Drag 200cc", 85000L, 0.55f, 48f);

    companion object {
        fun fromRaw(raw: String): EngineType =
            entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class TireType(val label: String, val price: Long, val offroadBonus: Float, val roadBonus: Float) {
    STREET("Ban Harian", 0L, 0f, 0f),
    DRAG_SLICK("Ban Drag Cacing", 16000L, -0.1f, 0.25f),
    OFFROAD_KNOBBY("Ban Tahu Gunung", 20000L, 0.55f, -0.05f);

    companion object {
        fun fromRaw(raw: String): TireType =
            entries.firstOrNull { it.name == raw } ?: STREET
    }
}

@Keep
@IgnoreExtraProperties
data class BikeMod(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bikeId: String = "mia_starter",
    val exhaust: String = ExhaustType.STOCK.name,
    val rim: String = RimType.STOCK.name,
    val paint: String = PaintType.DEFAULT.name,
    val engine: String = EngineType.STOCK.name,
    val nosInstalled: Boolean = false,
    val tire: String = TireType.STREET.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun exhaustEnum(): ExhaustType = ExhaustType.fromRaw(exhaust)
    fun rimEnum(): RimType = RimType.fromRaw(rim)
    fun paintEnum(): PaintType = PaintType.fromRaw(paint)
    fun engineEnum(): EngineType = EngineType.fromRaw(engine)
    fun tireEnum(): TireType = TireType.fromRaw(tire)
}

@Keep
@IgnoreExtraProperties
data class PublicPlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val bikeId: String = "mia_starter",
    val posX: Double = 0.0,
    val posY: Double = 0.0,
    val posZ: Double = 0.0,
    val heading: Double = 0.0,
    val speedKmh: Double = 0.0,
    val bodyScale: Double = 1.0,
    val online: Boolean = true,
    val adminBadge: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminGrant(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val targetUsername: String = "",
    val amount: Long = 0L,
    val grantedByUid: String = "",
    val claimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorldConfig(
    @DocumentId val id: String = "",
    val updateTitle: String = "Update Pulau Panci v2.0",
    val targetEpochMillis: Long = 0L,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class GraphicsPreset(val label: String, val lodScale: Float, val shadows: Boolean, val weatherParticles: Boolean, val drawDist: Float) {
    KENTANG("Kentang (Low)", 0.55f, false, false, 180f),
    MEDIUM("Medium", 1.0f, true, true, 320f),
    HIGH("High", 1.5f, true, true, 480f),
    ULTRA("Ultra Max", 2.1f, true, true, 650f)
}

enum class RenderApiMode(val label: String) {
    OPENGL_ES3("OpenGL ES 3.0"),
    VULKAN_PBR("Vulkan PBR Pipeline")
}

data class GameSettings(
    val preset: GraphicsPreset = GraphicsPreset.MEDIUM,
    val renderApi: RenderApiMode = RenderApiMode.VULKAN_PBR,
    val lodDistanceMultiplier: Float = 1.0f,
    val shadowsEnabled: Boolean = true,
    val weatherParticles: Boolean = true,
    val masterVolume: Float = 0.85f,
    val engineVolume: Float = 0.8f,
    val sfxVolume: Float = 0.9f,
    val ambientVolume: Float = 0.6f,
    val analogSensitivity: Float = 1.0f
)

enum class WeatherType(val label: String) {
    CERAH("Cerah Tropis"),
    HUJAN("Hujan Deras"),
    KABUT_GUNUNG("Kabut Meratus"),
    SENJA("Senja Batulicin")
}

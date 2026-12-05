package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameSoundEngine
import com.example.data.firebase.GameRepository
import com.example.data.model.AdminGrant
import com.example.data.model.BikeMod
import com.example.data.model.EngineType
import com.example.data.model.ExhaustType
import com.example.data.model.FoodItem
import com.example.data.model.GameCatalog
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsPreset
import com.example.data.model.PaintType
import com.example.data.model.PlayerProfile
import com.example.data.model.PublicPlayer
import com.example.data.model.QuestSpec
import com.example.data.model.RenderApiMode
import com.example.data.model.RimType
import com.example.data.model.TireType
import com.example.data.model.WeatherType
import com.example.data.model.WorldConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object NeedsUsername : ProfileUiState
    data class Ready(val profile: PlayerProfile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

enum class GameMode {
    STORY,
    MULTIPLAYER,
    CINEMATIC
}

class GameViewModel(
    private val repository: GameRepository,
    val currentUserId: String,
    val currentUserEmail: String
) : ViewModel() {

    val soundEngine = GameSoundEngine()

    val profileState: StateFlow<ProfileUiState> = repository.observeProfile(currentUserId)
        .map { profile ->
            if (profile == null) ProfileUiState.NeedsUsername
            else ProfileUiState.Ready(profile)
        }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            emit(ProfileUiState.Error(root.message ?: "Gagal memuat profil pemain."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProfileUiState.Loading
        )

    val bikeMods: StateFlow<Map<String, BikeMod>> = repository.observeBikeMods(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyMap())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyMap()
        )

    val onlinePlayers: StateFlow<List<PublicPlayer>> = repository.observeOnlinePlayers()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val worldConfig: StateFlow<WorldConfig?> = repository.observeWorldConfig()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    private val _settings = MutableStateFlow(GameSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSuperAdmin = MutableStateFlow(false)
    val isSuperAdmin: StateFlow<Boolean> = _isSuperAdmin.asStateFlow()

    private val _godModeEnabled = MutableStateFlow(false)
    val godModeEnabled: StateFlow<Boolean> = _godModeEnabled.asStateFlow()

    private val _bodyScale = MutableStateFlow(1.0f)
    val bodyScale: StateFlow<Float> = _bodyScale.asStateFlow()

    private val _weather = MutableStateFlow(WeatherType.CERAH)
    val weather: StateFlow<WeatherType> = _weather.asStateFlow()

    private val _localUpdateTargetMillis = MutableStateFlow(System.currentTimeMillis() + 3_600_000L)
    val localUpdateTargetMillis: StateFlow<Long> = _localUpdateTargetMillis.asStateFlow()

    private val _localUpdateTitle = MutableStateFlow("Update Batulicin v2.0")
    val localUpdateTitle: StateFlow<String> = _localUpdateTitle.asStateFlow()

    private val _activeQuest = MutableStateFlow<QuestSpec?>(null)
    val activeQuest: StateFlow<QuestSpec?> = _activeQuest.asStateFlow()

    private val _gameMode = MutableStateFlow(GameMode.STORY)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    private val _isMultiplayerActive = MutableStateFlow(false)
    val isMultiplayerActive: StateFlow<Boolean> = _isMultiplayerActive.asStateFlow()

    init {
        soundEngine.start(viewModelScope)
        // Auto-claim incoming admin money grants
        viewModelScope.launch {
            repository.observeMyGrants(currentUserId)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                }
                .collect { grants: List<AdminGrant> ->
                    grants.forEach { grant ->
                        val res = repository.claimGrant(currentUserId, grant)
                        if (res.isSuccess) {
                            soundEngine.playCashSfx()
                            showToast("Admin mengirim uang +Rp ${formatRupiah(grant.amount)}!")
                        }
                    }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stop()
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun setGameMode(mode: GameMode) {
        _gameMode.value = mode
        _isMultiplayerActive.value = (mode == GameMode.MULTIPLAYER)
    }

    fun registerUsername(username: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.createInitialProfile(currentUserId, username, currentUserEmail)
            if (res.isSuccess) {
                onDone(true, null)
            } else {
                onDone(false, res.exceptionOrNull()?.message ?: "Gagal menyimpan username")
            }
        }
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        soundEngine.updateSettings(updated)
    }

    fun applyGraphicsPreset(preset: GraphicsPreset) {
        updateSettings {
            it.copy(
                preset = preset,
                lodDistanceMultiplier = preset.lodScale,
                shadowsEnabled = preset.shadows,
                weatherParticles = preset.weatherParticles
            )
        }
    }

    fun setRenderApi(api: RenderApiMode) {
        updateSettings { it.copy(renderApi = api) }
    }

    fun cycleRandomWeather() {
        val options = WeatherType.entries
        val next = options[(options.indexOf(_weather.value) + 1) % options.size]
        _weather.value = next
        showToast("Cuaca berubah: ${next.label}")
    }

    fun setWeather(w: WeatherType) {
        _weather.value = w
    }

    fun redeemCode(rawCode: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val code = rawCode.trim()
        val reward = GameCatalog.REDEEM_CODES[code]
        if (reward == null) {
            showToast("Kode redeem '$code' tidak valid!")
            return
        }
        if (profile.redeemedCodes.contains(code)) {
            showToast("Kode '$code' sudah pernah diklaim!")
            return
        }
        val newMoney = profile.money + reward
        val newCodes = profile.redeemedCodes + code
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("money" to newMoney, "redeemedCodes" to newCodes)
            )
            if (res.isSuccess) {
                soundEngine.playCashSfx()
                showToast("Redeem sukses! +Rp ${formatRupiah(reward)}")
            } else {
                showToast("Gagal klaim kode: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun selectBike(bikeId: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (!profile.ownedBikes.contains(bikeId)) {
            showToast("Motor belum terbuka! Selesaikan misi dulu.")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("selectedBikeId" to bikeId))
            showToast("Motor '${GameCatalog.getBike(bikeId).name}' dispawn!")
        }
    }

    fun buyFood(food: FoodItem, onNosRefill: () -> Unit) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < food.price) {
            showToast("Uang tidak cukup untuk membeli ${food.name}!")
            return
        }
        val maxHp = if (_godModeEnabled.value) 200L else 100L
        val newHp = (profile.hp + food.healHp).coerceAtMost(maxHp)
        val newMoney = profile.money - food.price
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("money" to newMoney, "hp" to newHp)
            )
            if (res.isSuccess) {
                if (food.refillNos) onNosRefill()
                soundEngine.playCashSfx()
                showToast("Makan ${food.name}! Darah sekarang $newHp")
            }
        }
    }

    fun buyLegalDocument(docType: String, cost: Long) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val already = when (docType) {
            "SIM" -> profile.hasSim
            "STNK" -> profile.hasStnk
            else -> profile.hasPajak
        }
        if (already) {
            showToast("$docType sudah aktif & lunas!")
            return
        }
        if (profile.money < cost) {
            showToast("Uang kurang! Butuh Rp ${formatRupiah(cost)} untuk $docType.")
            return
        }
        val field = when (docType) {
            "SIM" -> "hasSim"
            "STNK" -> "hasStnk"
            else -> "hasPajak"
        }
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money - cost), field to true)
            )
            if (res.isSuccess) {
                soundEngine.playCashSfx()
                showToast("$docType resmi diterbitkan! Aman dari tilang.")
            }
        }
    }

    fun payPoliceTicket(fine: Long) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (_godModeEnabled.value) {
            showToast("God Mode aktif: Polisi tidak berani menilang!")
            return
        }
        val newMoney = (profile.money - fine).coerceAtLeast(0L)
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to newMoney))
            showToast("KENA TILANG POLISI! Denda -Rp ${formatRupiah(fine)} (Beli SIM/STNK/Pajak di Samsat!)")
        }
    }

    fun updatePlayerHp(delta: Long) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (_godModeEnabled.value && delta < 0) return
        val newHp = (profile.hp + delta).coerceIn(0L, 200L)
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("hp" to newHp))
        }
    }

    fun applyBikeMod(
        bikeId: String,
        exhaust: ExhaustType,
        rim: RimType,
        paint: PaintType,
        engine: EngineType,
        nosInstalled: Boolean,
        tire: TireType,
        totalCost: Long
    ) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < totalCost && !_godModeEnabled.value) {
            showToast("Uang kurang Rp ${formatRupiah(totalCost - profile.money)}!")
            return
        }
        val mod = BikeMod(
            userId = currentUserId,
            bikeId = bikeId,
            exhaust = exhaust.name,
            rim = rim.name,
            paint = paint.name,
            engine = engine.name,
            nosInstalled = nosInstalled,
            tire = tire.name
        )
        viewModelScope.launch {
            val saveRes = repository.saveBikeMod(currentUserId, mod)
            if (saveRes.isSuccess) {
                if (totalCost > 0 && !_godModeEnabled.value) {
                    repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - totalCost)))
                }
                soundEngine.playCashSfx()
                showToast("Modifikasi motor dipasang! Detail 3D diperbarui.")
            } else {
                showToast("Gagal menyimpan modifikasi.")
            }
        }
    }

    fun startQuest(quest: QuestSpec) {
        _activeQuest.value = quest
        showToast("Misi dimulai: ${quest.title}")
    }

    fun completeQuest(quest: QuestSpec) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        _activeQuest.value = null

        val newMoney = profile.money + quest.rewardMoney
        val newBikes = (profile.ownedBikes + quest.rewardBikeId).distinct()
        val mainList = if (quest.isMain) (profile.completedMainQuests + quest.id).distinct() else profile.completedMainQuests
        val sideList = if (!quest.isMain) (profile.completedSideQuests + quest.id).distinct() else profile.completedSideQuests

        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to newMoney,
                    "ownedBikes" to newBikes,
                    "selectedBikeId" to quest.rewardBikeId,
                    "completedMainQuests" to mainList,
                    "completedSideQuests" to sideList
                )
            )
            if (res.isSuccess) {
                soundEngine.playCashSfx()
                val bikeName = GameCatalog.getBike(quest.rewardBikeId).name
                showToast("MISI SELESAI! +Rp ${formatRupiah(quest.rewardMoney)} & Motor Baru: $bikeName!")
            }
        }
    }

    fun cancelActiveQuest() {
        _activeQuest.value = null
    }

    // --- MOBILADOR & SUPERADMIN (K7ADMIN12) ---
    fun submitMobiladorCode(code: String): Boolean {
        if (code.trim().equals("K7ADMIN12", ignoreCase = true)) {
            _isSuperAdmin.value = true
            _godModeEnabled.value = true
            soundEngine.playCashSfx()
            showToast("SUPERADMIN K7ADMIN12 AKTIF! Tag [ADMIN] & God Mode menyala.")
            return true
        }
        return false
    }

    fun toggleGodMode(enabled: Boolean) {
        if (!_isSuperAdmin.value) return
        _godModeEnabled.value = enabled
        if (!enabled) _bodyScale.value = 1.0f
    }

    fun setBodyScale(scale: Float) {
        if (!_isSuperAdmin.value) return
        _bodyScale.value = scale.coerceIn(1.0f, 4.0f)
    }

    fun adminGrantMoneyByUsername(targetUsername: String, amount: Long) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (!_isSuperAdmin.value) return
        viewModelScope.launch {
            val res = repository.grantMoneyByUsername(profile.username, targetUsername, amount)
            if (res.isSuccess) {
                soundEngine.playCashSfx()
                showToast(res.getOrNull() ?: "Berhasil tambah uang!")
            } else {
                showToast("Gagal: ${res.exceptionOrNull()?.message ?: "Pastikan akun admin terdaftar"}")
            }
        }
    }

    fun setUpdateCountdown(title: String, hoursFromNow: Float) {
        if (!_isSuperAdmin.value) return
        val target = System.currentTimeMillis() + (hoursFromNow * 3_600_000f).toLong().coerceAtLeast(10_000L)
        _localUpdateTitle.value = title
        _localUpdateTargetMillis.value = target
        viewModelScope.launch {
            repository.updateWorldSchedule(title, target)
            showToast("Jadwal update diset: $title (${hoursFromNow} jam lagi)")
        }
    }

    fun syncMultiplayerPresence(
        x: Float,
        y: Float,
        z: Float,
        heading: Float,
        speedKmh: Float
    ) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (!_isMultiplayerActive.value) return
        val isVerifiedAdminEmail = currentUserEmail.equals("markidsbrothers@gmail.com", ignoreCase = true)
        viewModelScope.launch {
            repository.upsertPublicPresence(
                userId = currentUserId,
                username = profile.username,
                bikeId = profile.selectedBikeId,
                posX = x,
                posY = y,
                posZ = z,
                heading = heading,
                speedKmh = speedKmh,
                bodyScale = _bodyScale.value,
                online = true,
                canWriteAdminBadge = _isSuperAdmin.value && isVerifiedAdminEmail
            )
        }
    }

    suspend fun goOfflineBeforeSignOut() {
        repository.setOffline(currentUserId)
    }
}

fun formatRupiah(amount: Long): String {
    return "%,d".format(amount).replace(',', '.')
}

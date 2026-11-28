package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsPlayer
import com.example.data.BahanaPreferencesRepository
import com.example.data.BahanaUserPrefs
import com.example.data.ExcuseGeneratorRepository
import com.example.data.LocalComedyEngine
import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import com.example.model.PlatformHistoryEntry
import com.example.model.PlatformType
import com.example.model.PresetSituations
import com.example.model.SituationCategory
import com.example.model.SituationItem
import com.example.model.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "BahanaViewModel"

enum class AppScreen {
    CREATE,
    RESULTS,
    SAVED
}

enum class SavedSubTab {
    FAVOURITES,
    HISTORY,
    PLATFORMS
}

data class PlatformBrowserSession(
    val platform: PlatformType,
    val initialUrl: String,
    val initialTitle: String,
    val returnScreen: AppScreen
)

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Loading(val funMessage: String) : GenerationUiState
    data class Success(
        val cards: List<ExcuseCardData>,
        val isLocalFallback: Boolean
    ) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

data class RandomRouletteState(
    val isSpinning: Boolean = false,
    val previewSituation: String = "",
    val previewDrama: DramaLevel = DramaLevel.DRAMATIC,
    val previewPersonality: BahanaPersonality = BahanaPersonality.BOLLYWOOD_HERO,
    val previewLanguage: BahanaLanguage = BahanaLanguage.HINGLISH
)

data class BahanaUiState(
    val activeScreen: AppScreen = AppScreen.CREATE,
    val savedSubTab: SavedSubTab = SavedSubTab.FAVOURITES,
    val selectedPlatformFilter: PlatformType = PlatformType.GOOGLE,
    val activeBrowserSession: PlatformBrowserSession? = null,
    val selectedCategory: SituationCategory = SituationCategory.STUDENT_LIFE,
    val selectedSituation: SituationItem = PresetSituations.all.first(),
    val customSituationText: String = "",
    val useCustomSituation: Boolean = false,
    val customInputError: String? = null,
    val searchQuery: String = "",
    val dramaLevel: DramaLevel = DramaLevel.DRAMATIC,
    val personality: BahanaPersonality = BahanaPersonality.BOLLYWOOD_HERO,
    val language: BahanaLanguage = BahanaLanguage.HINGLISH,
    val isHonestMode: Boolean = false,
    val generationState: GenerationUiState = GenerationUiState.Idle,
    val regeneratingCardId: String? = null,
    val rouletteState: RandomRouletteState = RandomRouletteState(),
    val scrollToStudioSignal: Int = 0,
    val capturedPhotoUri: String? = null,
    val showPhotoStudio: Boolean = false
)

class BahanaViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = ExcuseGeneratorRepository()
    private val localEngine = LocalComedyEngine()
    private val prefsRepo = BahanaPreferencesRepository(application.applicationContext)
    val soundPlayer = SoundEffectsPlayer()

    val userPrefs: StateFlow<BahanaUserPrefs> = prefsRepo.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BahanaUserPrefs()
    )

    private val _uiState = MutableStateFlow(BahanaUiState())
    val uiState: StateFlow<BahanaUiState> = _uiState.asStateFlow()

    private val sessionAvoidList = mutableListOf<String>()
    private var generationJob: Job? = null
    private var hasInitializedLanguageFromPrefs = false

    init {
        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                soundPlayer.isEnabled = prefs.soundEffectsEnabled
                if (!hasInitializedLanguageFromPrefs) {
                    hasInitializedLanguageFromPrefs = true
                    _uiState.update { it.copy(language = prefs.defaultLanguage) }
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                activeScreen = screen,
                activeBrowserSession = null
            )
        }
    }

    fun openFavourites() {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                activeScreen = AppScreen.SAVED,
                savedSubTab = SavedSubTab.FAVOURITES,
                activeBrowserSession = null
            )
        }
    }

    fun openPlatformHistory(platform: PlatformType) {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                activeScreen = AppScreen.SAVED,
                savedSubTab = SavedSubTab.PLATFORMS,
                selectedPlatformFilter = platform,
                activeBrowserSession = null
            )
        }
    }

    fun selectSavedSubTab(tab: SavedSubTab) {
        soundPlayer.playTap()
        _uiState.update { it.copy(savedSubTab = tab) }
    }

    fun selectPlatformFilter(platform: PlatformType) {
        soundPlayer.playTap()
        _uiState.update { it.copy(selectedPlatformFilter = platform) }
    }

    fun openPlatformBrowser(
        platform: PlatformType,
        url: String,
        title: String
    ) {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                activeBrowserSession = PlatformBrowserSession(
                    platform = platform,
                    initialUrl = url,
                    initialTitle = title,
                    returnScreen = it.activeScreen
                )
            )
        }
        recordPlatformHistory(platform, title, url)
    }

    fun switchBrowserPlatform(platform: PlatformType, url: String, title: String) {
        soundPlayer.playTap()
        _uiState.update { current ->
            val returnTarget = current.activeBrowserSession?.returnScreen ?: current.activeScreen
            current.copy(
                activeBrowserSession = PlatformBrowserSession(
                    platform = platform,
                    initialUrl = url,
                    initialTitle = title,
                    returnScreen = returnTarget
                )
            )
        }
        recordPlatformHistory(platform, title, url)
    }

    fun closePlatformBrowser() {
        soundPlayer.playTap()
        _uiState.update { current ->
            val targetScreen = current.activeBrowserSession?.returnScreen ?: current.activeScreen
            current.copy(
                activeScreen = targetScreen,
                activeBrowserSession = null
            )
        }
    }

    fun onPhotoCaptured(uriString: String, label: String = "Bahana Proof Photo 📷") {
        soundPlayer.playSuccessChime()
        _uiState.update {
            it.copy(
                capturedPhotoUri = uriString,
                showPhotoStudio = true
            )
        }
        recordPlatformHistory(PlatformType.CAMERA, label, uriString)
    }

    fun openPhotoStudio(uriString: String? = null) {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                capturedPhotoUri = uriString ?: it.capturedPhotoUri,
                showPhotoStudio = true
            )
        }
    }

    fun closePhotoStudio() {
        soundPlayer.playTap()
        _uiState.update { it.copy(showPhotoStudio = false) }
    }

    fun clearCapturedPhoto() {
        soundPlayer.playTap()
        _uiState.update { it.copy(capturedPhotoUri = null, showPhotoStudio = false) }
    }

    fun recordPlatformHistory(platform: PlatformType, title: String, detail: String) {
        if (detail.isBlank()) return
        viewModelScope.launch {
            prefsRepo.addPlatformHistoryEntry(
                PlatformHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    platform = platform,
                    title = title.ifBlank { platform.displayName },
                    detail = detail
                )
            )
        }
    }

    fun clearPlatformHistory(platform: PlatformType?) {
        soundPlayer.playTap()
        viewModelScope.launch {
            prefsRepo.clearPlatformHistory(platform)
        }
    }

    fun removePlatformHistoryEntry(entryId: String) {
        soundPlayer.playTap()
        viewModelScope.launch {
            prefsRepo.removePlatformHistoryEntry(entryId)
        }
    }

    fun triggerScrollToStudio() {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                activeScreen = AppScreen.CREATE,
                activeBrowserSession = null,
                scrollToStudioSignal = it.scrollToStudioSignal + 1
            )
        }
    }

    fun selectCategory(category: SituationCategory) {
        soundPlayer.playTap()
        val firstInCat = PresetSituations.all.first { it.category == category }
        _uiState.update {
            it.copy(
                selectedCategory = category,
                selectedSituation = firstInCat,
                useCustomSituation = false,
                customInputError = null
            )
        }
    }

    fun selectSituation(situation: SituationItem) {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                selectedCategory = situation.category,
                selectedSituation = situation,
                useCustomSituation = false,
                customInputError = null
            )
        }
    }

    fun updateCustomSituationText(text: String) {
        _uiState.update {
            it.copy(
                customSituationText = text,
                useCustomSituation = text.isNotBlank(),
                customInputError = null
            )
        }
    }

    fun activateCustomMode(active: Boolean) {
        soundPlayer.playTap()
        _uiState.update {
            it.copy(
                useCustomSituation = active,
                customInputError = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectDramaLevel(level: DramaLevel) {
        soundPlayer.playTap()
        _uiState.update { it.copy(dramaLevel = level) }
    }

    fun selectPersonality(personality: BahanaPersonality) {
        soundPlayer.playTap()
        _uiState.update { it.copy(personality = personality) }
    }

    fun selectLanguage(language: BahanaLanguage) {
        soundPlayer.playTap()
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch { prefsRepo.setDefaultLanguage(language) }
    }

    fun toggleHonestMode(enabled: Boolean) {
        soundPlayer.playTap()
        _uiState.update { it.copy(isHonestMode = enabled) }
    }

    fun generateExcuses(forceLocalFallback: Boolean = false) {
        val state = _uiState.value
        val trimmedCustom = state.customSituationText.trim()
        val activeSituation = if (state.useCustomSituation && trimmedCustom.isNotEmpty()) {
            if (trimmedCustom.length < 3) {
                _uiState.update {
                    it.copy(
                        customInputError = "Thoda aur detail likho (e.g. 'Late ho gaya') ya card chuno!"
                    )
                }
                return
            }
            trimmedCustom
        } else {
            // If user tapped custom box without typing anything, gracefully use selected preset
            if (state.useCustomSituation && trimmedCustom.isEmpty()) {
                _uiState.update { it.copy(useCustomSituation = false, customInputError = null) }
            }
            state.selectedSituation.title
        }

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            val loadingSteps = if (state.isHonestMode) {
                listOf(
                    "Sach ko comedy filter laga rahe hain... 😇",
                    "Mummy-papa friendly phrasing check ho rahi hai...",
                    "Clean bowled confession ready ho raha hai..."
                )
            } else {
                listOf(
                    "Desi Bahana Committee baith rahi hai... 😂",
                    "Bollywood plot twists mix ho rahe hain... 🎬",
                    "Alibi proof-read ho raha hai... ⚖️",
                    "Cosmic clearance aa rahi hai... 🚀"
                )
            }

            _uiState.update {
                it.copy(
                    activeScreen = AppScreen.RESULTS,
                    activeBrowserSession = null,
                    generationState = GenerationUiState.Loading(loadingSteps.first())
                )
            }

            val tickerJob = launch {
                var idx = 1
                while (true) {
                    delay(1_100L)
                    _uiState.update { current ->
                        if (current.generationState is GenerationUiState.Loading) {
                            current.copy(
                                generationState = GenerationUiState.Loading(
                                    loadingSteps[idx % loadingSteps.size]
                                )
                            )
                        } else current
                    }
                    idx++
                }
            }

            var usedInstantMode = forceLocalFallback
            val cards = try {
                if (forceLocalFallback) {
                    delay(220L)
                    localEngine.generateLocalExcuses(
                        situation = activeSituation,
                        dramaLevel = state.dramaLevel,
                        personality = state.personality,
                        language = state.language,
                        isHonestMode = state.isHonestMode,
                        count = 5
                    )
                } else {
                    aiRepository.generateExcuses(
                        situation = activeSituation,
                        dramaLevel = state.dramaLevel,
                        personality = state.personality,
                        language = state.language,
                        isHonestMode = state.isHonestMode,
                        count = 5,
                        recentAvoidList = sessionAvoidList
                    )
                }
            } catch (e: CancellationException) {
                tickerJob.cancel()
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Primary writer unavailable, generating with Instant Comedy Engine", e)
                usedInstantMode = true
                localEngine.generateLocalExcuses(
                    situation = activeSituation,
                    dramaLevel = state.dramaLevel,
                    personality = state.personality,
                    language = state.language,
                    isHonestMode = state.isHonestMode,
                    count = 5
                )
            }

            tickerJob.cancel()
            cards.forEach { card ->
                sessionAvoidList.add(0, "${card.title}: ${card.excuseText.take(80)}")
            }
            if (sessionAvoidList.size > 30) {
                sessionAvoidList.subList(30, sessionAvoidList.size).clear()
            }

            prefsRepo.addToHistory(cards)
            soundPlayer.playSuccessChime()

            _uiState.update {
                it.copy(
                    generationState = GenerationUiState.Success(
                        cards = cards,
                        isLocalFallback = usedInstantMode
                    )
                )
            }
        }
    }

    fun regenerateSingleCard(targetCard: ExcuseCardData) {
        val currentSuccess = _uiState.value.generationState as? GenerationUiState.Success ?: return
        if (_uiState.value.regeneratingCardId != null) return

        viewModelScope.launch {
            soundPlayer.playTap()
            _uiState.update { it.copy(regeneratingCardId = targetCard.id) }
            try {
                val avoid = (sessionAvoidList + currentSuccess.cards.map { "${it.title}: ${it.excuseText.take(70)}" })
                    .distinct()
                    .take(25)

                val replacementList = if (currentSuccess.isLocalFallback) {
                    delay(180L)
                    localEngine.generateLocalExcuses(
                        situation = targetCard.situationTitle,
                        dramaLevel = targetCard.dramaLevel,
                        personality = _uiState.value.personality,
                        language = targetCard.language,
                        isHonestMode = targetCard.isHonestMode,
                        count = 1
                    )
                } else {
                    try {
                        aiRepository.generateExcuses(
                            situation = targetCard.situationTitle,
                            dramaLevel = targetCard.dramaLevel,
                            personality = _uiState.value.personality,
                            language = targetCard.language,
                            isHonestMode = targetCard.isHonestMode,
                            count = 1,
                            recentAvoidList = avoid
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        localEngine.generateLocalExcuses(
                            situation = targetCard.situationTitle,
                            dramaLevel = targetCard.dramaLevel,
                            personality = _uiState.value.personality,
                            language = targetCard.language,
                            isHonestMode = targetCard.isHonestMode,
                            count = 1
                        )
                    }
                }

                val newCard = replacementList.firstOrNull()
                if (newCard != null) {
                    sessionAvoidList.add(0, "${newCard.title}: ${newCard.excuseText.take(80)}")
                    prefsRepo.addToHistory(listOf(newCard))
                    soundPlayer.playSuccessChime()
                    _uiState.update { state ->
                        val latest = state.generationState as? GenerationUiState.Success
                        if (latest != null) {
                            val updated = latest.cards.map {
                                if (it.id == targetCard.id) newCard else it
                            }
                            state.copy(
                                generationState = latest.copy(cards = updated),
                                regeneratingCardId = null
                            )
                        } else {
                            state.copy(regeneratingCardId = null)
                        }
                    }
                } else {
                    _uiState.update { it.copy(regeneratingCardId = null) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Single card regeneration failed", e)
                _uiState.update { it.copy(regeneratingCardId = null) }
            }
        }
    }

    fun launchRandomMode() {
        if (_uiState.value.rouletteState.isSpinning) return

        viewModelScope.launch {
            val allSituations = PresetSituations.all
            val dramas = DramaLevel.entries
            val personalities = BahanaPersonality.concretePersonalities()
            val languages = BahanaLanguage.entries

            _uiState.update {
                it.copy(
                    rouletteState = RandomRouletteState(isSpinning = true)
                )
            }

            repeat(8) { step ->
                soundPlayer.playRouletteTick()
                _uiState.update {
                    it.copy(
                        rouletteState = RandomRouletteState(
                            isSpinning = true,
                            previewSituation = allSituations.random().title,
                            previewDrama = dramas.random(),
                            previewPersonality = personalities.random(),
                            previewLanguage = languages.random()
                        )
                    )
                }
                delay(60L + (step * 8L))
            }

            val finalSituation = allSituations.random()
            val finalDrama = dramas.random()
            val finalPersonality = personalities.random()
            val finalLanguage = languages.random()

            _uiState.update {
                it.copy(
                    selectedCategory = finalSituation.category,
                    selectedSituation = finalSituation,
                    useCustomSituation = false,
                    customInputError = null,
                    dramaLevel = finalDrama,
                    personality = finalPersonality,
                    language = finalLanguage,
                    rouletteState = RandomRouletteState(
                        isSpinning = false,
                        previewSituation = finalSituation.title,
                        previewDrama = finalDrama,
                        previewPersonality = finalPersonality,
                        previewLanguage = finalLanguage
                    )
                )
            }
            generateExcuses(forceLocalFallback = false)
        }
    }

    fun toggleFavourite(card: ExcuseCardData) {
        soundPlayer.playTap()
        viewModelScope.launch {
            prefsRepo.toggleFavourite(card)
        }
    }

    fun clearHistory() {
        soundPlayer.playTap()
        viewModelScope.launch {
            prefsRepo.clearHistory()
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        soundPlayer.isEnabled = enabled
        if (enabled) soundPlayer.playSuccessChime()
        viewModelScope.launch {
            prefsRepo.setSoundEffectsEnabled(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        soundPlayer.playTap()
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}

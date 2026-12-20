package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroAudioEngine
import com.example.data.ProgressRepository
import com.example.data.SavedProgress
import com.example.game.GameEngine
import com.example.game.GamePhase
import com.example.game.GameSnapshot
import com.example.game.InputState
import com.example.game.LevelCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppScreen { TITLE, LEVEL_SELECT, PLAYING }

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = ProgressRepository(application)
    val audio = RetroAudioEngine()

    private val _screen = MutableStateFlow(AppScreen.TITLE)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _progress = MutableStateFlow(SavedProgress())
    val progress: StateFlow<SavedProgress> = _progress.asStateFlow()

    val engine = GameEngine(
        audio = audio,
        onDeath = {
            viewModelScope.launch { repo.recordDeath() }
        },
        onLevelClear = { level, deaths ->
            viewModelScope.launch { repo.markLevelComplete(level, deaths) }
        },
        onBossVictory = { deaths ->
            viewModelScope.launch { repo.markLevelComplete(LevelCatalog.TOTAL_LEVELS, deaths) }
        },
        onVibrate = { heavy -> triggerHaptic(heavy) }
    )

    private val _snapshot = MutableStateFlow(engine.snapshot())
    val snapshot: StateFlow<GameSnapshot> = _snapshot.asStateFlow()

    // Separate input flags for touch vs hardware keyboard so neither overrides the other
    private var touchLeft = false
    private var touchRight = false
    private var touchJump = false

    private var keyLeft = false
    private var keyRight = false
    private var keyJump = false

    private var pendingJumpJustPressed = false

    init {
        viewModelScope.launch {
            repo.progressFlow.collect { saved ->
                _progress.value = saved
                audio.sfxEnabled = saved.sfxEnabled
                audio.bgmEnabled = saved.bgmEnabled
                engine.totalDeaths = saved.totalDeaths
            }
        }
    }

    fun stepFrame(dt: Float) {
        if (_screen.value != AppScreen.PLAYING) return
        val input = InputState(
            left = touchLeft || keyLeft,
            right = touchRight || keyRight,
            jumpHeld = touchJump || keyJump,
            jumpJustPressed = pendingJumpJustPressed
        )
        pendingJumpJustPressed = false
        engine.step(dt, input)
        _snapshot.value = engine.snapshot()
    }

    fun openLevelSelect() {
        audio.playClick()
        clearInputs()
        _screen.value = AppScreen.LEVEL_SELECT
    }

    fun goToTitle() {
        audio.playClick()
        clearInputs()
        audio.startMusic(bossMode = false)
        _screen.value = AppScreen.TITLE
    }

    fun playLevel(levelNumber: Int) {
        audio.playClick()
        val safeLevel = levelNumber.coerceIn(1, LevelCatalog.TOTAL_LEVELS)
        clearInputs()
        engine.loadLevel(safeLevel, resetDeaths = true)
        _snapshot.value = engine.snapshot()
        _screen.value = AppScreen.PLAYING
        audio.startMusic(bossMode = safeLevel == 50 || safeLevel == LevelCatalog.TOTAL_LEVELS)
        viewModelScope.launch { repo.setLastPlayedLevel(safeLevel) }
    }

    fun restartLevel() {
        audio.playClick()
        clearInputs()
        engine.resetAttempt()
        _snapshot.value = engine.snapshot()
    }

    fun nextLevel() {
        val next = (engine.currentLevel.number + 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS)
        playLevel(next)
    }

    fun togglePause() {
        if (_screen.value != AppScreen.PLAYING) return
        audio.playClick()
        val nowPaused = engine.phase != GamePhase.PAUSED
        if (nowPaused) clearInputs()
        engine.setPaused(nowPaused)
        _snapshot.value = engine.snapshot()
    }

    fun setTouchLeft(pressed: Boolean) {
        touchLeft = pressed
    }

    fun setTouchRight(pressed: Boolean) {
        touchRight = pressed
    }

    fun setTouchJump(pressed: Boolean) {
        if (pressed && !touchJump && !keyJump) {
            pendingJumpJustPressed = true
        }
        touchJump = pressed
    }

    fun setKeyLeft(pressed: Boolean) {
        keyLeft = pressed
    }

    fun setKeyRight(pressed: Boolean) {
        keyRight = pressed
    }

    fun setKeyJump(pressed: Boolean) {
        if (pressed && !keyJump && !touchJump) {
            pendingJumpJustPressed = true
        }
        keyJump = pressed
    }

    fun toggleSfx() {
        val next = !_progress.value.sfxEnabled
        audio.sfxEnabled = next
        if (next) audio.playClick()
        viewModelScope.launch { repo.setSfxEnabled(next) }
    }

    fun toggleBgm() {
        val next = !_progress.value.bgmEnabled
        audio.bgmEnabled = next
        audio.playClick()
        viewModelScope.launch { repo.setBgmEnabled(next) }
    }

    fun toggleOrientation() {
        val next = !_progress.value.landscapeMode
        audio.playClick()
        _progress.value = _progress.value.copy(landscapeMode = next)
        viewModelScope.launch { repo.setLandscapeMode(next) }
    }

    fun resetProgress() {
        audio.playClick()
        viewModelScope.launch { repo.resetAll() }
    }

    fun onAppPause() {
        clearInputs()
        audio.pauseMusic()
        if (_screen.value == AppScreen.PLAYING && engine.phase == GamePhase.PLAYING) {
            engine.setPaused(true)
            _snapshot.value = engine.snapshot()
        }
    }

    fun onAppResume() {
        audio.resumeMusic()
    }

    private fun clearInputs() {
        touchLeft = false
        touchRight = false
        touchJump = false
        keyLeft = false
        keyRight = false
        keyJump = false
        pendingJumpJustPressed = false
    }

    private fun triggerHaptic(heavy: Boolean) {
        try {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createOneShot(
                        if (heavy) 55L else 18L,
                        if (heavy) VibrationEffect.DEFAULT_AMPLITUDE else 80
                    )
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(if (heavy) 55L else 18L)
                }
            }
        } catch (_: Throwable) {
            // Safe ignore if vibrator unavailable
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}

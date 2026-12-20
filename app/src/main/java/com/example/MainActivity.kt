package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GamePhase
import com.example.ui.AppScreen
import com.example.ui.GameScreen
import com.example.ui.GameViewModel
import com.example.ui.LevelSelectScreen
import com.example.ui.TitleScreen
import com.example.ui.theme.TrapDevilTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.decorView.post { hideSystemBars() }

        setContent {
            TrapDevilTheme {
                val screen by viewModel.screen.collectAsStateWithLifecycle()
                val progress by viewModel.progress.collectAsStateWithLifecycle()
                val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.audio.startMusic(bossMode = false)
                }

                LaunchedEffect(progress.landscapeMode) {
                    val target = if (progress.landscapeMode) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    }
                    if (requestedOrientation != target) {
                        try {
                            requestedOrientation = target
                        } catch (_: Throwable) {
                            // Ignore on devices that disallow orientation changes
                        }
                    }
                    window.decorView.post { hideSystemBars() }
                }

                LaunchedEffect(screen) {
                    if (screen == AppScreen.PLAYING) {
                        var lastNanos = 0L
                        while (true) {
                            val frameNanos = withFrameNanos { it }
                            if (lastNanos == 0L) {
                                lastNanos = frameNanos
                                continue
                            }
                            val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                            lastNanos = frameNanos
                            viewModel.stepFrame(dt)
                        }
                    }
                }

                when (screen) {
                    AppScreen.TITLE -> TitleScreen(
                        progress = progress,
                        onPlay = {
                            val lvl = if (progress.unlockedLevel > 1) progress.lastPlayedLevel else 1
                            viewModel.playLevel(lvl)
                        },
                        onOpenLevels = { viewModel.openLevelSelect() },
                        onToggleSfx = { viewModel.toggleSfx() },
                        onToggleBgm = { viewModel.toggleBgm() },
                        onToggleOrientation = { viewModel.toggleOrientation() }
                    )

                    AppScreen.LEVEL_SELECT -> LevelSelectScreen(
                        progress = progress,
                        onSelectLevel = { lvl -> viewModel.playLevel(lvl) },
                        onBack = { viewModel.goToTitle() },
                        onResetProgress = { viewModel.resetProgress() }
                    )

                    AppScreen.PLAYING -> GameScreen(
                        snapshot = snapshot,
                        progress = progress,
                        onTouchLeft = { viewModel.setTouchLeft(it) },
                        onTouchRight = { viewModel.setTouchRight(it) },
                        onTouchJump = { viewModel.setTouchJump(it) },
                        onPauseToggle = { viewModel.togglePause() },
                        onRestart = { viewModel.restartLevel() },
                        onNextLevel = { viewModel.nextLevel() },
                        onBackToLevels = { viewModel.openLevelSelect() },
                        onToggleSfx = { viewModel.toggleSfx() },
                        onToggleBgm = { viewModel.toggleBgm() },
                        onToggleOrientation = { viewModel.toggleOrientation() }
                    )
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event?.repeatCount == 0 && viewModel.screen.value == AppScreen.PLAYING) {
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                    viewModel.setKeyLeft(true); return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                    viewModel.setKeyRight(true); return true
                }
                KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> {
                    if (viewModel.engine.phase == GamePhase.LEVEL_CLEAR) {
                        viewModel.nextLevel()
                    } else {
                        viewModel.setKeyJump(true)
                    }
                    return true
                }
                KeyEvent.KEYCODE_R -> {
                    viewModel.restartLevel(); return true
                }
                KeyEvent.KEYCODE_P, KeyEvent.KEYCODE_ESCAPE -> {
                    viewModel.togglePause(); return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> {
                viewModel.setKeyLeft(false); return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> {
                viewModel.setKeyRight(false); return true
            }
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> {
                viewModel.setKeyJump(false); return true
            }
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        viewModel.onAppResume()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        try {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } catch (_: Throwable) {
            // Safe ignore if window insets controller unavailable
        }
    }
}

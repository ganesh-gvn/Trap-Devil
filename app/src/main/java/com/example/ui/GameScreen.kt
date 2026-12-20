package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.SavedProgress
import com.example.game.GameCanvas
import com.example.game.GamePhase
import com.example.game.GameSnapshot
import com.example.game.LevelCatalog
import com.example.ui.theme.DeepEspresso
import com.example.ui.theme.DevilCoral
import com.example.ui.theme.EmberGold
import com.example.ui.theme.MutedRose
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.PressStartFont
import com.example.ui.theme.SilkscreenFont
import com.example.ui.theme.SoftBlack
import com.example.ui.theme.VictoryMint
import com.example.ui.theme.WarmCream

@Composable
fun GameScreen(
    snapshot: GameSnapshot,
    progress: SavedProgress,
    onTouchLeft: (Boolean) -> Unit,
    onTouchRight: (Boolean) -> Unit,
    onTouchJump: (Boolean) -> Unit,
    onPauseToggle: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onBackToLevels: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleOrientation: () -> Unit
) {
    val context = LocalContext.current
    val pixelTypeface = remember(context) {
        try {
            ResourcesCompat.getFont(context, R.font.press_start_2p)
        } catch (_: Throwable) {
            null
        }
    }

    BackHandler {
        if (snapshot.phase == GamePhase.PAUSED) onPauseToggle()
        else onBackToLevels()
    }

    // Full-screen edge-to-edge game canvas with floating HUD & tactile corner controls
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepEspresso)
    ) {
        val isLandscape = maxWidth > maxHeight
        GameCanvas(
            snapshot = snapshot,
            pixelTypeface = pixelTypeface,
            modifier = Modifier.fillMaxSize()
        )

        // Floating top HUD bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (isLandscape) 8.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GameTopHud(
                snapshot = snapshot,
                progress = progress,
                compact = isLandscape,
                onPause = onPauseToggle,
                onRestart = onRestart,
                onToggleSfx = onToggleSfx,
                onToggleBgm = onToggleBgm,
                onToggleOrientation = onToggleOrientation,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SoftBlack.copy(alpha = 0.62f)
                ) {
                    Text(
                        text = snapshot.level.title,
                        fontFamily = SilkscreenFont,
                        fontSize = 11.sp,
                        color = WarmCream,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (snapshot.controlsReversed) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SoftBlack.copy(alpha = 0.80f),
                        modifier = Modifier.border(1.5.dp, EmberGold, RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = "L↔R REVERSED!",
                            fontFamily = PressStartFont,
                            fontSize = 8.sp,
                            color = EmberGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (snapshot.gravityFlipped) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SoftBlack.copy(alpha = 0.80f),
                        modifier = Modifier.border(1.5.dp, Color(0xFF56CFE1), RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = "GRAVITY UP",
                            fontFamily = PressStartFont,
                            fontSize = 8.sp,
                            color = Color(0xFF56CFE1),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Bottom floating tactile controls (positioned cleanly over the lower wall in portrait, corners in landscape)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = if (isLandscape) 20.dp else 16.dp,
                    end = if (isLandscape) 24.dp else 18.dp,
                    bottom = if (isLandscape) 14.dp else 30.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            ArcadeMovePad(
                onLeft = onTouchLeft,
                onRight = onTouchRight,
                reversed = snapshot.controlsReversed,
                translucent = isLandscape
            )

            ArcadeJumpButton(
                jumpsLeft = snapshot.player.jumpsLeft,
                onJump = onTouchJump,
                translucent = isLandscape
            )
        }

        // Overlays: Pause, Level Clear, Boss Victory
        when (snapshot.phase) {
            GamePhase.PAUSED -> PauseOverlay(
                levelNumber = snapshot.level.number,
                landscapeMode = progress.landscapeMode,
                onResume = onPauseToggle,
                onRestart = onRestart,
                onRotate = onToggleOrientation,
                onLevels = onBackToLevels
            )
            GamePhase.LEVEL_CLEAR -> LevelClearOverlay(
                snapshot = snapshot,
                onNext = onNextLevel,
                onRestart = onRestart,
                onLevels = onBackToLevels
            )
            GamePhase.BOSS_VICTORY -> BossVictoryOverlay(
                levelDeaths = snapshot.levelDeaths,
                totalDeaths = snapshot.totalDeaths,
                onPlayAgain = onRestart,
                onLevels = onBackToLevels
            )
            else -> {}
        }
    }
}

@Composable
private fun GameTopHud(
    snapshot: GameSnapshot,
    progress: SavedProgress,
    compact: Boolean,
    onPause: () -> Unit,
    onRestart: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleOrientation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HudIconPill(
                onClick = onPause,
                testTag = "hud_pause_button"
            ) {
                Icon(Icons.Default.Pause, contentDescription = "Pause", tint = WarmCream)
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SoftBlack.copy(alpha = 0.78f),
                modifier = Modifier.border(2.dp, PanelBorder, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "LVL ${snapshot.level.number}",
                        fontFamily = PressStartFont,
                        fontSize = if (compact) 10.sp else 11.sp,
                        color = EmberGold
                    )
                    Text(text = "•", color = MutedRose)
                    Icon(
                        imageVector = Icons.Default.SentimentVeryDissatisfied,
                        contentDescription = "Deaths",
                        tint = DevilCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${snapshot.levelDeaths}",
                        fontFamily = PressStartFont,
                        fontSize = if (compact) 10.sp else 11.sp,
                        color = WarmCream
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HudIconPill(
                onClick = onToggleOrientation,
                testTag = "hud_rotate_button"
            ) {
                Icon(
                    imageVector = Icons.Default.ScreenRotation,
                    contentDescription = if (progress.landscapeMode) "Switch to Portrait" else "Switch to Landscape",
                    tint = EmberGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            HudIconPill(
                onClick = onToggleSfx,
                testTag = "hud_sfx_button"
            ) {
                Icon(
                    imageVector = if (progress.sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = "Toggle SFX",
                    tint = if (progress.sfxEnabled) EmberGold else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (!compact) {
                HudIconPill(
                    onClick = onToggleBgm,
                    testTag = "hud_bgm_button"
                ) {
                    Icon(
                        imageVector = if (progress.bgmEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        contentDescription = "Toggle Music",
                        tint = if (progress.bgmEnabled) EmberGold else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            HudIconPill(
                onClick = onRestart,
                testTag = "hud_restart_button"
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Restart level",
                    tint = DevilCoral
                )
            }
        }
    }
}

@Composable
private fun HudIconPill(
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SoftBlack.copy(alpha = 0.78f),
        modifier = Modifier.border(2.dp, PanelBorder, RoundedCornerShape(8.dp))
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag)
        ) {
            content()
        }
    }
}

@Composable
private fun ArcadeMovePad(
    onLeft: (Boolean) -> Unit,
    onRight: (Boolean) -> Unit,
    reversed: Boolean,
    translucent: Boolean
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var leftDown by remember { mutableStateOf(false) }
    var rightDown by remember { mutableStateOf(false) }

    val padBg = if (translucent) SoftBlack.copy(alpha = 0.45f) else SoftBlack.copy(alpha = 0.76f)
    val activeBg = if (reversed) EmberGold else DevilCoral

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .onSizeChanged { boxSize = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = boxSize.width.toFloat().coerceAtLeast(1f)
                        var l = false
                        var r = false
                        for (change in event.changes) {
                            if (change.pressed) {
                                if (change.position.x < w * 0.5f) l = true else r = true
                            }
                        }
                        if (l != leftDown) {
                            leftDown = l
                            onLeft(l)
                        }
                        if (r != rightDown) {
                            rightDown = r
                            onRight(r)
                        }
                        if (!event.changes.any { it.pressed }) break
                    }
                }
            }
            .testTag("control_move_pad")
    ) {
        Box(
            modifier = Modifier
                .size(width = 86.dp, height = 78.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (leftDown) activeBg else padBg)
                .border(3.dp, if (leftDown) WarmCream else PanelBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.label_left),
                tint = if (leftDown) SoftBlack else WarmCream,
                modifier = Modifier.size(34.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(width = 86.dp, height = 78.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (rightDown) activeBg else padBg)
                .border(3.dp, if (rightDown) WarmCream else PanelBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.label_right),
                tint = if (rightDown) SoftBlack else WarmCream,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun ArcadeJumpButton(
    jumpsLeft: Int,
    onJump: (Boolean) -> Unit,
    translucent: Boolean
) {
    var down by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(2) { idx ->
                val lit = idx < jumpsLeft
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (lit) EmberGold else SoftBlack.copy(alpha = 0.6f))
                        .border(1.5.dp, SoftBlack, CircleShape)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(
                    when {
                        down -> EmberGold
                        translucent -> DevilCoral.copy(alpha = 0.62f)
                        else -> DevilCoral.copy(alpha = 0.92f)
                    }
                )
                .border(4.dp, if (down) WarmCream else SoftBlack, CircleShape)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.any { it.pressed }
                            if (pressed != down) {
                                down = pressed
                                onJump(pressed)
                            }
                            if (!pressed) break
                        }
                    }
                }
                .testTag("control_jump_button"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = stringResource(R.string.label_jump),
                    tint = SoftBlack,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = if (jumpsLeft == 1) "2X" else "JUMP",
                    fontFamily = PressStartFont,
                    fontSize = 8.sp,
                    color = SoftBlack
                )
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    levelNumber: Int,
    landscapeMode: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onRotate: () -> Unit,
    onLevels: () -> Unit
) {
    OverlayCard {
        Text(
            text = stringResource(R.string.label_paused),
            fontFamily = PressStartFont,
            fontSize = 20.sp,
            color = EmberGold
        )
        Text(
            text = "LEVEL $levelNumber",
            fontFamily = SilkscreenFont,
            fontSize = 14.sp,
            color = MutedRose
        )
        Spacer(modifier = Modifier.height(6.dp))
        OverlayButton(stringResource(R.string.action_resume), EmberGold, SoftBlack, "pause_resume_button", onResume)
        OverlayButton(stringResource(R.string.action_restart), DevilCoral, SoftBlack, "pause_restart_button", onRestart)
        OverlayButton(
            text = if (landscapeMode) "PORTRAIT MODE" else "LANDSCAPE MODE",
            bg = PanelSurface,
            fg = EmberGold,
            testTag = "pause_rotate_button",
            onClick = onRotate
        )
        OverlayButton(stringResource(R.string.action_levels), PanelSurface, WarmCream, "pause_levels_button", onLevels)
    }
}

@Composable
private fun LevelClearOverlay(
    snapshot: GameSnapshot,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onLevels: () -> Unit
) {
    val flawless = snapshot.levelDeaths == 0
    OverlayCard {
        if (flawless) {
            Icon(Icons.Default.Star, contentDescription = "Flawless", tint = EmberGold, modifier = Modifier.size(36.dp))
        }
        Text(
            text = if (flawless) "FLAWLESS!" else stringResource(R.string.label_level_clear),
            fontFamily = PressStartFont,
            fontSize = 18.sp,
            color = if (flawless) EmberGold else VictoryMint
        )
        Text(
            text = "LVL ${snapshot.level.number} • ${snapshot.levelDeaths} DEATHS",
            fontFamily = SilkscreenFont,
            fontSize = 13.sp,
            color = WarmCream
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (snapshot.level.number < LevelCatalog.TOTAL_LEVELS) {
            OverlayButton(stringResource(R.string.action_next_level), VictoryMint, SoftBlack, "clear_next_button", onNext)
        }
        OverlayButton("REPLAY", PanelSurface, WarmCream, "clear_replay_button", onRestart)
        OverlayButton(stringResource(R.string.action_levels), PanelSurface, MutedRose, "clear_levels_button", onLevels)
    }
}

@Composable
private fun BossVictoryOverlay(
    levelDeaths: Int,
    totalDeaths: Int,
    onPlayAgain: () -> Unit,
    onLevels: () -> Unit
) {
    OverlayCard {
        Icon(Icons.Default.Star, contentDescription = "Victory", tint = EmberGold, modifier = Modifier.size(44.dp))
        Text(
            text = stringResource(R.string.label_boss_defeated),
            fontFamily = PressStartFont,
            fontSize = 16.sp,
            color = EmberGold
        )
        Text(
            text = "YOU SURVIVED ALL 60 LEVELS!\nBOSS DEATHS: $levelDeaths • TOTAL: $totalDeaths",
            fontFamily = SilkscreenFont,
            fontSize = 12.sp,
            color = WarmCream
        )
        Spacer(modifier = Modifier.height(8.dp))
        OverlayButton("FIGHT AGAIN", DevilCoral, SoftBlack, "victory_replay_button", onPlayAgain)
        OverlayButton(stringResource(R.string.action_levels), PanelSurface, WarmCream, "victory_levels_button", onLevels)
    }
}

@Composable
private fun OverlayCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftBlack.copy(alpha = 0.76f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DeepEspresso)
                .border(4.dp, EmberGold, RoundedCornerShape(16.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun OverlayButton(
    text: String,
    bg: Color,
    fg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(3.dp, if (bg == PanelSurface) PanelBorder else SoftBlack, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PressStartFont,
            fontSize = 12.sp,
            color = fg
        )
    }
}

package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SavedProgress
import com.example.ui.theme.DeepEspresso
import com.example.ui.theme.DevilCoral
import com.example.ui.theme.DevilCrimson
import com.example.ui.theme.EmberGold
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.PressStartFont
import com.example.ui.theme.SilkscreenFont
import com.example.ui.theme.SoftBlack
import com.example.ui.theme.WarmCream

@Composable
fun TitleScreen(
    progress: SavedProgress,
    onPlay: () -> Unit,
    onOpenLevels: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleOrientation: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "title_pulse")
    val logoBob by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "logo_bob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepEspresso)
    ) {
        // Generated 16-bit pixel-art dungeon hero illustration
        Image(
            painter = painterResource(id = R.drawable.img_devil_hero_1797756269291),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric warm-dark gradient overlay for razor-sharp typography legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to DeepEspresso.copy(alpha = 0.72f),
                        0.45f to DeepEspresso.copy(alpha = 0.35f),
                        1f to DeepEspresso.copy(alpha = 0.90f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: total death counter + audio toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SoftBlack.copy(alpha = 0.78f),
                    modifier = Modifier.border(2.dp, PanelBorder, RoundedCornerShape(8.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SentimentVeryDissatisfied,
                            contentDescription = "Total deaths",
                            tint = DevilCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${progress.totalDeaths}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmCream
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftBlack.copy(alpha = 0.78f),
                        modifier = Modifier.border(2.dp, PanelBorder, RoundedCornerShape(8.dp))
                    ) {
                        IconButton(
                            onClick = onToggleOrientation,
                            modifier = Modifier.testTag("title_rotate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ScreenRotation,
                                contentDescription = if (progress.landscapeMode) "Switch to Portrait" else "Switch to Landscape",
                                tint = EmberGold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftBlack.copy(alpha = 0.78f),
                        modifier = Modifier.border(2.dp, PanelBorder, RoundedCornerShape(8.dp))
                    ) {
                        IconButton(
                            onClick = onToggleSfx,
                            modifier = Modifier.testTag("title_sfx_button")
                        ) {
                            Icon(
                                imageVector = if (progress.sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (progress.sfxEnabled) "Mute SFX" else "Unmute SFX",
                                tint = if (progress.sfxEnabled) EmberGold else Color.Gray
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftBlack.copy(alpha = 0.78f),
                        modifier = Modifier.border(2.dp, PanelBorder, RoundedCornerShape(8.dp))
                    ) {
                        IconButton(
                            onClick = onToggleBgm,
                            modifier = Modifier.testTag("title_bgm_button")
                        ) {
                            Icon(
                                imageVector = if (progress.bgmEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                                contentDescription = if (progress.bgmEnabled) "Mute music" else "Unmute music",
                                tint = if (progress.bgmEnabled) EmberGold else Color.Gray
                            )
                        }
                    }
                }
            }

            // Center bold pixel logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = logoBob.dp)
            ) {
                Text(
                    text = "TRAP\nDEVIL",
                    fontFamily = PressStartFont,
                    fontSize = 42.sp,
                    lineHeight = 52.sp,
                    color = EmberGold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = DevilCrimson,
                            offset = Offset(6f, 6f),
                            blurRadius = 0f
                        )
                    )
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DevilCrimson)
                        .border(3.dp, SoftBlack, RoundedCornerShape(6.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.game_subtitle),
                        fontFamily = SilkscreenFont,
                        fontSize = 15.sp,
                        color = WarmCream,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            // Bottom action buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
            ) {
                val playLabel = if (progress.unlockedLevel > 1) {
                    "${stringResource(R.string.action_continue)} LVL ${progress.lastPlayedLevel}"
                } else {
                    stringResource(R.string.action_play)
                }

                // Chunky arcade PLAY button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmberGold)
                        .border(4.dp, SoftBlack, RoundedCornerShape(12.dp))
                        .clickable(onClick = onPlay)
                        .testTag("play_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = SoftBlack,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = playLabel,
                            fontFamily = PressStartFont,
                            fontSize = 15.sp,
                            color = SoftBlack
                        )
                    }
                }

                // Secondary LEVELS button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PanelSurface.copy(alpha = 0.94f))
                        .border(3.dp, EmberGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenLevels)
                        .testTag("levels_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = null,
                            tint = WarmCream,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.action_levels)} (${progress.completedLevels.size}/60)",
                            fontFamily = SilkscreenFont,
                            fontSize = 15.sp,
                            color = WarmCream
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "60 TRAPS • 2 BOSSES • 0 MERCY",
                    fontFamily = SilkscreenFont,
                    fontSize = 11.sp,
                    color = WarmCream.copy(alpha = 0.78f),
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

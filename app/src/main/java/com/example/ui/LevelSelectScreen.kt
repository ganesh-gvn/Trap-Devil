package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SavedProgress
import com.example.game.LevelCatalog
import com.example.game.WorldThemes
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
fun LevelSelectScreen(
    progress: SavedProgress,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    onResetProgress: () -> Unit
) {
    BackHandler { onBack() }
    var showResetDialog by remember { mutableStateOf(false) }

    val worlds = remember { WorldThemes.all }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepEspresso)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("level_select_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = WarmCream
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.label_select_level),
                        fontFamily = PressStartFont,
                        fontSize = 16.sp,
                        color = EmberGold
                    )
                    Text(
                        text = "${progress.completedLevels.size}/60 CLEARED • ${progress.totalDeaths} DEATHS",
                        fontFamily = SilkscreenFont,
                        fontSize = 11.sp,
                        color = MutedRose
                    )
                }

                IconButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.testTag("reset_progress_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Reset progress",
                        tint = DevilCoral
                    )
                }
            }

            // World-grouped 50 level grid
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                itemsIndexed(worlds) { worldIdx, theme ->
                    val startLvl = worldIdx * 5 + 1
                    val levels = (startLvl until startLvl + 5).toList()

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // World label header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(theme.accent)
                                    .border(2.dp, SoftBlack, RoundedCornerShape(3.dp))
                            )
                            Text(
                                text = "WORLD ${worldIdx + 1}: ${theme.name}",
                                fontFamily = SilkscreenFont,
                                fontSize = 13.sp,
                                color = WarmCream
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (lvl in levels) {
                                val unlocked = lvl <= progress.unlockedLevel
                                val completed = progress.completedLevels.contains(lvl)
                                val bestDeaths = progress.bestDeathsPerLevel[lvl]
                                val isBoss = lvl == 50 || lvl == LevelCatalog.TOTAL_LEVELS

                                val bgColor = when {
                                    isBoss && unlocked -> DevilCoral
                                    completed -> VictoryMint.copy(alpha = 0.25f)
                                    unlocked -> PanelSurface
                                    else -> SoftBlack.copy(alpha = 0.55f)
                                }
                                val borderColor = when {
                                    bestDeaths == 0 -> EmberGold
                                    isBoss && unlocked -> EmberGold
                                    completed -> VictoryMint
                                    unlocked -> theme.accent
                                    else -> PanelBorder.copy(alpha = 0.45f)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.95f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bgColor)
                                        .border(
                                            width = if (lvl == progress.unlockedLevel && !completed) 3.dp else 2.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable(enabled = unlocked) { onSelectLevel(lvl) }
                                        .testTag("level_tile_$lvl"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!unlocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Level $lvl locked",
                                            tint = MutedRose.copy(alpha = 0.45f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = when (lvl) {
                                                    50 -> "BOSS"
                                                    60 -> "MEGA"
                                                    else -> "$lvl"
                                                },
                                                fontFamily = PressStartFont,
                                                fontSize = if (isBoss) 9.sp else 14.sp,
                                                color = if (isBoss) SoftBlack else WarmCream
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            if (bestDeaths == 0) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = "Flawless clear",
                                                    tint = EmberGold,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            } else if (bestDeaths != null) {
                                                Text(
                                                    text = "${bestDeaths}x",
                                                    fontFamily = SilkscreenFont,
                                                    fontSize = 10.sp,
                                                    color = MutedRose
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = PanelSurface,
            title = {
                Text(
                    text = "RESET PROGRESS?",
                    fontFamily = SilkscreenFont,
                    color = EmberGold
                )
            },
            text = {
                Text(
                    text = "This will relock levels 2–60 and clear your death counter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmCream
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("RESET", fontFamily = SilkscreenFont, color = DevilCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("CANCEL", fontFamily = SilkscreenFont, color = WarmCream)
                }
            }
        )
    }
}

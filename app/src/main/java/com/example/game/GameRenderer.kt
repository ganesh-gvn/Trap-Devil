package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvas(
    snapshot: GameSnapshot,
    modifier: Modifier = Modifier,
    pixelTypeface: Typeface? = null
) {
    Canvas(modifier = modifier) {
        val sx = size.width / WORLD_W
        val sy = size.height / WORLD_H
        val fitScale = minOf(sx, sy)
        val worldDrawW = WORLD_W * fitScale
        val worldDrawH = WORLD_H * fitScale
        val offsetX = (size.width - worldDrawW) * 0.5f
        val isTallPortrait = size.height > size.width * 1.1f
        val offsetY = if (isTallPortrait) {
            (size.height - worldDrawH) * 0.36f
        } else {
            (size.height - worldDrawH) * 0.5f
        }

        // Seamless full-screen themed atmosphere (zero black/brown letterbox bars!)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(snapshot.theme.skyTop, snapshot.theme.skyBottom),
                startY = 0f,
                endY = size.height
            )
        )

        // Extend top masonry above the playfield cleanly on tall screens
        if (offsetY > 0f) {
            drawRect(
                color = snapshot.theme.tileShadow,
                topLeft = Offset(0f, 0f),
                size = Size(size.width, offsetY + 2f)
            )
            drawRect(
                color = snapshot.theme.tileBorder,
                topLeft = Offset(0f, offsetY - 4f),
                size = Size(size.width, 6f)
            )
        }

        // Extend deep dungeon foundation below the playfield on tall screens
        val bottomStart = offsetY + worldDrawH
        if (bottomStart < size.height) {
            drawRect(
                color = snapshot.theme.tileShadow,
                topLeft = Offset(0f, bottomStart - 2f),
                size = Size(size.width, size.height - bottomStart + 2f)
            )
            drawRect(
                color = snapshot.theme.tileBorder,
                topLeft = Offset(0f, bottomStart - 2f),
                size = Size(size.width, 6f)
            )
            // Subtle brick grid lines across the lower stone wall for arcade cohesion
            val seamColor = snapshot.theme.tileBorder.copy(alpha = 0.25f)
            var gy = bottomStart + 42f
            var row = 0
            while (gy < size.height) {
                drawLine(seamColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 3f)
                var gx = if (row % 2 == 0) 36f else 84f
                while (gx < size.width) {
                    drawLine(seamColor, Offset(gx, gy - 42f), Offset(gx, gy), strokeWidth = 2.5f)
                    gx += 96f
                }
                gy += 42f
                row++
            }
        }

        clipRect(
            left = offsetX,
            top = offsetY,
            right = offsetX + worldDrawW,
            bottom = offsetY + worldDrawH
        ) {
            translate(left = offsetX, top = offsetY) {
                scale(scaleX = fitScale, scaleY = fitScale, pivot = Offset.Zero) {
                    translate(left = snapshot.shakeX, top = snapshot.shakeY) {
                        drawWorld(snapshot, pixelTypeface)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawWorld(snap: GameSnapshot, pixelTypeface: Typeface?) {
    val theme = snap.theme
    val t = snap.worldTime

    // 1. Sky / dungeon gradient backdrop
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(theme.skyTop, theme.skyBottom),
            startY = 0f,
            endY = WORLD_H
        ),
        size = Size(WORLD_W, WORLD_H)
    )

    // 2. Subtle pixel dungeon arches & pillars for depth
    val archColor = theme.bgArch.copy(alpha = 0.35f)
    for (i in 0..4) {
        val ax = i * 260f - 20f
        drawRect(color = archColor, topLeft = Offset(ax, 40f), size = Size(44f, WORLD_H - 40f))
        drawArc(
            color = archColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(ax + 44f, 60f),
            size = Size(216f, 180f)
        )
    }

    // Subtle floating dust motes / embers
    val moteColor = if (theme.id >= 8) Color(0xFFFFB703).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.45f)
    for (i in 0..14) {
        val mx = ((i * 97f + t * (12f + (i % 4) * 5f)) % (WORLD_W + 40f)) - 20f
        val my = ((i * 53f + sin(t * 0.9f + i) * 28f + 120f) % (WORLD_H - 120f)) + 50f
        val ms = 3f + (i % 3) * 1.5f
        drawRect(color = moteColor, topLeft = Offset(mx, my), size = Size(ms, ms))
    }

    // Wind streaks when wind is active
    if (abs(snap.windForce) > 10f) {
        val dir = if (snap.windForce > 0f) 1f else -1f
        val windCol = Color.White.copy(alpha = 0.55f)
        for (i in 0..10) {
            val rawX = ((i * 140f + t * 520f * dir) % WORLD_W + WORLD_W) % WORLD_W
            val wy = 110f + (i * 41f) % 410f
            drawRect(color = windCol, topLeft = Offset(rawX, wy), size = Size(54f, 4f))
        }
    }

    // Subtle hint text etched softly on background wall
    snap.level.hintText?.let { hint ->
        drawCanvasText(
            text = hint,
            x = WORLD_W * 0.5f,
            y = 118f,
            sizePx = 22f,
            color = theme.textOnSky.copy(alpha = 0.45f),
            strokeColor = null,
            typeface = pixelTypeface
        )
    }

    // 3. Death chalk X markers (hilarious reminder of where you failed!)
    for (mark in snap.deathMarks) {
        val c = theme.textOnSky.copy(alpha = 0.28f)
        drawLine(c, Offset(mark.x - 10f, mark.y - 10f), Offset(mark.x + 10f, mark.y + 10f), strokeWidth = 4f)
        drawLine(c, Offset(mark.x + 10f, mark.y - 10f), Offset(mark.x - 10f, mark.y + 10f), strokeWidth = 4f)
    }

    // 4. Doors behind player
    for (d in snap.doors) {
        if (d.visible) drawDoor(d, theme, t)
    }

    // 5. Boss Weak-Spot Button (Level 50)
    snap.boss?.let { b ->
        if (!b.defeated && b.buttonActive) {
            val pulse = 0.85f + 0.15f * sin(t * 9f)
            drawRect(
                color = Color(0xFFFFB703).copy(alpha = 0.35f * pulse),
                topLeft = Offset(b.buttonX - 10f, b.buttonY - 12f),
                size = Size(64f, 34f)
            )
            drawRect(color = Color(0xFF3A1308), topLeft = Offset(b.buttonX, b.buttonY + 8f), size = Size(44f, 10f))
            drawRect(color = Color(0xFFFFD166), topLeft = Offset(b.buttonX + 4f, b.buttonY - 4f), size = Size(36f, 13f))
            drawRect(color = Color(0xFFFFFFFF).copy(alpha = 0.7f), topLeft = Offset(b.buttonX + 8f, b.buttonY - 2f), size = Size(14f, 4f))
        }
    }

    // 6. Switches
    for (sw in snap.switches) {
        val sx = sw.def.x
        val sy = sw.def.y
        val pressedOff = if (sw.pressed) 7f else 0f
        drawRect(color = theme.tileBorder, topLeft = Offset(sx, sy + 8f), size = Size(sw.def.w, 8f))
        drawRect(
            color = if (sw.pressed) Color(0xFF8AC926) else Color(0xFFFFB703),
            topLeft = Offset(sx + 4f, sy + pressedOff),
            size = Size(sw.def.w - 8f, 10f - pressedOff * 0.6f)
        )
    }

    // 7. Springs
    for (sp in snap.springs) {
        drawSpring(sp)
    }

    // 8. Spikes (drawn before solid tiles so hidden spikes peek from edges cleanly)
    for (s in snap.spikes) {
        drawSpike(s, theme)
    }

    // 9. Solid & trap tiles
    for (tile in snap.tiles) {
        if (tile.visible) drawTile(tile, theme, t)
    }

    // 10. Buzzsaws
    for (saw in snap.saws) {
        if (!saw.active) continue
        drawSaw(saw, theme)
    }

    // 11. Boss Devil entity
    snap.boss?.let { b ->
        if (!b.defeated || b.defeatTimer < 0.8f) {
            drawBoss(b, t)
        }
    }

    // 12. Boss projectiles
    for (pr in snap.projectiles) {
        rotate(degrees = pr.rotation, pivot = Offset(pr.x, pr.y)) {
            if (pr.isSpikeRain) {
                val p = Path().apply {
                    moveTo(pr.x - 10f, pr.y - 12f)
                    lineTo(pr.x + 10f, pr.y - 12f)
                    lineTo(pr.x, pr.y + 15f)
                    close()
                }
                drawPath(p, color = Color(0xFFFF595E))
                drawPath(p, color = Color(0xFF1E0B10), style = Stroke(3f))
            } else {
                drawCircle(color = Color(0xFFFFB703), radius = pr.radius, center = Offset(pr.x, pr.y))
                drawCircle(color = Color(0xFFFF595E), radius = pr.radius * 0.62f, center = Offset(pr.x, pr.y))
                drawCircle(color = Color(0xFF1E0B10), radius = pr.radius, center = Offset(pr.x, pr.y), style = Stroke(3f))
            }
        }
    }

    // 13. Player
    drawPlayer(snap.player, theme, snap.gravityFlipped)

    // 14. Particles
    for (pt in snap.particles) {
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        rotate(degrees = Math.toDegrees(pt.rotation.toDouble()).toFloat(), pivot = Offset(pt.x, pt.y)) {
            drawRect(
                color = pt.color.copy(alpha = alpha),
                topLeft = Offset(pt.x - pt.size * 0.5f, pt.y - pt.size * 0.5f),
                size = Size(pt.size, pt.size)
            )
        }
    }

    // 15. Floating funny taunts
    for (ft in snap.floatingTexts) {
        val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
        drawCanvasText(
            text = ft.text,
            x = ft.x,
            y = ft.y,
            sizePx = 22f * ft.scale,
            color = ft.color.copy(alpha = alpha),
            strokeColor = Color(0xFF1A090C).copy(alpha = alpha),
            typeface = pixelTypeface
        )
    }

    // 16. Boss HP Bar (Level 50)
    snap.boss?.let { b ->
        if (!b.defeated) {
            val barW = 380f
            val barH = 22f
            val bx = (WORLD_W - barW) * 0.5f
            val by = 60f
            drawRect(color = Color(0xFF170508), topLeft = Offset(bx - 4f, by - 4f), size = Size(barW + 8f, barH + 8f))
            val ratio = (b.hp.toFloat() / b.maxHp.toFloat()).coerceIn(0f, 1f)
            drawRect(
                color = Color(0xFFFF595E),
                topLeft = Offset(bx, by),
                size = Size(barW * ratio, barH)
            )
            drawRect(
                color = Color(0xFFFFB703).copy(alpha = 0.7f),
                topLeft = Offset(bx, by),
                size = Size(barW * ratio, 5f)
            )
            drawCanvasText(
                text = snap.level.title,
                x = WORLD_W * 0.5f,
                y = by - 10f,
                sizePx = 15f,
                color = Color(0xFFFFD166),
                strokeColor = Color(0xFF170508),
                typeface = pixelTypeface
            )
        }
    }

    // 17. Dramatic status banner (REVERSED!, GRAVITY FLIPPED!, etc.)
    snap.activeBanner?.let { text ->
        val pop = (1f - (snap.activeBannerTimer % 0.1f)).coerceIn(0.95f, 1.05f)
        drawRect(
            color = Color(0xFF1E0B10).copy(alpha = 0.86f),
            topLeft = Offset(WORLD_W * 0.5f - 270f, 130f),
            size = Size(540f, 52f)
        )
        drawRect(
            color = Color(0xFFFFB703),
            topLeft = Offset(WORLD_W * 0.5f - 270f, 130f),
            size = Size(540f, 52f),
            style = Stroke(4f)
        )
        drawCanvasText(
            text = text,
            x = WORLD_W * 0.5f,
            y = 165f,
            sizePx = 22f * pop,
            color = Color(0xFFFFD166),
            strokeColor = Color(0xFF12070A),
            typeface = pixelTypeface
        )
    }
}

private fun DrawScope.drawTile(tile: RuntimeTile, theme: WorldTheme, worldTime: Float) {
    val def = tile.def
    var ox = 0f
    var oy = 0f
    if (tile.def.behavior == TileBehavior.COLLAPSE_DELAY && tile.triggered && !tile.collapsed) {
        ox = sin(worldTime * 85f) * 4f
        oy = cos(worldTime * 72f) * 2f
    }
    if (tile.revealPop > 0f) {
        oy -= tile.revealPop * 10f
    }

    val x = tile.x + ox
    val y = tile.y + oy
    val w = def.w
    val h = def.h

    val alpha = when {
        def.behavior == TileBehavior.FAKE_PASS && tile.triggered -> 0.28f
        else -> 1f
    }

    // Main brick body
    drawRect(color = theme.tileBorder.copy(alpha = alpha), topLeft = Offset(x, y), size = Size(w, h))
    drawRect(color = theme.tileMain.copy(alpha = alpha), topLeft = Offset(x + 2f, y + 2f), size = Size(w - 4f, h - 4f))

    // Top highlight strip & bottom shadow
    drawRect(color = theme.tileHighlight.copy(alpha = alpha), topLeft = Offset(x + 2f, y + 2f), size = Size(w - 4f, minOf(8f, h * 0.25f)))
    drawRect(color = theme.tileShadow.copy(alpha = alpha), topLeft = Offset(x + 2f, y + h - minOf(8f, h * 0.25f) - 2f), size = Size(w - 4f, minOf(8f, h * 0.25f)))

    // Pixel brick mortar seams
    val mortar = theme.tileBorder.copy(alpha = 0.28f * alpha)
    val rowH = 34f
    var row = 0
    var ry = y + rowH
    while (ry < y + h - 8f) {
        drawLine(mortar, Offset(x + 2f, ry), Offset(x + w - 2f, ry), strokeWidth = 2.5f)
        val stagger = if (row % 2 == 0) 0f else 28f
        var rx = x + 36f + stagger
        while (rx < x + w - 10f) {
            drawLine(mortar, Offset(rx, ry - rowH), Offset(rx, ry), strokeWidth = 2f)
            rx += 56f
        }
        ry += rowH
        row++
    }

    // Special hint cracks for crumbling tiles
    if (def.showCrackHint || (def.behavior == TileBehavior.COLLAPSE_DELAY && tile.triggered)) {
        val cc = Color(0xFF1A0808).copy(alpha = 0.7f * alpha)
        val mx = x + w * 0.5f
        drawLine(cc, Offset(mx - 12f, y + 2f), Offset(mx - 2f, y + h * 0.45f), strokeWidth = 3f)
        drawLine(cc, Offset(mx - 2f, y + h * 0.45f), Offset(mx + 10f, y + h * 0.75f), strokeWidth = 3f)
        drawLine(cc, Offset(mx + 16f, y + 2f), Offset(mx + 6f, y + h * 0.4f), strokeWidth = 2.5f)
    }

    // Conveyor animated chevrons
    if (def.behavior == TileBehavior.CONVEYOR) {
        val dir = if (def.conveyorSpeed >= 0f) 1f else -1f
        val scroll = ((worldTime * 80f * dir) % 28f + 28f) % 28f
        var cx = x + scroll
        while (cx < x + w - 8f) {
            val midY = y + h * 0.5f
            val p = Path().apply {
                if (dir > 0f) {
                    moveTo(cx, midY - 7f)
                    lineTo(cx + 9f, midY)
                    lineTo(cx, midY + 7f)
                } else {
                    moveTo(cx + 9f, midY - 7f)
                    lineTo(cx, midY)
                    lineTo(cx + 9f, midY + 7f)
                }
            }
            drawPath(p, color = Color(0xFFFFD166), style = Stroke(3.5f))
            cx += 28f
        }
    }

    // Smug grin face on revealed Kaizo block!
    if (def.behavior == TileBehavior.KAIZO_HIDDEN && tile.smirked) {
        val fx = x + w * 0.5f
        val fy = y + h * 0.5f
        drawRect(color = Color(0xFFFFB703), topLeft = Offset(x + 2f, y + 2f), size = Size(w - 4f, h - 4f))
        drawRect(color = Color(0xFF1A090C), topLeft = Offset(fx - 12f, fy - 8f), size = Size(6f, 6f))
        drawRect(color = Color(0xFF1A090C), topLeft = Offset(fx + 6f, fy - 8f), size = Size(6f, 6f))
        drawLine(Color(0xFF1A090C), Offset(fx - 10f, fy + 6f), Offset(fx + 10f, fy + 4f), strokeWidth = 3.5f)
    }

    // Subtle warning hazard stripe on lethal falling blocks
    if (def.lethalOnMove) {
        drawRect(color = Color(0xFFFF595E).copy(alpha = 0.85f), topLeft = Offset(x + 4f, y + h - 10f), size = Size(w - 8f, 6f))
    }
}

private fun DrawScope.drawSpike(s: RuntimeSpike, theme: WorldTheme) {
    val def = s.def
    val pop = s.popProgress
    if (!s.revealed && pop <= 0.01f) {
        // Subtle tiny glint peeking out so alert players can react
        if (def.dir == SpikeDir.UP) {
            drawRect(color = theme.spikeHighlight.copy(alpha = 0.3f), topLeft = Offset(s.x + 8f, s.y + def.h - 4f), size = Size(def.w - 16f, 3f))
        }
        return
    }

    val toothSize = 22f
    when (def.dir) {
        SpikeDir.UP -> {
            val count = maxOf(1, (def.w / toothSize).toInt())
            val tw = def.w / count
            val sh = def.h * pop
            for (i in 0 until count) {
                val tx = s.x + i * tw
                val baseY = s.y + def.h
                val tipY = baseY - sh
                val path = Path().apply {
                    moveTo(tx, baseY)
                    lineTo(tx + tw * 0.5f, tipY)
                    lineTo(tx + tw, baseY)
                    close()
                }
                drawPath(path, color = theme.spikeFill)
                drawLine(theme.spikeHighlight, Offset(tx + tw * 0.5f, tipY + 1f), Offset(tx + 3f, baseY - 2f), strokeWidth = 2.5f)
            }
        }
        SpikeDir.DOWN -> {
            val count = maxOf(1, (def.w / toothSize).toInt())
            val tw = def.w / count
            val sh = def.h * pop
            for (i in 0 until count) {
                val tx = s.x + i * tw
                val baseY = s.y
                val tipY = baseY + sh
                val path = Path().apply {
                    moveTo(tx, baseY)
                    lineTo(tx + tw * 0.5f, tipY)
                    lineTo(tx + tw, baseY)
                    close()
                }
                drawPath(path, color = theme.spikeFill)
                drawLine(theme.spikeHighlight, Offset(tx + tw * 0.5f, tipY - 1f), Offset(tx + 3f, baseY + 2f), strokeWidth = 2.5f)
            }
        }
        SpikeDir.LEFT -> {
            val count = maxOf(1, (def.h / toothSize).toInt())
            val th = def.h / count
            val sw = def.w * pop
            for (i in 0 until count) {
                val ty = s.y + i * th
                val baseX = s.x + def.w
                val tipX = baseX - sw
                val path = Path().apply {
                    moveTo(baseX, ty)
                    lineTo(tipX, ty + th * 0.5f)
                    lineTo(baseX, ty + th)
                    close()
                }
                drawPath(path, color = theme.spikeFill)
                drawLine(theme.spikeHighlight, Offset(tipX + 1f, ty + th * 0.5f), Offset(baseX - 2f, ty + 3f), strokeWidth = 2.5f)
            }
        }
        SpikeDir.RIGHT -> {
            val count = maxOf(1, (def.h / toothSize).toInt())
            val th = def.h / count
            val sw = def.w * pop
            for (i in 0 until count) {
                val ty = s.y + i * th
                val baseX = s.x
                val tipX = baseX + sw
                val path = Path().apply {
                    moveTo(baseX, ty)
                    lineTo(tipX, ty + th * 0.5f)
                    lineTo(baseX, ty + th)
                    close()
                }
                drawPath(path, color = theme.spikeFill)
                drawLine(theme.spikeHighlight, Offset(tipX - 1f, ty + th * 0.5f), Offset(baseX + 2f, ty + 3f), strokeWidth = 2.5f)
            }
        }
    }
}

private fun DrawScope.drawSaw(saw: RuntimeSaw, theme: WorldTheme) {
    // Draw subtle rail track if moving
    if (saw.def.endX != saw.def.cx || saw.def.endY != saw.def.cy) {
        drawLine(
            color = theme.tileBorder.copy(alpha = 0.25f),
            start = Offset(saw.def.cx, saw.def.cy),
            end = Offset(saw.def.endX, saw.def.endY),
            strokeWidth = 6f
        )
    }

    val r = saw.def.radius
    rotate(degrees = saw.angle, pivot = Offset(saw.cx, saw.cy)) {
        val teeth = 8
        val path = Path()
        for (i in 0 until teeth * 2) {
            val ang = i * PI / teeth
            val rad = if (i % 2 == 0) r + 6f else r - 5f
            val px = saw.cx + (cos(ang) * rad).toFloat()
            val py = saw.cy + (sin(ang) * rad).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(path, color = Color(0xFF454B59))
        drawPath(path, color = Color(0xFF171921), style = Stroke(3f))
    }
    drawCircle(color = Color(0xFFFF595E), radius = r * 0.42f, center = Offset(saw.cx, saw.cy))
    drawCircle(color = Color(0xFF171921), radius = r * 0.18f, center = Offset(saw.cx, saw.cy))
}

private fun DrawScope.drawSpring(sp: RuntimeSpring) {
    val x = sp.def.x
    val y = sp.def.y + sp.compress * 6f
    val w = sp.def.w
    val h = sp.def.h - sp.compress * 6f
    val topColor = if (sp.def.isTroll) Color(0xFFFF595E) else Color(0xFFFFD166)
    // Coils
    drawLine(Color(0xFF4A4E69), Offset(x + 8f, y + h), Offset(x + w - 8f, y + h * 0.5f), strokeWidth = 4f)
    drawLine(Color(0xFF4A4E69), Offset(x + w - 8f, y + h * 0.5f), Offset(x + 8f, y + 4f), strokeWidth = 4f)
    // Top cap
    drawRect(color = Color(0xFF1A090C), topLeft = Offset(x - 2f, y - 2f), size = Size(w + 4f, 10f))
    drawRect(color = topColor, topLeft = Offset(x, y), size = Size(w, 6f))
}

private fun DrawScope.drawDoor(d: RuntimeDoor, theme: WorldTheme, t: Float) {
    val x = d.x
    val y = d.y
    val w = d.def.w
    val h = d.def.h
    val glowPulse = 0.72f + 0.28f * sin(t * 6f)

    // Hilarious cartoon running legs when door runs away!
    if (d.isRunning) {
        val swing = sin(d.legPhase) * 14f
        drawLine(Color(0xFF1E0B10), Offset(x + 14f, y + h), Offset(x + 14f + swing, y + h + 18f), strokeWidth = 5f)
        drawLine(Color(0xFF1E0B10), Offset(x + w - 14f, y + h), Offset(x + w - 14f - swing, y + h + 18f), strokeWidth = 5f)
    }

    // Warm halo glow
    drawRoundRect(
        color = theme.doorGlow.copy(alpha = 0.28f * glowPulse),
        topLeft = Offset(x - 8f, y - 8f),
        size = Size(w + 16f, h + 12f),
        cornerRadius = CornerRadius(10f, 10f)
    )

    // Door frame
    drawRoundRect(
        color = theme.doorFrame,
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Door inner portal
    val innerCol = if (d.def.type == DoorType.FAKE_KILL) Color(0xFFD93848) else theme.doorGlow
    drawRoundRect(
        color = innerCol.copy(alpha = 0.92f),
        topLeft = Offset(x + 6f, y + 6f),
        size = Size(w - 12f, h - 6f),
        cornerRadius = CornerRadius(5f, 5f)
    )

    // Inner sparkle arch / panel
    drawRect(
        color = Color(0xFF1E0B10).copy(alpha = 0.8f),
        topLeft = Offset(x + 12f, y + 14f),
        size = Size(w - 24f, h - 14f)
    )

    // Cute mischievous eyes if running away!
    if (d.isRunning) {
        drawRect(color = Color.White, topLeft = Offset(x + 14f, y + 24f), size = Size(8f, 8f))
        drawRect(color = Color.White, topLeft = Offset(x + w - 22f, y + 24f), size = Size(8f, 8f))
        drawRect(color = Color.Black, topLeft = Offset(x + 17f, y + 27f), size = Size(4f, 4f))
        drawRect(color = Color.Black, topLeft = Offset(x + w - 19f, y + 27f), size = Size(4f, 4f))
    } else {
        // Door knob
        drawCircle(color = theme.doorGlow, radius = 4f, center = Offset(x + w - 17f, y + h * 0.56f))
    }
}

private fun DrawScope.drawBoss(b: BossState, t: Float) {
    val bx = b.x
    val by = b.y
    val flash = b.hitFlash > 0.25f

    // Warning lane + slamming spiky fist
    if (b.fistSlamming) {
        drawRect(
            color = Color(0xFFFF595E).copy(alpha = 0.16f),
            topLeft = Offset(b.fistTargetX - 28f, by + 20f),
            size = Size(56f, 520f - by)
        )
        val fy = by + 40f + b.fistOffsetY
        drawRoundRect(
            color = Color(0xFFE63946),
            topLeft = Offset(b.fistTargetX - 28f, fy - 24f),
            size = Size(56f, 48f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = Color(0xFF170508),
            topLeft = Offset(b.fistTargetX - 28f, fy - 24f),
            size = Size(56f, 48f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(4f)
        )
    }

    val bodyColor = if (flash) Color.White else Color(0xFFE63946)
    val darkOutline = Color(0xFF170508)
    val scaleFactor = if (b.defeated) (1f - b.defeatTimer).coerceAtLeast(0f) else 1f

    scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset(bx, by)) {
        // Horns
        val hornL = Path().apply {
            moveTo(bx - 36f, by - 28f)
            lineTo(bx - 58f, by - 76f)
            lineTo(bx - 16f, by - 40f)
            close()
        }
        val hornR = Path().apply {
            moveTo(bx + 36f, by - 28f)
            lineTo(bx + 58f, by - 76f)
            lineTo(bx + 16f, by - 40f)
            close()
        }
        drawPath(hornL, Color(0xFFFFB703))
        drawPath(hornL, darkOutline, style = Stroke(4f))
        drawPath(hornR, Color(0xFFFFB703))
        drawPath(hornR, darkOutline, style = Stroke(4f))

        // Main chunky devil head
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(bx - 50f, by - 44f),
            size = Size(100f, 88f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = darkOutline,
            topLeft = Offset(bx - 50f, by - 44f),
            size = Size(100f, 88f),
            cornerRadius = CornerRadius(16f, 16f),
            style = Stroke(5f)
        )

        // Glowing angry eyes
        drawRect(Color(0xFFFFF1CC), Offset(bx - 32f, by - 16f), Size(22f, 16f))
        drawRect(Color(0xFFFFF1CC), Offset(bx + 10f, by - 16f), Size(22f, 16f))
        val eyeShift = sin(t * 2.5f) * 3f
        drawRect(darkOutline, Offset(bx - 24f + eyeShift, by - 12f), Size(10f, 10f))
        drawRect(darkOutline, Offset(bx + 14f + eyeShift, by - 12f), Size(10f, 10f))

        // Angry slanted eyebrows
        drawLine(darkOutline, Offset(bx - 36f, by - 24f), Offset(bx - 8f, by - 14f), strokeWidth = 6f)
        drawLine(darkOutline, Offset(bx + 36f, by - 24f), Offset(bx + 8f, by - 14f), strokeWidth = 6f)

        // Cheeky / laughing jaw
        val mouthH = if (b.laughing > 0f) 24f else 14f
        drawRect(darkOutline, Offset(bx - 28f, by + 12f), Size(56f, mouthH))
        drawRect(Color.White, Offset(bx - 22f, by + 12f), Size(9f, 7f))
        drawRect(Color.White, Offset(bx + 13f, by + 12f), Size(9f, 7f))
    }
}

private fun DrawScope.drawPlayer(p: PlayerState, theme: WorldTheme, gravityFlipped: Boolean) {
    val cx = p.x + PLAYER_W * 0.5f
    val cy = p.y + PLAYER_H * 0.5f

    if (!p.alive) {
        when (p.deathEffect) {
            DeathEffect.BONK_FLATTEN -> {
                drawRect(Color(0xFF1E0B10), Offset(p.x - 10f, p.y + PLAYER_H - 12f), Size(PLAYER_W + 20f, 12f))
                drawRect(Color(0xFFFFF1CC), Offset(p.x - 8f, p.y + PLAYER_H - 10f), Size(PLAYER_W + 16f, 8f))
                // Dizzy stars
                for (i in 0..2) {
                    val ang = p.deathTimer * 8f + i * 2.1f
                    drawCircle(Color(0xFFFFD166), 4f, Offset(cx + cos(ang) * 20f, p.y + 8f + sin(ang) * 6f))
                }
            }
            DeathEffect.GHOST_FLOAT -> {
                val gy = p.ghostY
                drawCircle(Color.White.copy(alpha = 0.72f), radius = 16f, center = Offset(cx, gy + 12f))
                drawRect(Color.White.copy(alpha = 0.72f), Offset(cx - 16f, gy + 12f), Size(32f, 20f))
                drawRect(Color(0xFF1E0B10), Offset(cx - 8f, gy + 8f), Size(5f, 6f))
                drawRect(Color(0xFF1E0B10), Offset(cx + 3f, gy + 8f), Size(5f, 6f))
                drawArc(Color(0xFFFFD166), 0f, 360f, false, Offset(cx - 12f, gy - 12f), Size(24f, 8f), style = Stroke(2.5f))
            }
            DeathEffect.SPIN_OUT -> {
                rotate(degrees = Math.toDegrees(p.deathSpin.toDouble()).toFloat(), pivot = Offset(cx, cy)) {
                    drawPlayerBody(p, theme, false)
                }
            }
            else -> {}
        }
        return
    }

    val spinDeg = if (p.doubleJumpSpin > 0f) {
        (if (p.facingRight) 360f else -360f) * (1f - p.doubleJumpSpin)
    } else 0f

    val sy = p.scaleY * (if (gravityFlipped) -1f else 1f)
    scale(scaleX = p.scaleX, scaleY = sy, pivot = Offset(cx, cy)) {
        rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
            drawPlayerBody(p, theme, p.eyesWideTimer > 0f)
        }
    }
}

private fun DrawScope.drawPlayerBody(p: PlayerState, theme: WorldTheme, surprised: Boolean) {
    val x = p.x
    val y = p.y
    val w = PLAYER_W
    val h = PLAYER_H
    val dir = if (p.facingRight) 1f else -1f

    // Flowing pixel scarf tail
    val scarfX = if (p.facingRight) x - 12f else x + w
    val scarfWave = sin(p.runPhase * 0.9f) * 3f
    drawRect(color = Color(0xFFFF595E), topLeft = Offset(scarfX, y + 18f + scarfWave), size = Size(14f, 7f))

    // Animated little feet
    val footLift = if (abs(p.vx) > 25f && p.onGround) sin(p.runPhase) * 5f else 0f
    drawRect(Color(0xFF1E0B10), Offset(x + 4f, y + h - 8f + maxOf(0f, footLift)), Size(9f, 8f))
    drawRect(Color(0xFF1E0B10), Offset(x + w - 13f, y + h - 8f + maxOf(0f, -footLift)), Size(9f, 8f))

    // Chunky outlined body
    drawRoundRect(
        color = Color(0xFF1E0B10),
        topLeft = Offset(x - 2f, y - 2f),
        size = Size(w + 4f, h - 2f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFFFFF8E8),
        topLeft = Offset(x + 1f, y + 1f),
        size = Size(w - 2f, h - 8f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Tiny cute devilish horns / bandana accent on player head
    drawRect(color = theme.accent, topLeft = Offset(x + 1f, y + 16f), size = Size(w - 2f, 5f))

    // Expressive eyes
    val isBlinking = p.blinkTimer < 0f && !surprised
    val eyeOffsetX = dir * 3f
    if (isBlinking) {
        drawRect(Color(0xFF1E0B10), Offset(x + 6f + eyeOffsetX, y + 10f), Size(6f, 2.5f))
        drawRect(Color(0xFF1E0B10), Offset(x + 17f + eyeOffsetX, y + 10f), Size(6f, 2.5f))
    } else if (surprised) {
        drawCircle(Color.White, 5.5f, Offset(x + 9f + eyeOffsetX, y + 10f))
        drawCircle(Color.White, 5.5f, Offset(x + 21f + eyeOffsetX, y + 10f))
        drawCircle(Color(0xFF1E0B10), 2.5f, Offset(x + 9f + eyeOffsetX, y + 10f))
        drawCircle(Color(0xFF1E0B10), 2.5f, Offset(x + 21f + eyeOffsetX, y + 10f))
    } else {
        drawRect(Color(0xFF1E0B10), Offset(x + 6f + eyeOffsetX, y + 7f), Size(5f, 7f))
        drawRect(Color(0xFF1E0B10), Offset(x + 18f + eyeOffsetX, y + 7f), Size(5f, 7f))
    }
}

private fun DrawScope.drawCanvasText(
    text: String,
    x: Float,
    y: Float,
    sizePx: Float,
    color: Color,
    strokeColor: Color?,
    typeface: Typeface?
) {
    val paint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        textSize = sizePx
        this.typeface = typeface ?: Typeface.MONOSPACE
    }
    if (strokeColor != null) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6f
        paint.color = strokeColor.toArgb()
        drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
    }
    paint.style = Paint.Style.FILL
    paint.color = color.toArgb()
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}

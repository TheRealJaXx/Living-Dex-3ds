package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPokemonPalette
import com.example.ui.theme.LocalPokemonThemePreset
import com.example.ui.theme.PokemonThemePreset
import com.example.ui.theme.palette

@Composable
fun PixelBoxFrame(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    innerPadding: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPokemonPalette.current
    Box(
        modifier = modifier
            .background(palette.frameOuter, RoundedCornerShape(4.dp))
            .padding(2.dp)
            .background(palette.frameBevel, RoundedCornerShape(2.dp))
            .padding(2.dp)
            .background(backgroundColor)
            .padding(innerPadding),
        content = content
    )
}

@Composable
fun PixelTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    selectedTextColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val palette = LocalPokemonPalette.current
    val bg = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) selectedTextColor else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(palette.frameOuter)
            .padding(1.5.dp)
            .background(if (selected) palette.frameBevel else palette.outline.copy(alpha = 0.4f))
            .padding(1.5.dp)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = fg
        )
    }
}

@Composable
fun SegmentedPixelModeSwitch(
    leftLabel: String,
    rightLabel: String,
    isRightSelected: Boolean,
    onSelectRight: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPokemonPalette.current
    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .background(palette.frameOuter, RoundedCornerShape(4.dp))
            .padding(2.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(2.dp))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(
                    if (!isRightSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                )
                .clickable { onSelectRight(false) }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (!isRightSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .background(
                    if (isRightSelected) MaterialTheme.colorScheme.secondary else Color.Transparent
                )
                .clickable { onSelectRight(true) }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (isRightSelected) {
                    MaterialTheme.colorScheme.onSecondary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
fun PixelSelectionBrackets(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 2.5.dp.toPx()
        val arm = size.minDimension * 0.28f
        val w = size.width
        val h = size.height
        // Top-left
        drawLine(color, Offset(0f, 0f), Offset(arm, 0f), strokeWidth = stroke)
        drawLine(color, Offset(0f, 0f), Offset(0f, arm), strokeWidth = stroke)
        // Top-right
        drawLine(color, Offset(w - arm, 0f), Offset(w, 0f), strokeWidth = stroke)
        drawLine(color, Offset(w, 0f), Offset(w, arm), strokeWidth = stroke)
        // Bottom-left
        drawLine(color, Offset(0f, h - arm), Offset(0f, h), strokeWidth = stroke)
        drawLine(color, Offset(0f, h), Offset(arm, h), strokeWidth = stroke)
        // Bottom-right
        drawLine(color, Offset(w - arm, h), Offset(w, h), strokeWidth = stroke)
        drawLine(color, Offset(w, h - arm), Offset(w, h), strokeWidth = stroke)
    }
}

@Composable
fun PcBoxWallpaperCanvas(
    preset: PokemonThemePreset = LocalPokemonThemePreset.current,
    modifier: Modifier = Modifier
) {
    val p = preset.palette()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tileSize = (w / 12f).coerceAtLeast(16f)

        // Base sky/top backdrop
        drawRect(color = p.boxSkyTop, size = Size(w, h * 0.35f))
        drawRect(
            color = p.boxSkyBottom,
            topLeft = Offset(0f, h * 0.35f),
            size = Size(w, h * 0.65f)
        )

        // Pixelated checkerboard floor/grid across the 6x5 PC stage
        val cols = (w / tileSize).toInt() + 1
        val rows = (h / tileSize).toInt() + 1
        val startRow = when (preset) {
            PokemonThemePreset.TILES, PokemonThemePreset.POKECENTER -> 0
            else -> (rows * 0.20f).toInt()
        }

        for (r in startRow until rows) {
            for (c in 0 until cols) {
                val isEven = (r + c) % 2 == 0
                val tileColor = when (preset) {
                    PokemonThemePreset.TILES, PokemonThemePreset.POKECENTER -> {
                        if (isEven) p.boxTileA else p.boxTileB
                    }
                    else -> {
                        if (isEven) p.boxTileA.copy(alpha = 0.55f) else p.boxTileB.copy(alpha = 0.55f)
                    }
                }
                drawRect(
                    color = tileColor,
                    topLeft = Offset(c * tileSize, r * tileSize),
                    size = Size(tileSize + 0.5f, tileSize + 0.5f)
                )
            }
        }

        // Preset-specific pixel-art scenery motifs
        when (preset) {
            PokemonThemePreset.FOREST -> drawForestScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.SKY -> drawSkyScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.SEAFLOOR -> drawSeafloorScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.VOLCANO -> drawVolcanoScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.STARS -> drawStarsScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.POKECENTER -> drawPokecenterScenery(w, h, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.TILES -> drawTilesScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
            PokemonThemePreset.CAVE -> drawCaveScenery(w, h, tileSize, p.boxAccentA, p.boxAccentB)
        }
    }
}

private fun DrawScope.drawForestScenery(
    w: Float,
    h: Float,
    unit: Float,
    leafLight: Color,
    barkDark: Color
) {
    val px = (unit * 0.35f).coerceAtLeast(6f)
    // Top leafy canopy scallops
    var x = 0f
    var idx = 0
    while (x < w) {
        val drop = if (idx % 2 == 0) px * 2.2f else px * 1.4f
        drawRect(color = barkDark, topLeft = Offset(x, 0f), size = Size(px * 2.2f, drop))
        drawRect(
            color = leafLight.copy(alpha = 0.55f),
            topLeft = Offset(x + px * 0.3f, drop * 0.35f),
            size = Size(px * 1.3f, px * 0.8f)
        )
        x += px * 2f
        idx++
    }
    // Bottom grass tufts
    for (i in 0..8) {
        val gx = w * (0.08f + i * 0.11f)
        val gy = h - px * 2.4f
        drawRect(color = leafLight.copy(alpha = 0.45f), topLeft = Offset(gx, gy), size = Size(px, px * 1.5f))
        drawRect(color = barkDark.copy(alpha = 0.45f), topLeft = Offset(gx + px, gy + px * 0.5f), size = Size(px, px))
    }
}

private fun DrawScope.drawSkyScenery(
    w: Float,
    h: Float,
    unit: Float,
    cloudWhite: Color,
    skyAccent: Color
) {
    val px = (unit * 0.38f).coerceAtLeast(6f)
    // Crisp blocky GBA clouds
    val clouds = listOf(Offset(w * 0.12f, h * 0.10f), Offset(w * 0.62f, h * 0.16f), Offset(w * 0.34f, h * 0.68f))
    clouds.forEach { pos ->
        drawRect(color = skyAccent.copy(alpha = 0.25f), topLeft = Offset(pos.x, pos.y + px * 0.5f), size = Size(px * 5.2f, px * 1.8f))
        drawRect(color = cloudWhite.copy(alpha = 0.88f), topLeft = pos, size = Size(px * 5f, px * 1.5f))
        drawRect(color = cloudWhite.copy(alpha = 0.92f), topLeft = Offset(pos.x + px, pos.y - px), size = Size(px * 2.8f, px))
    }
}

private fun DrawScope.drawSeafloorScenery(
    w: Float,
    h: Float,
    unit: Float,
    aquaGlow: Color,
    trenchDark: Color
) {
    val px = (unit * 0.32f).coerceAtLeast(5f)
    // Light rays from top
    for (i in 0..3) {
        val rx = w * (0.14f + i * 0.23f)
        drawRect(color = aquaGlow.copy(alpha = 0.10f), topLeft = Offset(rx, 0f), size = Size(px * 2.4f, h * 0.72f))
    }
    // Pixel bubbles
    val bubbles = listOf(
        Offset(w * 0.15f, h * 0.22f),
        Offset(w * 0.18f, h * 0.14f),
        Offset(w * 0.78f, h * 0.30f),
        Offset(w * 0.82f, h * 0.19f),
        Offset(w * 0.48f, h * 0.12f)
    )
    bubbles.forEach { b ->
        drawRect(color = aquaGlow.copy(alpha = 0.6f), topLeft = b, size = Size(px, px))
    }
    // Seaweed/coral sill at bottom
    for (i in 0..6) {
        val sx = w * (0.06f + i * 0.14f)
        drawRect(color = trenchDark.copy(alpha = 0.7f), topLeft = Offset(sx, h - px * 2.8f), size = Size(px * 1.2f, px * 2.8f))
    }
}

private fun DrawScope.drawVolcanoScenery(
    w: Float,
    h: Float,
    unit: Float,
    magma: Color,
    charcoal: Color
) {
    val px = (unit * 0.36f).coerceAtLeast(6f)
    // Glowing lava river strip along bottom
    drawRect(color = charcoal, topLeft = Offset(0f, h - px * 3f), size = Size(w, px * 3f))
    drawRect(color = magma.copy(alpha = 0.85f), topLeft = Offset(0f, h - px * 1.6f), size = Size(w, px * 1.6f))
    // Rising pixel embers
    val embers = listOf(
        Offset(w * 0.12f, h * 0.78f),
        Offset(w * 0.29f, h * 0.62f),
        Offset(w * 0.54f, h * 0.74f),
        Offset(w * 0.76f, h * 0.56f),
        Offset(w * 0.88f, h * 0.80f),
        Offset(w * 0.42f, h * 0.22f)
    )
    embers.forEach { e ->
        drawRect(color = magma.copy(alpha = 0.75f), topLeft = e, size = Size(px * 0.85f, px * 0.85f))
    }
}

private fun DrawScope.drawStarsScenery(
    w: Float,
    h: Float,
    unit: Float,
    starGold: Color,
    nebulaViolet: Color
) {
    val px = (unit * 0.28f).coerceAtLeast(5f)
    // Subtle pixel nebula band
    drawRect(
        color = nebulaViolet.copy(alpha = 0.14f),
        topLeft = Offset(0f, h * 0.28f),
        size = Size(w, h * 0.24f)
    )
    // Twinkling pixel stars & plus-sparkles
    val stars = listOf(
        Offset(w * 0.10f, h * 0.12f),
        Offset(w * 0.26f, h * 0.25f),
        Offset(w * 0.44f, h * 0.08f),
        Offset(w * 0.68f, h * 0.19f),
        Offset(w * 0.87f, h * 0.11f),
        Offset(w * 0.16f, h * 0.72f),
        Offset(w * 0.55f, h * 0.66f),
        Offset(w * 0.82f, h * 0.78f)
    )
    stars.forEachIndexed { idx, s ->
        if (idx % 2 == 0) {
            drawRect(color = starGold.copy(alpha = 0.85f), topLeft = s, size = Size(px, px))
        } else {
            drawRect(color = starGold.copy(alpha = 0.75f), topLeft = Offset(s.x - px, s.y), size = Size(px * 3, px))
            drawRect(color = starGold.copy(alpha = 0.75f), topLeft = Offset(s.x, s.y - px), size = Size(px, px * 3))
        }
    }
}

private fun DrawScope.drawPokecenterScenery(
    w: Float,
    h: Float,
    redAccent: Color,
    gridLine: Color
) {
    // Center Poké Ball healing floor emblem (watermark)
    val radius = (minOf(w, h) * 0.30f)
    val center = Offset(w / 2f, h / 2f)
    drawCircle(
        color = redAccent.copy(alpha = 0.10f),
        radius = radius,
        center = center
    )
    drawArc(
        color = redAccent.copy(alpha = 0.16f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f)
    )
    drawLine(
        color = gridLine.copy(alpha = 0.55f),
        start = Offset(center.x - radius, center.y),
        end = Offset(center.x + radius, center.y),
        strokeWidth = 6.dp.toPx()
    )
    drawCircle(
        color = redAccent.copy(alpha = 0.22f),
        radius = radius * 0.25f,
        center = center
    )
}

private fun DrawScope.drawTilesScenery(
    w: Float,
    h: Float,
    unit: Float,
    accentA: Color,
    accentB: Color
) {
    val px = (unit * 0.35f).coerceAtLeast(6f)
    drawRect(color = accentA.copy(alpha = 0.25f), topLeft = Offset(0f, 0f), size = Size(w, px * 1.4f))
    drawRect(color = accentB.copy(alpha = 0.3f), topLeft = Offset(0f, h - px * 1.4f), size = Size(w, px * 1.4f))
}

private fun DrawScope.drawCaveScenery(
    w: Float,
    h: Float,
    unit: Float,
    crystalCyan: Color,
    rockDark: Color
) {
    val px = (unit * 0.36f).coerceAtLeast(6f)
    // Stalactites along top
    for (i in 0..7) {
        val sx = w * (0.05f + i * 0.13f)
        val len = if (i % 2 == 0) px * 2.4f else px * 1.5f
        drawRect(color = rockDark, topLeft = Offset(sx, 0f), size = Size(px * 1.5f, len))
    }
    // Glowing cave crystal flecks
    val crystals = listOf(
        Offset(w * 0.18f, h * 0.26f),
        Offset(w * 0.74f, h * 0.22f),
        Offset(w * 0.32f, h * 0.80f),
        Offset(w * 0.84f, h * 0.74f)
    )
    crystals.forEach { c ->
        drawRect(color = crystalCyan.copy(alpha = 0.65f), topLeft = c, size = Size(px, px * 1.4f))
    }
}

@Composable
fun MiniPokeBallBadge(
    isCaught: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPokemonPalette.current
    val topColor = if (isCaught) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
    val bottomColor = if (isCaught) Color.White else MaterialTheme.colorScheme.surfaceVariant
    val bandColor = if (isCaught) palette.frameOuter else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

    Canvas(modifier = modifier) {
        val d = size.minDimension
        val r = d / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawArc(
            color = topColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(d, d)
        )
        drawArc(
            color = bottomColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(d, d)
        )
        drawLine(
            color = bandColor,
            start = Offset(c.x - r, c.y),
            end = Offset(c.x + r, c.y),
            strokeWidth = d * 0.14f
        )
        drawCircle(
            color = bandColor,
            radius = r - d * 0.04f,
            center = c,
            style = Stroke(width = d * 0.09f)
        )
        drawCircle(
            color = bandColor,
            radius = r * 0.30f,
            center = c
        )
        drawCircle(
            color = if (isCaught) Color.White else bottomColor,
            radius = r * 0.16f,
            center = c
        )
    }
}

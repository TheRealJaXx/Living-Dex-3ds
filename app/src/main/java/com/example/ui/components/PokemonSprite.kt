package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.PokemonSpecies
import com.example.ui.theme.pokemonTypeColor

@Composable
fun PokemonSpriteImage(
    species: PokemonSpecies,
    isCaught: Boolean,
    modifier: Modifier = Modifier,
    showShiny: Boolean = false,
    forceColor: Boolean = false
) {
    val context = LocalContext.current
    val url = if (showShiny) species.shinySpriteUrl else species.spriteUrl
    val isColored = isCaught || forceColor

    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    val request = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .build()
    }

    SubcomposeAsyncImage(
        model = request,
        contentDescription = stringResource(id = R.string.sprite_content_desc, species.name),
        modifier = modifier,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.None,
        colorFilter = if (isColored) null else grayscaleFilter,
        alpha = if (isColored) 1f else 0.44f,
        loading = {
            CapsuleFallbackEmblem(
                isColored = isColored,
                accentColor = pokemonTypeColor(species.types.firstOrNull().orEmpty())
            )
        },
        error = {
            CapsuleFallbackEmblem(
                isColored = isColored,
                accentColor = pokemonTypeColor(species.types.firstOrNull().orEmpty())
            )
        }
    )
}

@Composable
private fun CapsuleFallbackEmblem(
    isColored: Boolean,
    accentColor: androidx.compose.ui.graphics.Color
) {
    val topColor = if (isColored) accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val bottomColor = if (isColored) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
    }
    val dividerColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.55f)) {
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
                color = dividerColor,
                start = Offset(c.x - r, c.y),
                end = Offset(c.x + r, c.y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Butt
            )
            drawCircle(
                color = dividerColor,
                radius = 3.5.dp.toPx(),
                center = c
            )
        }
    }
}

@Composable
fun PokemonTypeChip(
    typeName: String,
    modifier: Modifier = Modifier
) {
    val color = pokemonTypeColor(typeName)
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(50))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = typeName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

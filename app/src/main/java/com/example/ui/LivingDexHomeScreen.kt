package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R

@Composable
fun LivingDexHomeScreen(
    modifier: Modifier = Modifier,
    viewModel: LivingDexViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HeroVaultHeader()

                InteractiveBoxPreviewCard(
                    uiState = uiState,
                    onSlotClick = viewModel::cycleSlot,
                    onResetClick = viewModel::resetPreview
                )

                EngineNoteCard()
            }
        }
    }
}

@Composable
private fun HeroVaultHeader() {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val backgroundColor = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, outlineColor, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = surfaceColor)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_living_dex_banner_1796923076738),
                contentDescription = stringResource(id = R.string.living_dex_banner_desc),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                backgroundColor.copy(alpha = 0.15f),
                                surfaceColor.copy(alpha = 0.82f),
                                surfaceColor
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_living_dex_logo),
                        contentDescription = stringResource(id = R.string.living_dex_logo_desc),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, outlineColor, RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Surface(
                        color = primaryColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(
                            1.dp,
                            primaryColor.copy(alpha = 0.45f),
                            RoundedCornerShape(50)
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.living_dex_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = primaryColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.living_dex_headline),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stringResource(id = R.string.living_dex_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InteractiveBoxPreviewCard(
    uiState: LivingDexUiState,
    onSlotClick: (Int) -> Unit,
    onResetClick: () -> Unit
) {
    val outlineColor = MaterialTheme.colorScheme.outline
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, outlineColor, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.living_dex_preview_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor
                    )
                    Text(
                        text = stringResource(id = R.string.living_dex_box_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = onResetClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reset_box_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(id = R.string.living_dex_reset),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.living_dex_reset),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${uiState.capturedCount.toString().padStart(2, '0')} / 30",
                        style = MaterialTheme.typography.labelLarge,
                        color = secondaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                if (uiState.shinyCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(id = R.string.living_dex_legend_shiny),
                                tint = tertiaryColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${uiState.shinyCount} ${stringResource(id = R.string.living_dex_legend_shiny).uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                        shape = MaterialTheme.shapes.medium
                    )
                    .border(1.dp, outlineColor.copy(alpha = 0.7f), MaterialTheme.shapes.medium)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                uiState.slots.chunked(6).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            BoxSlotTile(
                                slot = slot,
                                onClick = { onSlotClick(slot.dexNumber) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.living_dex_ready_cta),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendPill(
                    color = MaterialTheme.colorScheme.outline,
                    label = stringResource(id = R.string.living_dex_legend_empty)
                )
                LegendPill(
                    color = secondaryColor,
                    label = stringResource(id = R.string.living_dex_legend_caught)
                )
                LegendPill(
                    color = tertiaryColor,
                    label = stringResource(id = R.string.living_dex_legend_shiny)
                )
            }
        }
    }
}

@Composable
private fun BoxSlotTile(
    slot: DexSlotUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val inkPrimary = MaterialTheme.colorScheme.onSurface
    val inkMuted = MaterialTheme.colorScheme.onSurfaceVariant

    val tileBackground by animateColorAsState(
        targetValue = when (slot.state) {
            SlotCaptureState.EMPTY -> surfaceVariant.copy(alpha = 0.4f)
            SlotCaptureState.CAUGHT -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
            SlotCaptureState.SHINY -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f)
        },
        label = "slot_bg"
    )

    val tileBorder by animateColorAsState(
        targetValue = when (slot.state) {
            SlotCaptureState.EMPTY -> outlineColor.copy(alpha = 0.55f)
            SlotCaptureState.CAUGHT -> secondaryColor.copy(alpha = 0.8f)
            SlotCaptureState.SHINY -> tertiaryColor
        },
        label = "slot_border"
    )

    val capsuleScale by animateFloatAsState(
        targetValue = when (slot.state) {
            SlotCaptureState.EMPTY -> 0.86f
            SlotCaptureState.CAUGHT -> 1f
            SlotCaptureState.SHINY -> 1.06f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "capsule_scale"
    )

    val statusText = when (slot.state) {
        SlotCaptureState.EMPTY -> stringResource(id = R.string.living_dex_legend_empty)
        SlotCaptureState.CAUGHT -> stringResource(id = R.string.living_dex_legend_caught)
        SlotCaptureState.SHINY -> stringResource(id = R.string.living_dex_legend_shiny)
    }
    val accessibilityLabel = stringResource(id = R.string.living_dex_slot_desc, slot.dexNumber, statusText)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(tileBackground)
            .border(1.dp, tileBorder, RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = accessibilityLabel }
            .testTag("dex_slot_${slot.dexNumber}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .size(20.dp)
                    .scale(capsuleScale)
            ) {
                val diameter = size.minDimension
                val radius = diameter / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                when (slot.state) {
                    SlotCaptureState.EMPTY -> {
                        drawCircle(
                            color = inkMuted.copy(alpha = 0.45f),
                            radius = radius - 1.5.dp.toPx(),
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                    SlotCaptureState.CAUGHT, SlotCaptureState.SHINY -> {
                        val topCapColor = if (slot.state == SlotCaptureState.SHINY) {
                            tertiaryColor
                        } else {
                            primaryColor
                        }
                        drawArc(
                            color = topCapColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(diameter, diameter)
                        )
                        drawArc(
                            color = inkPrimary,
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(diameter, diameter)
                        )
                        drawLine(
                            color = surfaceVariant,
                            start = Offset(center.x - radius, center.y),
                            end = Offset(center.x + radius, center.y),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Butt
                        )
                        drawCircle(
                            color = if (slot.state == SlotCaptureState.SHINY) tertiaryColor else inkPrimary,
                            radius = 3.dp.toPx(),
                            center = center
                        )
                    }
                }
            }

            Text(
                text = "#${slot.dexNumber.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelSmall,
                color = if (slot.state == SlotCaptureState.EMPTY) inkMuted else inkPrimary
            )
        }
    }
}

@Composable
private fun LegendPill(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EngineNoteCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = stringResource(id = R.string.living_dex_engine_note_title),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(id = R.string.living_dex_engine_note_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(id = R.string.living_dex_engine_note_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

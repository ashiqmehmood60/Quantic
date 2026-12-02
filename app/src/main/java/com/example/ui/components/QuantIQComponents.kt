package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AVATAR_OPTIONS
import com.example.model.AvatarOption
import com.example.model.ChartSpec
import com.example.model.GameMode
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuantIQPalette
import com.example.ui.theme.quantColors

fun GameMode.themedAccent(colors: QuantIQPalette): Color = when (this) {
    GameMode.NUMBER_SEQUENCE -> colors.electricBlue
    GameMode.SPEED_MATH -> colors.amber
    GameMode.LOGICAL_REASONING -> colors.neonViolet
    GameMode.PERCENTAGE_RATIO -> colors.emerald
    GameMode.DATA_INTERPRETATION -> colors.cyberBlue
    GameMode.REAL_LIFE_MISSIONS -> colors.luminousPurple
}

fun GameMode.onThemedAccent(colors: QuantIQPalette): Color =
    if (colors.isDark) DeepNavy else Color.White

fun AvatarOption.themedColor(colors: QuantIQPalette): Color = when (id) {
    "cosmic_owl" -> colors.electricBlue
    "cyber_fox" -> colors.amber
    "quantum_bot" -> colors.neonViolet
    "nebula_mage" -> colors.luminousPurple
    "matrix_knight" -> colors.emerald
    else -> colors.cyberBlue
}

@Composable
fun QuantIQBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.quantColors
    val bg = MaterialTheme.colorScheme.background
    val primary = colors.electricBlue
    val secondary = colors.neonViolet

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (colors.isDark) {
                        listOf(
                            bg,
                            Color(0xFF0A102B),
                            Color(0xFF140D33)
                        )
                    } else {
                        listOf(
                            bg,
                            Color(0xFFEEF3FF),
                            Color(0xFFECE8FF)
                        )
                    }
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = if (colors.isDark) 0.13f else 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = if (colors.isDark) 0.15f else 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.55f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.55f),
                radius = size.width * 0.55f
            )
        }
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Color = MaterialTheme.quantColors.cardBorder,
    containerColor: Color = MaterialTheme.quantColors.cardSurface.copy(alpha = 0.94f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, accentBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun QuantIQLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = MaterialTheme.quantColors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 42.dp else 48.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.linearGradient(listOf(colors.electricBlue, colors.neonViolet))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Q",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 23.sp else 26.sp
                ),
                color = Color.White
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "QuantIQ",
                style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!compact) {
                Text(
                    text = "Train Your Brain. Challenge Your Limits.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AvatarBadge(
    avatarId: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.quantColors
    val option = AVATAR_OPTIONS.firstOrNull { it.id == avatarId } ?: AVATAR_OPTIONS.first()
    val tint = option.themedColor(colors)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tint.copy(alpha = if (colors.isDark) 0.22f else 0.14f))
            .border(2.dp, Brush.linearGradient(listOf(tint, colors.neonViolet)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = option.symbol,
            fontSize = (size.value * 0.48f).sp
        )
    }
}

@Composable
fun AnimatedXpBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val colors = MaterialTheme.quantColors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "xp_bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(colors.cardSurfaceElevated)
            .border(0.5.dp, colors.cardBorder, RoundedCornerShape(50))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(colors.electricBlue, colors.neonViolet)))
        )
    }
}

@Composable
fun StatBadgePill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.quantColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = if (colors.isDark) 0.42f else 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyTrendChart(
    values: List<Long>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.quantColors
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val safeValues = List(7) { idx -> values.getOrElse(idx) { 0L }.toFloat() }
    val maxVal = (safeValues.maxOrNull() ?: 1f).coerceAtLeast(50f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        safeValues.forEachIndexed { idx, value ->
            val ratio by animateFloatAsState(
                targetValue = (value / maxVal).coerceIn(0.08f, 1f),
                animationSpec = tween(600),
                label = "bar_$idx"
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (value > 0f) {
                    Text(
                        text = value.toInt().toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyberBlue
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height((64 * ratio).dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(
                            if (value > 0f) {
                                Brush.verticalGradient(listOf(colors.electricBlue, colors.neonViolet))
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        colors.cardSurfaceElevated,
                                        colors.cardSurfaceElevated
                                    )
                                )
                            }
                        )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = days[idx],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun InteractiveChartView(
    chartSpec: ChartSpec,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.quantColors
    val palette = listOf(
        colors.electricBlue,
        colors.neonViolet,
        colors.amber,
        colors.emerald,
        colors.luminousPurple
    )
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        accentBorder = colors.electricBlue.copy(alpha = 0.4f)
    ) {
        Text(
            text = chartSpec.title,
            style = MaterialTheme.typography.titleSmall,
            color = colors.cyberBlue
        )
        Spacer(Modifier.height(12.dp))

        when (chartSpec) {
            is ChartSpec.BarChartSpec -> {
                val maxVal = (chartSpec.entries.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartSpec.entries.forEachIndexed { idx, (label, value) ->
                        val color = palette[idx % palette.size]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = value.toInt().toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = valueColor
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(((value / maxVal) * 90f).coerceAtLeast(10f).dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(Brush.verticalGradient(listOf(color, color.copy(alpha = 0.65f))))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = labelColor
                            )
                        }
                    }
                }
            }

            is ChartSpec.PieChartSpec -> {
                val total = chartSpec.slices.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(1f)
                val centerHoleColor = colors.cardSurface
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(118.dp)) {
                        var startAngle = -90f
                        chartSpec.slices.forEachIndexed { idx, (_, value) ->
                            val sweep = (value / total) * 360f
                            drawArc(
                                color = palette[idx % palette.size],
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                size = Size(size.width, size.height)
                            )
                            startAngle += sweep
                        }
                        drawCircle(
                            color = centerHoleColor,
                            radius = size.minDimension * 0.24f
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        chartSpec.slices.forEachIndexed { idx, (label, value) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(palette[idx % palette.size])
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "$label: ${value.toInt()}%",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = valueColor
                                )
                            }
                        }
                    }
                }
            }

            is ChartSpec.LineGraphSpec -> {
                val maxVal = (chartSpec.points.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
                val dotCenterColor = colors.cardSurface
                Column(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        for (g in 0..2) {
                            val gy = size.height * (g / 2f)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, gy),
                                end = Offset(size.width, gy),
                                strokeWidth = 1.5f
                            )
                        }
                        val count = chartSpec.points.size
                        if (count > 1) {
                            val stepX = size.width / (count - 1).toFloat()
                            val path = Path()
                            val coords = chartSpec.points.mapIndexed { i, (_, v) ->
                                val x = i * stepX
                                val y = size.height - ((v / maxVal) * size.height * 0.85f) - 6f
                                Offset(x, y)
                            }
                            coords.forEachIndexed { i, pt ->
                                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                            }
                            drawPath(
                                path = path,
                                brush = Brush.horizontalGradient(listOf(colors.electricBlue, colors.neonViolet)),
                                style = Stroke(width = 6f, cap = StrokeCap.Round)
                            )
                            coords.forEach { pt ->
                                drawCircle(color = colors.electricBlue, radius = 9f, center = pt)
                                drawCircle(color = dotCenterColor, radius = 4f, center = pt)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        chartSpec.points.forEach { (lbl, v) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = v.toInt().toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.cyberBlue
                                )
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = labelColor
                                )
                            }
                        }
                    }
                }
            }

            is ChartSpec.TableSpec -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.electricBlue.copy(alpha = if (colors.isDark) 0.16f else 0.11f), RoundedCornerShape(8.dp))
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                    ) {
                        chartSpec.headers.forEach { h ->
                            Text(
                                text = h,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cyberBlue,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    chartSpec.rows.forEach { row ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp, horizontal = 6.dp)
                        ) {
                            row.forEachIndexed { idx, cell ->
                                Text(
                                    text = cell,
                                    modifier = Modifier.weight(1f),
                                    style = if (idx == 0) MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                    else MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = valueColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

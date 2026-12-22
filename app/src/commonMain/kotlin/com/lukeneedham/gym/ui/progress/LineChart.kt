package com.lukeneedham.gym.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.gym.generated.resources.Res
import com.lukeneedham.gym.generated.resources.progress_date
import com.lukeneedham.gym.ui.components.AppText
import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A line through the points, one for each workout and evenly spaced: the highest and the lowest value on the left, the first and
 * the last date below.
 */
@Composable
internal fun LineChart(points: List<ProgressPoint>, modifier: Modifier = Modifier) {
    if (points.isEmpty()) return
    val colors = AppTheme.current.colors
    val lineColor = colors.accent.background
    val gridColor = colors.border
    val minValue = points.minOf { it.value }
    val maxValue = points.maxOf { it.value }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(modifier = Modifier.height(200.dp), verticalArrangement = Arrangement.SpaceBetween) {
                AppText(text = formatWeight(maxValue), fontSize = 12.sp)
                AppText(text = formatWeight(minValue), fontSize = 12.sp)
            }
            Canvas(modifier = Modifier.weight(1f).height(200.dp)) {
                val inset = 8.dp.toPx()
                val width = size.width - 2 * inset
                val height = size.height - 2 * inset
                val range = maxValue - minValue
                val offsets = points.mapIndexed { index, point ->
                    val x = if (points.size == 1) size.width / 2 else inset + width * index / (points.size - 1)
                    // Without a range (one value, or all the same) the line runs through the middle
                    val y = if (range == 0.0) size.height / 2 else inset + height - (height * ((point.value - minValue) / range)).toFloat()
                    Offset(x, y)
                }
                drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
                drawLine(gridColor, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.dp.toPx())
                if (offsets.size > 1) {
                    val path = Path().apply {
                        moveTo(offsets.first().x, offsets.first().y)
                        offsets.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                }
                offsets.forEach { drawCircle(lineColor, radius = 5.dp.toPx(), center = it) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(start = 32.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            AppText(text = dateLabel(points.first().date), fontSize = 12.sp)
            if (points.size > 1) AppText(text = dateLabel(points.last().date), fontSize = 12.sp)
        }
    }
}

@Composable
private fun dateLabel(date: LocalDate): String =
    stringResource(Res.string.progress_date, date.dayOfMonth, date.month.ordinal + 1)

@Preview
@Composable
private fun Preview() {
    val points = listOf(
        ProgressPoint(LocalDate(2026, 11, 3), 55.0),
        ProgressPoint(LocalDate(2026, 11, 10), 57.5),
        ProgressPoint(LocalDate(2026, 11, 17), 57.5),
        ProgressPoint(LocalDate(2026, 11, 24), 60.0),
        ProgressPoint(LocalDate(2026, 12, 1), 62.5),
    )
    AppTheme { LineChart(points = points) }
}

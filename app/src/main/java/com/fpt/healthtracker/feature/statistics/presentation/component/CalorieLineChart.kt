package com.fpt.healthtracker.feature.statistics.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.statistics.domain.model.DailyCalorieStatistic
import kotlin.math.max

@Composable
fun CalorieLineChart(
    data: List<DailyCalorieStatistic>,
    modifier: Modifier = Modifier
) {
    val consumedColor = MaterialTheme.colorScheme.primary
    val burnedColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maximumCalories = max(
        data.maxOfOrNull {
            max(it.consumedCalories, it.burnedCalories)
        } ?: 0.0,
        1.0
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            ChartLegend(
                color = consumedColor,
                label = stringResource(R.string.statistics_legend_consumed)
            )
            Spacer(modifier = Modifier.size(20.dp))
            ChartLegend(
                color = burnedColor,
                label = stringResource(R.string.statistics_legend_burned)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            repeat(4) { index ->
                val y = size.height * index / 3f
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (data.isEmpty()) return@Canvas

            val distanceBetweenPoints = if (data.size > 1) {
                size.width / (data.size - 1)
            } else {
                0f
            }

            fun point(index: Int, calories: Double): Offset {
                return Offset(
                    x = index * distanceBetweenPoints,
                    y = size.height - (
                        calories / maximumCalories * size.height
                    ).toFloat()
                )
            }

            fun drawCalorieLine(
                color: Color,
                calories: (DailyCalorieStatistic) -> Double
            ) {
                val path = Path()

                data.forEachIndexed { index, item ->
                    val currentPoint = point(index, calories(item))
                    if (index == 0) {
                        path.moveTo(currentPoint.x, currentPoint.y)
                    } else {
                        path.lineTo(currentPoint.x, currentPoint.y)
                    }
                }

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                data.forEachIndexed { index, item ->
                    drawCircle(
                        color = color,
                        radius = 4.dp.toPx(),
                        center = point(index, calories(item))
                    )
                }
            }

            drawCalorieLine(
                color = consumedColor,
                calories = { it.consumedCalories }
            )
            drawCalorieLine(
                color = burnedColor,
                calories = { it.burnedCalories }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        ChartDateLabels(data = data)
    }
}

@Composable
private fun ChartLegend(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color = color, shape = CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

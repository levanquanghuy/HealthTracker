package com.fpt.healthtracker.feature.statistics.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fpt.healthtracker.R
import com.fpt.healthtracker.core.util.formatQuantity
import com.fpt.healthtracker.core.util.formatCompactDayMonth
import com.fpt.healthtracker.feature.statistics.domain.model.DailyCalorieStatistic
import kotlin.math.max

@Composable
fun CalorieBarChart(
    data: List<DailyCalorieStatistic>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maximumCalories = max(
        data.maxOfOrNull { it.consumedCalories } ?: 0.0,
        1.0
    )

    Column(modifier = modifier) {
        Text(
            text = stringResource(
                R.string.statistics_chart_maximum,
                formatQuantity(maximumCalories)
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.End)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(top = 8.dp)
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

            val spaceForOneBar = size.width / data.size
            val barWidth = spaceForOneBar * 0.55f

            data.forEachIndexed { index, item ->
                val barHeight = (
                    item.consumedCalories / maximumCalories * size.height
                ).toFloat()
                val left = index * spaceForOneBar + (spaceForOneBar - barWidth) / 2

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }

        ChartDateLabels(data = data)
    }
}

@Composable
internal fun ChartDateLabels(
    data: List<DailyCalorieStatistic>,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        data.forEach { item ->
            Text(
                text = item.date.formatCompactDayMonth(locale),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

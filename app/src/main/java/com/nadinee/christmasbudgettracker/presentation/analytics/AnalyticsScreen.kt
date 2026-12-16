package com.nadinee.christmasbudgettracker.presentation.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import com.nadinee.christmasbudgettracker.presentation.components.FestiveHeroCanvas
import com.nadinee.christmasbudgettracker.presentation.components.chartColor
import com.nadinee.christmasbudgettracker.ui.theme.Champagne
import com.nadinee.christmasbudgettracker.ui.theme.ChampagneTint
import com.nadinee.christmasbudgettracker.ui.theme.Cream
import com.nadinee.christmasbudgettracker.ui.theme.DeepGreen
import com.nadinee.christmasbudgettracker.ui.theme.FestiveCrimson
import com.nadinee.christmasbudgettracker.ui.theme.ForestGreen
import com.nadinee.christmasbudgettracker.ui.theme.OnChampagneContainer
import com.nadinee.christmasbudgettracker.ui.theme.OnErrorContainer
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceDark
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceVariant
import com.nadinee.christmasbudgettracker.ui.theme.SoftGray
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceLow
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceWhite
import com.nadinee.christmasbudgettracker.ui.theme.WarmRed
import com.nadinee.christmasbudgettracker.ui.theme.WarmRedTint

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(ForestGreen, DeepGreen)))
                    .border(
                        width = 1.dp,
                        color = Champagne.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
            ) {
                FestiveHeroCanvas(
                    modifier = Modifier.matchParentSize(),
                    showBauble = false,
                    showSnowflakeWatermark = false
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = ForestGreen,
                        border = BorderStroke(1.dp, Champagne.copy(alpha = 0.5f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to Dashboard",
                                tint = Cream
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Holiday Analytics",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Cream
                        )
                        Text(
                            text = "Season 2026 · Budget insights",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneTint
                        )
                    }
                }
            }
        }

        // 1. Planned vs Actual
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, SoftGray)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Planned vs Actual",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurfaceDark
                        )
                        Surface(
                            color = if (state.isOverBudget) WarmRedTint else ChampagneTint,
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (state.isOverBudget) "Over Budget" else "On Track",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.isOverBudget) OnErrorContainer else OnChampagneContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceLow)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Planned Budget", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text(
                                text = CurrencyFormatter.formatCents(state.plannedBudgetCents, state.currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestGreen
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceLow)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Actual Spent", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text(
                                text = CurrencyFormatter.formatCents(state.actualSpentCents, state.currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = FestiveCrimson
                            )
                        }
                    }

                    val fillFraction = state.utilizedPercent.coerceIn(0, 100) / 100f
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(SoftGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .height(12.dp)
                                    .clip(CircleShape)
                                    .background(if (state.isOverBudget) WarmRed else ForestGreen)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${state.utilizedPercent}% utilized",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = if (state.isOverBudget) {
                                    "${CurrencyFormatter.formatCents(state.actualSpentCents - state.plannedBudgetCents, state.currency)} over"
                                } else {
                                    "${CurrencyFormatter.formatCents(state.remainingCents, state.currency)} remaining"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.isOverBudget) FestiveCrimson else ForestGreen
                            )
                        }
                    }
                }
            }
        }

        // 1.5 Key Holiday Insights (Avg Purchase, Top Category, Daily Safe-to-Spend)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, SoftGray)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Avg. Purchase",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatCents(state.averageExpenseCents, state.currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = OnSurfaceDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val countText = if (state.expenseCount == 1) "1 purchase" else "${state.expenseCount} purchases"
                            Text(
                                text = if (state.expenseCount > 0) countText else "No purchases yet",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, SoftGray)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = FestiveCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Top Category",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                            Text(
                                text = state.topCategory?.category?.displayName ?: "—",
                                style = MaterialTheme.typography.titleLarge,
                                color = OnSurfaceDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.topCategory?.let { top ->
                                    "${CurrencyFormatter.formatCompactCents(top.amountCents, state.currency)} · ${top.sharePercent}%"
                                } ?: "No expenses yet",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.isOverBudget) WarmRedTint else SurfaceLow
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (state.isOverBudget) FestiveCrimson.copy(alpha = 0.35f) else Champagne.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (state.isOverBudget) FestiveCrimson else ForestGreen,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AcUnit,
                                        contentDescription = null,
                                        tint = Cream,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Daily Safe-to-Spend",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (state.isOverBudget) OnErrorContainer else OnSurfaceDark
                                )
                                val daysText = if (state.daysUntilChristmas == 1) {
                                    "Christmas Day"
                                } else {
                                    "${state.daysUntilChristmas} days left until Dec 25"
                                }
                                Text(
                                    text = if (state.isOverBudget) {
                                        "Budget limit reached · $daysText"
                                    } else {
                                        "$daysText · stay on track"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (state.isOverBudget) OnErrorContainer else OnSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "${CurrencyFormatter.formatCents(state.dailySafeToSpendCents, state.currency)}/day",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (state.isOverBudget) FestiveCrimson else ForestGreen
                        )
                    }
                }
            }
        }

        // 2. Category Share Donut Chart
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, SoftGray)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Category Share",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurfaceDark
                        )
                        Text(
                            text = "Distribution of ${CurrencyFormatter.formatCents(state.actualSpentCents, state.currency)} spent",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }

                    val activeCategories = state.categories.filter { it.amountCents > 0L }
                    if (activeCategories.isEmpty()) {
                        Text(
                            text = "Add expenses to view category breakdown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(128.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(128.dp)) {
                                    val strokeWidth = 18.dp.toPx()
                                    var startAngle = -90f
                                    activeCategories.forEach { item ->
                                        val sweep = if (state.actualSpentCents > 0L) {
                                            (item.amountCents.toFloat() / state.actualSpentCents.toFloat()) * 360f
                                        } else {
                                            0f
                                        }
                                        drawArc(
                                            color = item.category.chartColor(),
                                            startAngle = startAngle,
                                            sweepAngle = sweep,
                                            useCenter = false,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                        startAngle += sweep
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Spent", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                    Text(
                                        text = CurrencyFormatter.formatCompactCents(state.actualSpentCents, state.currency),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ForestGreen
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                activeCategories.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(item.category.chartColor())
                                            )
                                            Text(
                                                text = item.category.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceDark
                                            )
                                        }
                                        Text(
                                            text = "${item.sharePercent}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. By Category Bar Chart
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, SoftGray)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "By Category",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurfaceDark
                    )

                    state.categories.forEach { item ->
                        val ratio = if (state.maxCategoryCents > 0L) {
                            item.amountCents.toFloat() / state.maxCategoryCents.toFloat()
                        } else {
                            0f
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.category.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurfaceDark
                                )
                                Text(
                                    text = CurrencyFormatter.formatCents(item.amountCents, state.currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurfaceDark
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceLow)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceIn(0f, 1f))
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .background(item.category.chartColor())
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

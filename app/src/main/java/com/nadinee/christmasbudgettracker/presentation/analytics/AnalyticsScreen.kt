package com.nadinee.christmasbudgettracker.presentation.analytics

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import com.nadinee.christmasbudgettracker.presentation.components.FestiveHeroCanvas
import com.nadinee.christmasbudgettracker.presentation.components.chartColor
import com.nadinee.christmasbudgettracker.presentation.components.containerBg
import com.nadinee.christmasbudgettracker.presentation.components.iconTint
import com.nadinee.christmasbudgettracker.presentation.components.iconVector
import com.nadinee.christmasbudgettracker.ui.theme.Champagne
import com.nadinee.christmasbudgettracker.ui.theme.ChampagneTint
import com.nadinee.christmasbudgettracker.ui.theme.Cream
import com.nadinee.christmasbudgettracker.ui.theme.DeepGreen
import com.nadinee.christmasbudgettracker.ui.theme.EvergreenTint
import com.nadinee.christmasbudgettracker.ui.theme.FestiveCrimson
import com.nadinee.christmasbudgettracker.ui.theme.ForestGreen
import com.nadinee.christmasbudgettracker.ui.theme.OnChampagneContainer
import com.nadinee.christmasbudgettracker.ui.theme.OnErrorContainer
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceDark
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceVariant
import com.nadinee.christmasbudgettracker.ui.theme.OutlineMuted
import com.nadinee.christmasbudgettracker.ui.theme.SoftGray
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceLow
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceWhite
import com.nadinee.christmasbudgettracker.ui.theme.WarmRed
import com.nadinee.christmasbudgettracker.ui.theme.WarmRedTint
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var animateIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateIn = true
    }

    val chartReveal by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "chartReveal"
    )

    val activeCategories = remember(state.categories) {
        state.categories.filter { it.amountCents > 0L }
    }
    val selectedCategoryItem = remember(selectedCategory, activeCategories) {
        activeCategories.firstOrNull { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Festive Header with Bauble & Countdown Subtitle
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
                    showBauble = true,
                    showSnowflakeWatermark = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 64.dp, top = 22.dp, bottom = 22.dp),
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

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Holiday Analytics",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Cream
                        )
                        val countdownLabel = if (state.daysUntilChristmas == 1) {
                            "Christmas Day!"
                        } else {
                            "${state.daysUntilChristmas} days to Dec 25"
                        }
                        Text(
                            text = "Season 2026 · $countdownLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneTint
                        )
                    }
                }
            }
        }

        // 2. Daily Safe-to-Spend Spotlight Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.isOverBudget) WarmRedTint else SurfaceLow
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (state.isOverBudget) FestiveCrimson.copy(alpha = 0.4f) else Champagne.copy(alpha = 0.85f)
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.isOverBudget) FestiveCrimson else ForestGreen,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AcUnit,
                                    contentDescription = null,
                                    tint = Cream,
                                    modifier = Modifier.size(20.dp)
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
                                    "$daysText · pace gently"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.isOverBudget) OnErrorContainer else OnSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (state.isOverBudget) FestiveCrimson.copy(alpha = 0.25f) else SoftGray
                        )
                    ) {
                        Text(
                            text = "${CurrencyFormatter.formatCompactCents(state.dailySafeToSpendCents, state.currency)}/d",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isOverBudget) FestiveCrimson else ForestGreen,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // 3. Key Metric Pair: Avg Purchase + Top Category
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EvergreenTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Avg. Purchase",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatCents(state.averageExpenseCents, state.currency),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val top = state.topCategory
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(top?.category?.containerBg() ?: WarmRedTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = top?.category?.iconVector() ?: Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = top?.category?.iconTint() ?: FestiveCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Top Category",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Text(
                            text = top?.category?.displayName ?: "—",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnSurfaceDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = top?.let {
                                "${CurrencyFormatter.formatCompactCents(it.amountCents, state.currency)} · ${it.sharePercent}% share"
                            } ?: "No expenses yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4. Planned vs Actual Progress Card
        item {
            val targetProgress = (state.utilizedPercent.coerceIn(0, 100) / 100f) * chartReveal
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceLow)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("Planned", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text(
                                text = CurrencyFormatter.formatCompactCents(state.plannedBudgetCents, state.currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceLow)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("Spent", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            Text(
                                text = CurrencyFormatter.formatCompactCents(state.actualSpentCents, state.currency),
                                style = MaterialTheme.typography.titleLarge,
                                color = FestiveCrimson,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (state.isOverBudget) WarmRedTint else EvergreenTint.copy(alpha = 0.5f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (state.isOverBudget) "Over" else "Left",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.isOverBudget) OnErrorContainer else ForestGreen
                            )
                            Text(
                                text = CurrencyFormatter.formatCompactCents(
                                    if (state.isOverBudget) state.actualSpentCents - state.plannedBudgetCents else state.remainingCents,
                                    state.currency
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (state.isOverBudget) FestiveCrimson else ForestGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(SoftGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(targetProgress)
                                    .height(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            if (state.isOverBudget) {
                                                listOf(FestiveCrimson, WarmRed)
                                            } else {
                                                listOf(ForestGreen, DeepGreen)
                                            }
                                        )
                                    )
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${state.utilizedPercent}% of budget used",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = if (state.isOverBudget) {
                                    "Exceeds by ${CurrencyFormatter.formatCents(state.actualSpentCents - state.plannedBudgetCents, state.currency)}"
                                } else {
                                    "${100 - state.utilizedPercent.coerceIn(0, 100)}% headroom"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.isOverBudget) FestiveCrimson else ForestGreen
                            )
                        }
                    }
                }
            }
        }

        // 5. Interactive Segmented Donut Chart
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Category Share",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurfaceDark
                            )
                            Text(
                                text = if (selectedCategoryItem != null) {
                                    "Tap again to view all categories"
                                } else {
                                    "Tap a slice or row to inspect"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }

                        if (selectedCategoryItem != null) {
                            Surface(
                                onClick = { selectedCategory = null },
                                shape = CircleShape,
                                color = SurfaceLow,
                                border = BorderStroke(1.dp, SoftGray)
                            ) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (activeCategories.isEmpty()) {
                        Text(
                            text = "Add expenses to view your interactive category breakdown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    } else {
                        val gapDegrees = if (activeCategories.size > 1) 4f else 0f
                        val totalGap = gapDegrees * activeCategories.size
                        val usableDegrees = (360f - totalGap).coerceAtLeast(180f)

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(172.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .size(172.dp)
                                        .pointerInput(activeCategories, state.actualSpentCents) {
                                            detectTapGestures { tapOffset ->
                                                val cx = size.width / 2f
                                                val cy = size.height / 2f
                                                val dx = tapOffset.x - cx
                                                val dy = tapOffset.y - cy
                                                val dist = hypot(dx, dy)
                                                val innerHit = size.width * 0.24f
                                                if (dist < innerHit) {
                                                    selectedCategory = null
                                                    return@detectTapGestures
                                                }
                                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                                if (angle < 0f) angle += 360f

                                                var cursor = 0f
                                                for (item in activeCategories) {
                                                    val rawSweep = if (state.actualSpentCents > 0L) {
                                                        (item.amountCents.toFloat() / state.actualSpentCents.toFloat()) * usableDegrees
                                                    } else 0f
                                                    val span = rawSweep + gapDegrees
                                                    if (angle in cursor..(cursor + span)) {
                                                        selectedCategory = if (selectedCategory == item.category) null else item.category
                                                        break
                                                    }
                                                    cursor += span
                                                }
                                            }
                                        }
                                ) {
                                    val baseStroke = 20.dp.toPx()
                                    val selectedStroke = 26.dp.toPx()
                                    val inset = selectedStroke / 2f + 2.dp.toPx()
                                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                                    val topLeft = Offset(inset, inset)

                                    // Subtle track ring
                                    drawArc(
                                        color = SurfaceLow,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = baseStroke)
                                    )

                                    var startAngle = -90f
                                    activeCategories.forEach { item ->
                                        val fullSweep = if (state.actualSpentCents > 0L) {
                                            (item.amountCents.toFloat() / state.actualSpentCents.toFloat()) * usableDegrees
                                        } else {
                                            0f
                                        }
                                        val isSelected = selectedCategory == item.category
                                        val isDimmed = selectedCategory != null && !isSelected
                                        val color = item.category.chartColor().copy(
                                            alpha = if (isDimmed) 0.35f else 1f
                                        )
                                        val animatedSweep = (fullSweep * chartReveal).coerceAtLeast(0.5f)
                                        drawArc(
                                            color = color,
                                            startAngle = startAngle,
                                            sweepAngle = animatedSweep,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(
                                                width = if (isSelected) selectedStroke else baseStroke,
                                                cap = StrokeCap.Round
                                            )
                                        )
                                        startAngle += fullSweep + gapDegrees
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                ) {
                                    Text(
                                        text = selectedCategoryItem?.category?.displayName ?: "Total Spent",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatCompactCents(
                                            selectedCategoryItem?.amountCents ?: state.actualSpentCents,
                                            state.currency
                                        ),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = selectedCategoryItem?.category?.chartColor() ?: ForestGreen,
                                        maxLines = 1
                                    )
                                    if (selectedCategoryItem != null) {
                                        Text(
                                            text = "${selectedCategoryItem.sharePercent}% of total",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Interactive Legend Rows
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                activeCategories.forEach { item ->
                                    val isSelected = selectedCategory == item.category
                                    val countWord = if (item.itemCount == 1) "item" else "items"
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) SurfaceLow else Color.Transparent)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        color = Champagne,
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable {
                                                selectedCategory = if (isSelected) null else item.category
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(item.category.chartColor())
                                            )
                                            Column {
                                                Text(
                                                    text = item.category.displayName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = OnSurfaceDark
                                                )
                                                Text(
                                                    text = "${item.itemCount} $countWord",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OutlineMuted
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = CurrencyFormatter.formatCompactCents(item.amountCents, state.currency),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurfaceDark
                                            )
                                            Text(
                                                text = "${item.sharePercent}%",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isSelected) ForestGreen else OnSurfaceVariant,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Spending Timeline (Daily Bar Chart)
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Spending Timeline",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurfaceDark
                            )
                            Text(
                                text = if (state.dailyTrend.isEmpty()) {
                                    "Recent daily activity"
                                } else {
                                    "Last ${state.dailyTrend.size} active days"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }

                        state.peakDay?.let { peak ->
                            Surface(
                                shape = CircleShape,
                                color = WarmRedTint
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = FestiveCrimson,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Peak ${peak.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    if (state.dailyTrend.isEmpty()) {
                        Text(
                            text = "Add expenses to see your daily spending rhythm.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceLow)
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            state.dailyTrend.forEach { day ->
                                val barFraction = if (state.maxDailyCents > 0L) {
                                    ((day.amountCents.toFloat() / state.maxDailyCents.toFloat()) * chartReveal)
                                        .coerceIn(0.08f, 1f)
                                } else {
                                    0.08f
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Text(
                                        text = CurrencyFormatter.formatCompactCents(day.amountCents, state.currency),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (day.isPeak) FestiveCrimson else OnSurfaceVariant,
                                        fontWeight = if (day.isPeak) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .fillMaxHeight(barFraction)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        if (day.isPeak) {
                                                            listOf(FestiveCrimson, WarmRed)
                                                        } else {
                                                            listOf(ForestGreen, DeepGreen)
                                                        }
                                                    )
                                                )
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = day.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (day.isPeak) OnSurfaceDark else OutlineMuted,
                                        fontWeight = if (day.isPeak) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. By Category Breakdown with Icons & Counts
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "By Category",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurfaceDark
                    )

                    state.categories.forEach { item ->
                        val ratio = if (state.maxCategoryCents > 0L) {
                            (item.amountCents.toFloat() / state.maxCategoryCents.toFloat()) * chartReveal
                        } else {
                            0f
                        }
                        val countLabel = if (item.itemCount == 1) "1 purchase" else "${item.itemCount} purchases"
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(item.category.containerBg()),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.category.iconVector(),
                                            contentDescription = null,
                                            tint = item.category.iconTint(),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = item.category.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurfaceDark
                                        )
                                        Text(
                                            text = if (item.itemCount > 0) "$countLabel · ${item.sharePercent}%" else "No purchases",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OutlineMuted
                                        )
                                    }
                                }
                                Text(
                                    text = CurrencyFormatter.formatCents(item.amountCents, state.currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (item.amountCents > 0L) OnSurfaceDark else OutlineMuted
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

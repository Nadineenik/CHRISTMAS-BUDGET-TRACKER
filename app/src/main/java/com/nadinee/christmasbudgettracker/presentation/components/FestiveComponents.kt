package com.nadinee.christmasbudgettracker.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.ui.theme.Champagne
import com.nadinee.christmasbudgettracker.ui.theme.ChampagneTint
import com.nadinee.christmasbudgettracker.ui.theme.Cream
import com.nadinee.christmasbudgettracker.ui.theme.DeepGreen
import com.nadinee.christmasbudgettracker.ui.theme.EvergreenTint
import com.nadinee.christmasbudgettracker.ui.theme.FestiveCrimson
import com.nadinee.christmasbudgettracker.ui.theme.ForestGreen
import com.nadinee.christmasbudgettracker.ui.theme.OnChampagneContainer
import com.nadinee.christmasbudgettracker.ui.theme.OnErrorContainer
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceVariant
import com.nadinee.christmasbudgettracker.ui.theme.OutlineMuted
import com.nadinee.christmasbudgettracker.ui.theme.SoftGray
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceLow
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceWhite
import com.nadinee.christmasbudgettracker.ui.theme.WarmRed
import com.nadinee.christmasbudgettracker.ui.theme.WarmRedTint
import kotlin.math.cos
import kotlin.math.sin

fun ExpenseCategory.iconVector(): ImageVector = when (this) {
    ExpenseCategory.GIFTS -> Icons.Outlined.CardGiftcard
    ExpenseCategory.DECORATIONS -> Icons.Outlined.Park
    ExpenseCategory.FOOD -> Icons.Outlined.BakeryDining
    ExpenseCategory.TRAVEL -> Icons.Outlined.Train
    ExpenseCategory.ENTERTAINMENT -> Icons.Outlined.TheaterComedy
    ExpenseCategory.OTHER -> Icons.Outlined.AutoAwesome
}

fun ExpenseCategory.containerBg(): Color = when (this) {
    ExpenseCategory.GIFTS -> ChampagneTint
    ExpenseCategory.DECORATIONS -> EvergreenTint
    ExpenseCategory.FOOD -> WarmRedTint
    ExpenseCategory.TRAVEL -> SurfaceLow
    ExpenseCategory.ENTERTAINMENT -> ChampagneTint
    ExpenseCategory.OTHER -> SurfaceLow
}

fun ExpenseCategory.iconTint(): Color = when (this) {
    ExpenseCategory.GIFTS -> OnChampagneContainer
    ExpenseCategory.DECORATIONS -> ForestGreen
    ExpenseCategory.FOOD -> OnErrorContainer
    ExpenseCategory.TRAVEL -> ForestGreen
    ExpenseCategory.ENTERTAINMENT -> OnChampagneContainer
    ExpenseCategory.OTHER -> OnSurfaceVariant
}

fun ExpenseCategory.chartColor(): Color = when (this) {
    ExpenseCategory.GIFTS -> FestiveCrimson
    ExpenseCategory.DECORATIONS -> DeepGreen
    ExpenseCategory.FOOD -> WarmRed
    ExpenseCategory.TRAVEL -> ForestGreen
    ExpenseCategory.ENTERTAINMENT -> Champagne
    ExpenseCategory.OTHER -> OutlineMuted
}

@Composable
fun CategoryIconBox(
    category: ExpenseCategory,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(category.containerBg()),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = category.iconVector(),
            contentDescription = category.displayName,
            tint = category.iconTint(),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun FestiveHeroCanvas(
    modifier: Modifier = Modifier,
    showBauble: Boolean = true,
    showSnowflakeWatermark: Boolean = true
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Soft snow dots
        drawCircle(Cream.copy(alpha = 0.25f), radius = 2.5.dp.toPx(), center = Offset(w * 0.10f, h * 0.12f))
        drawCircle(Champagne.copy(alpha = 0.45f), radius = 1.8.dp.toPx(), center = Offset(w * 0.30f, h * 0.08f))
        drawCircle(Cream.copy(alpha = 0.20f), radius = 2.0.dp.toPx(), center = Offset(w * 0.62f, h * 0.14f))
        drawCircle(Champagne.copy(alpha = 0.35f), radius = 3.0.dp.toPx(), center = Offset(w * 0.90f, h * 0.10f))
        drawCircle(Cream.copy(alpha = 0.20f), radius = 1.6.dp.toPx(), center = Offset(w * 0.18f, h * 0.34f))
        drawCircle(Cream.copy(alpha = 0.22f), radius = 2.0.dp.toPx(), center = Offset(w * 0.80f, h * 0.40f))

        // Hanging gold star
        val starX = w * 0.75f
        val starTop = 24.dp.toPx()
        drawLine(
            color = Champagne.copy(alpha = 0.55f),
            start = Offset(starX, 0f),
            end = Offset(starX, starTop),
            strokeWidth = 1.2.dp.toPx()
        )
        val starRadiusOuter = 9.dp.toPx()
        val starRadiusInner = 4.dp.toPx()
        val starCenter = Offset(starX, starTop + starRadiusOuter)
        val starPath = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) starRadiusOuter else starRadiusInner
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val px = starCenter.x + (r * cos(angle)).toFloat()
            val py = starCenter.y + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, color = Champagne.copy(alpha = 0.85f))

        // Hanging bauble ornament
        if (showBauble) {
            val baubleX = w * 0.86f
            val stringEnd = 36.dp.toPx()
            val radius = 15.dp.toPx()
            drawLine(
                color = Champagne.copy(alpha = 0.6f),
                start = Offset(baubleX, 0f),
                end = Offset(baubleX, stringEnd),
                strokeWidth = 1.5.dp.toPx()
            )
            drawRoundRect(
                color = Champagne.copy(alpha = 0.75f),
                topLeft = Offset(baubleX - 5.dp.toPx(), stringEnd - 2.dp.toPx()),
                size = Size(10.dp.toPx(), 5.dp.toPx()),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
            val baubleCenter = Offset(baubleX, stringEnd + radius + 3.dp.toPx())
            drawCircle(
                color = FestiveCrimson.copy(alpha = 0.88f),
                radius = radius,
                center = baubleCenter
            )
            drawCircle(
                color = Champagne,
                radius = radius,
                center = baubleCenter,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // Geometric 6-point snowflake watermark
        if (showSnowflakeWatermark) {
            val cx = w * 0.12f
            val cy = h * 0.78f
            val arm = 16.dp.toPx()
            val snowColor = Cream.copy(alpha = 0.12f)
            val strokeW = 1.5.dp.toPx()
            drawLine(snowColor, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeW, StrokeCap.Round)
            drawLine(snowColor, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeW, StrokeCap.Round)
            val diag = arm * 0.72f
            drawLine(snowColor, Offset(cx - diag, cy - diag), Offset(cx + diag, cy + diag), strokeW, StrokeCap.Round)
            drawLine(snowColor, Offset(cx + diag, cy - diag), Offset(cx - diag, cy + diag), strokeW, StrokeCap.Round)
        }
    }
}

@Composable
fun DeleteExpenseDialog(
    expenseTitle: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Delete Expense?",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = "Remove \"$expenseTitle\" from your holiday budget?",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FestiveCrimson,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Delete", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen)
            ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
fun ChristmasBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = SurfaceWhite,
        tonalElevation = 0.dp,
        modifier = Modifier.border(width = 1.dp, color = SoftGray)
    ) {
        val items = listOf(
            Triple("dashboard", "Home", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
            Triple("transactions", "Transactions", Pair(Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong)),
            Triple("analytics", "Analytics", Pair(Icons.Outlined.DonutLarge, Icons.Outlined.DonutLarge)),
            Triple("settings", "Settings", Pair(Icons.Filled.Settings, Icons.Outlined.Settings))
        )

        items.forEach { (route, label, icons) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ForestGreen,
                    selectedTextColor = ForestGreen,
                    indicatorColor = ChampagneTint,
                    unselectedIconColor = OnSurfaceVariant,
                    unselectedTextColor = OnSurfaceVariant
                )
            )
        }
    }
}

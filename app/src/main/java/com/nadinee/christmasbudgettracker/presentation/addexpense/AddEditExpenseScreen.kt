package com.nadinee.christmasbudgettracker.presentation.addexpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import com.nadinee.christmasbudgettracker.presentation.components.FestiveHeroCanvas
import com.nadinee.christmasbudgettracker.presentation.components.iconVector
import com.nadinee.christmasbudgettracker.ui.theme.Champagne
import com.nadinee.christmasbudgettracker.ui.theme.Cream
import com.nadinee.christmasbudgettracker.ui.theme.DeepGreen
import com.nadinee.christmasbudgettracker.ui.theme.FestiveCrimson
import com.nadinee.christmasbudgettracker.ui.theme.ForestGreen
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceDark
import com.nadinee.christmasbudgettracker.ui.theme.OnSurfaceVariant
import com.nadinee.christmasbudgettracker.ui.theme.OutlineMuted
import com.nadinee.christmasbudgettracker.ui.theme.SoftGray
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceLow
import com.nadinee.christmasbudgettracker.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseScreen(
    viewModel: AddEditExpenseViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val amountFocusRequester = remember { FocusRequester() }
    val titleFocusRequester = remember { FocusRequester() }
    val noteFocusRequester = remember { FocusRequester() }
    val isEditing = state.expenseId != null && state.expenseId!! > 0L

    LaunchedEffect(isEditing) {
        if (!isEditing) {
            delay(150)
            amountFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = state.dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { viewModel.onDateSelect(it) }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = ForestGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = OnSurfaceVariant)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        // Contextual Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(ForestGreen, DeepGreen)))
                .border(1.dp, Champagne.copy(alpha = 0.6f))
        ) {
            FestiveHeroCanvas(
                modifier = Modifier.matchParentSize(),
                showBauble = false,
                showSnowflakeWatermark = false
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onBack()
                        },
                        shape = CircleShape,
                        color = ForestGreen,
                        border = BorderStroke(1.dp, Champagne.copy(alpha = 0.5f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = Cream
                            )
                        }
                    }
                    Text(
                        text = if (state.expenseId != null && state.expenseId!! > 0L) "Edit Expense" else "Add Expense",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Cream
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = FestiveCrimson,
                    border = BorderStroke(1.dp, Champagne.copy(alpha = 0.5f)),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AcUnit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Amount Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, SoftGray)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Amount",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurfaceDark
                    )
                    OutlinedTextField(
                        value = state.amountInput,
                        onValueChange = viewModel::onAmountChange,
                        singleLine = true,
                        placeholder = { Text("0.00", color = OutlineMuted) },
                        prefix = {
                            Text(
                                text = state.currency.symbol,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ForestGreen
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineLarge.copy(
                            color = ForestGreen,
                            fontSize = 26.sp
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { titleFocusRequester.requestFocus() }
                        ),
                        isError = state.amountError != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceLow,
                            unfocusedContainerColor = SurfaceLow,
                            focusedBorderColor = ForestGreen,
                            unfocusedBorderColor = SoftGray,
                            errorBorderColor = FestiveCrimson
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(amountFocusRequester)
                            .onFocusChanged { if (it.isFocused) keyboardController?.show() }
                    )
                    Text(
                        text = state.amountError ?: "Enter a positive purchase amount",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.amountError != null) FestiveCrimson else OnSurfaceVariant
                    )
                }
            }

            // Title Field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Title",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceDark
                )
                OutlinedTextField(
                    value = state.titleInput,
                    onValueChange = viewModel::onTitleChange,
                    singleLine = true,
                    placeholder = { Text("e.g., Cashmere Scarf for Mom", color = OutlineMuted) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { noteFocusRequester.requestFocus() }
                    ),
                    isError = state.titleError != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = SoftGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(titleFocusRequester)
                        .onFocusChanged { if (it.isFocused) keyboardController?.show() }
                )
                state.titleError?.let { err ->
                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = FestiveCrimson)
                }
            }

            // Category Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceDark
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpenseCategory.entries.forEach { category ->
                        val selected = state.category == category
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onCategorySelect(category) },
                            leadingIcon = {
                                Icon(
                                    imageVector = category.iconVector(),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(category.displayName, style = MaterialTheme.typography.labelSmall)
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                                containerColor = SurfaceWhite,
                                labelColor = OnSurfaceVariant,
                                iconColor = OnSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SoftGray
                            )
                        )
                    }
                }
            }

            // Date Field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceDark
                )
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        showDatePicker = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SoftGray),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceWhite,
                        contentColor = OnSurfaceDark
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = CurrencyFormatter.utcMillisToLocalDate(state.dateMillis).toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceDark
                        )
                    }
                }
            }

            // Note Field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Note (Optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceDark
                )
                OutlinedTextField(
                    value = state.noteInput,
                    onValueChange = viewModel::onNoteChange,
                    minLines = 3,
                    maxLines = 4,
                    placeholder = {
                        Text(
                            "Add gift recipient, store name, or wrapping details...",
                            color = OutlineMuted
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = SoftGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(noteFocusRequester)
                        .onFocusChanged { if (it.isFocused) keyboardController?.show() }
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    viewModel.saveExpense(onSaved)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FestiveCrimson,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.expenseId != null && state.expenseId!! > 0L) "Update Expense" else "Save Expense",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

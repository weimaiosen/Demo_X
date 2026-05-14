package com.example.demo_3.features.bmi.presentation

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.demo_3.domain.model.BmiResult
import com.example.demo_3.features.bmi.presentation.components.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    viewModel: InputViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = state.selectedDate
    )

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is InputEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                InputEffect.OnCalculateSuccess -> {
                    // Result scroll is handled by AnimatedVisibility
                }
                InputEffect.OnSaveSuccess -> {
                    // Success handling
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.onEvent(InputEvent.OnDateChange(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BMI Calculator", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (state.isOldUser) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.onEvent(InputEvent.OnCalculate) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(bottom = 16.dp).fillMaxWidth(0.9f)
                ) {
                    Text("CALCULATE", fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. Weight Input
                InputRow(
                    label = "Weight",
                    value = state.weightDisplay,
                    onValueChange = { viewModel.onEvent(InputEvent.OnWeightChange(it)) },
                    unit = state.weightUnit,
                    onUnitToggle = { /* Managed by Settings but could be local too */ },
                    units = listOf("kg", "lb"),
                    onBlur = { viewModel.onEvent(InputEvent.OnWeightBlur) }
                )

                // 2. Height Input
                if (state.heightUnit == "cm") {
                    InputRow(
                        label = "Height",
                        value = state.heightDisplay,
                        onValueChange = { viewModel.onEvent(InputEvent.OnHeightChange(it)) },
                        unit = "cm",
                        onUnitToggle = {},
                        units = listOf("cm", "ft"),
                        onBlur = { viewModel.onEvent(InputEvent.OnHeightBlur) }
                    )
                } else {
                    Column {
                        Text("Height", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = state.heightFtDisplay,
                                onValueChange = { viewModel.onEvent(InputEvent.OnHeightFtChange(it)) },
                                modifier = Modifier.weight(1f),
                                label = { Text("ft") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = state.heightInDisplay,
                                onValueChange = { viewModel.onEvent(InputEvent.OnHeightInChange(it)) },
                                modifier = Modifier.weight(1f),
                                label = { Text("in") },
                                singleLine = true
                            )
                        }
                    }
                }

                // 3. Age Picker
                AgePicker(
                    selectedAge = state.age,
                    onAgeChange = { viewModel.onEvent(InputEvent.OnAgeChange(it)) }
                )

                // 4. Gender Selector
                GenderCardSelector(
                    selectedGender = state.gender,
                    onGenderChange = { viewModel.onEvent(InputEvent.OnGenderChange(it)) }
                )

                // 5. Date & Period
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
                    OutlinedCard(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Date", style = MaterialTheme.typography.labelSmall)
                            Text(sdf.format(Date(state.selectedDate)), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Box(modifier = Modifier.weight(1.5f)) {
                        PeriodSelector(
                            selectedPeriod = state.selectedPeriod,
                            onPeriodChange = { viewModel.onEvent(InputEvent.OnPeriodChange(it)) }
                        )
                    }
                }

                // 6. Calculate Button (New User Style)
                if (!state.isOldUser) {
                    Button(
                        onClick = { viewModel.onEvent(InputEvent.OnCalculate) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("CALCULATE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                }

                // 7. Result Card
                AnimatedVisibility(
                    visible = state.bmiResult != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    state.bmiResult?.let { result ->
                        ResultCard(result = result, onSave = { viewModel.onEvent(InputEvent.OnSave) })
                    }
                }
                
                // Extra space for FAB
                if (state.isOldUser) {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
fun ResultCard(
    result: BmiResult,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "YOUR BMI RESULT",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )

            // Gauge component
            BmiGauge(
                bmi = result.bmi,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            Text(
                text = result.category.name.replace("_", " "),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold
            )
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Healthy weight range for you:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${result.minNormalWeight} - ${result.maxNormalWeight} ${result.weightUnit}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Save to History", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

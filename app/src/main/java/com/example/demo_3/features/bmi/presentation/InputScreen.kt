package com.example.demo_3.features.bmi.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.demo_3.core.domain.model.*
import com.example.demo_3.features.bmi.presentation.components.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    onNavigateToResult: (bmi: Float, age: Int, gender: Gender, heightCm: Float, weightKg: Float, isNew: Boolean) -> Unit,
    viewModel: BmiViewModel = hiltViewModel()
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
                is BmiEffect.NavigateToResult -> {
                    onNavigateToResult(
                        effect.bmi,
                        effect.age,
                        effect.gender,
                        effect.heightCm,
                        effect.weightKg,
                        effect.isNewUser
                    )
                }
                is BmiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is BmiEffect.OnSaveSuccess -> {
                    Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                }
                is BmiEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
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
                        viewModel.onEvent(BmiEvent.OnDateChange(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState, showModeToggle = false)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("BMI Calculator", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Weight Input
            InputRow(
                label = "Weight",
                value = state.weight,
                onValueChange = { viewModel.onEvent(BmiEvent.OnWeightChange(it)) },
                unit = if (state.unitSystem == UnitSystem.METRIC) "kg" else "lb",
                onUnitToggle = { 
                    val next = if (state.unitSystem == UnitSystem.METRIC) UnitSystem.IMPERIAL else UnitSystem.METRIC
                    viewModel.onEvent(BmiEvent.OnUnitSystemChange(next))
                },
                units = listOf("kg", "lb"),
                onBlur = { /* Validation is inside VM calculation */ }
            )

            // 2. Height Input
            if (state.unitSystem == UnitSystem.METRIC) {
                InputRow(
                    label = "Height",
                    value = state.heightMetric,
                    onValueChange = { viewModel.onEvent(BmiEvent.OnHeightMetricChange(it)) },
                    unit = "cm",
                    onUnitToggle = {},
                    units = listOf("cm"),
                    onBlur = { }
                )
            } else {
                HeightImperialInput(
                    ft = state.heightFt,
                    inch = state.heightIn,
                    onFtChange = { viewModel.onEvent(BmiEvent.OnHeightFtChange(it)) },
                    onInChange = { viewModel.onEvent(BmiEvent.OnHeightInChange(it)) }
                )
            }

            // 3. Age
            AgePicker(
                selectedAge = state.age.toIntOrNull() ?: 25,
                onAgeChange = { viewModel.onEvent(BmiEvent.OnAgeChange(it.toString())) }
            )

            // 4. Gender
            GenderCardSelector(
                selectedGender = if (state.gender == Gender.MALE) 1 else 0,
                onGenderChange = { viewModel.onEvent(BmiEvent.OnGenderChange(if (it == 1) Gender.MALE else Gender.FEMALE)) }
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
                        onPeriodChange = { viewModel.onEvent(BmiEvent.OnPeriodChange(it)) }
                    )
                }
            }

            // 6. Calculate Button
            Button(
                onClick = { viewModel.onEvent(BmiEvent.OnCalculate) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("CALCULATE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun HeightImperialInput(
    ft: String,
    inch: String,
    onFtChange: (String) -> Unit,
    onInChange: (String) -> Unit
) {
    Column {
        Text("Height", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = ft,
                onValueChange = onFtChange,
                modifier = Modifier.weight(1f),
                label = { Text("ft") },
                singleLine = true
            )
            OutlinedTextField(
                value = inch,
                onValueChange = onInChange,
                modifier = Modifier.weight(1f),
                label = { Text("in") },
                singleLine = true
            )
        }
    }
}

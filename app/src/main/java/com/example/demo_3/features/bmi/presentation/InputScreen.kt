package com.example.demo_3.features.bmi.presentation

import android.widget.Toast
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
import com.example.demo_3.features.bmi.presentation.components.GenderSelector
import com.example.demo_3.features.bmi.presentation.components.InputRow
import com.example.demo_3.features.bmi.presentation.components.PeriodSelector
import com.example.demo_3.domain.model.BmiResult
import java.util.Locale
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
                    // Result is updated in state
                }
                InputEffect.OnSaveSuccess -> {
                    // Navigate or clear? User didn't specify, we'll stay for now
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
            DatePicker(state = datePickerState)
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Weight Input
            InputRow(
                label = "Weight",
                value = state.weight,
                onValueChange = { viewModel.onEvent(InputEvent.OnWeightChange(it)) },
                unit = state.weightUnit,
                onUnitToggle = { viewModel.onEvent(InputEvent.OnWeightUnitToggle(it)) },
                units = listOf("kg", "lb")
            )

            // 2. Height Input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InputRow(
                    label = "Height",
                    value = state.height,
                    onValueChange = { viewModel.onEvent(InputEvent.OnHeightChange(it)) },
                    unit = state.heightUnit,
                    onUnitToggle = { viewModel.onEvent(InputEvent.OnHeightUnitToggle(it)) },
                    units = listOf("cm", "ft")
                )
                
                if (state.heightUnit == "ft") {
                    OutlinedTextField(
                        value = state.heightInch,
                        onValueChange = { viewModel.onEvent(InputEvent.OnHeightInchChange(it)) },
                        label = { Text("Inches") },
                        modifier = Modifier.fillMaxWidth(),
                        suffix = { Text("in") }
                    )
                }
            }

            // 3. Age Input
            OutlinedTextField(
                value = state.age,
                onValueChange = { viewModel.onEvent(InputEvent.OnAgeChange(it)) },
                label = { Text("Age (2-99)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )

            // 4. Gender Selector
            GenderSelector(
                selectedGender = state.gender,
                onGenderChange = { viewModel.onEvent(InputEvent.OnGenderChange(it)) }
            )

            // 5. Date Selection
            val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
            OutlinedCard(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Selected Date", style = MaterialTheme.typography.labelSmall)
                        Text(sdf.format(Date(state.selectedDate)), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // 6. Period Selector
            PeriodSelector(
                selectedPeriod = state.selectedPeriod,
                onPeriodChange = { viewModel.onEvent(InputEvent.OnPeriodChange(it)) }
            )

            // 7. Calculate Button
            Button(
                onClick = { viewModel.onEvent(InputEvent.OnCalculate) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Calculate BMI", style = MaterialTheme.typography.titleMedium)
            }

            // 8. Result Card (if available)
            state.bmiResult?.let { result ->
                ResultCard(result = result, onSave = { viewModel.onEvent(InputEvent.OnSave) })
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Your BMI Result", style = MaterialTheme.typography.titleMedium)
            Text(
                text = String.format(Locale.US, "%.1f", result.bmi),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = result.category.name.replace("_", " "),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            Text(
                text = "Ideal weight for your height:",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${result.minNormalWeight} - ${result.maxNormalWeight} ${result.weightUnit}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save to History")
            }
        }
    }
}

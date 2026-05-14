package com.example.demo_3.features.bmi.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.demo_3.core.domain.model.UnitSystem
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiScreen(
    viewModel: BmiViewModel = hiltViewModel(),
    onNavigateToResult: (Float, Int, com.example.demo_3.core.domain.model.Gender, Float, Float, Boolean) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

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
                    snackbarHostState.showSnackbar(effect.message)
                }
                is BmiEffect.OnSaveSuccess -> {
                    snackbarHostState.showSnackbar("Saved successfully")
                }
                is BmiEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("BMI Calculator") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Gender Selection
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { viewModel.onEvent(BmiEvent.OnGenderChange(com.example.demo_3.core.domain.model.Gender.MALE)) }) {
                    Text("Male")
                }
                Button(onClick = { viewModel.onEvent(BmiEvent.OnGenderChange(com.example.demo_3.core.domain.model.Gender.FEMALE)) }) {
                    Text("Female")
                }
            }

            // Unit System Toggle
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Metric")
                Switch(
                    checked = state.unitSystem == UnitSystem.IMPERIAL,
                    onCheckedChange = { 
                        viewModel.onEvent(BmiEvent.OnUnitSystemChange(if (it) UnitSystem.IMPERIAL else UnitSystem.METRIC))
                    }
                )
                Text("Imperial")
            }

            OutlinedTextField(
                value = state.weight,
                onValueChange = { viewModel.onEvent(BmiEvent.OnWeightChange(it)) },
                label = { Text(if (state.unitSystem == UnitSystem.METRIC) "Weight (kg)" else "Weight (lb)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            if (state.unitSystem == UnitSystem.METRIC) {
                OutlinedTextField(
                    value = state.heightMetric,
                    onValueChange = { viewModel.onEvent(BmiEvent.OnHeightMetricChange(it)) },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.heightFt,
                        onValueChange = { viewModel.onEvent(BmiEvent.OnHeightFtChange(it)) },
                        label = { Text("ft") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.heightIn,
                        onValueChange = { viewModel.onEvent(BmiEvent.OnHeightInChange(it)) },
                        label = { Text("in") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = state.age,
                onValueChange = { viewModel.onEvent(BmiEvent.OnAgeChange(it)) },
                label = { Text("Age") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.onEvent(BmiEvent.OnCalculate) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calculate BMI")
            }
        }
    }
}

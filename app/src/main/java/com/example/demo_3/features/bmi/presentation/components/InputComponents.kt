package com.example.demo_3.features.bmi.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun InputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    onUnitToggle: (String) -> Unit,
    units: List<String>,
    modifier: Modifier = Modifier,
    placeholder: String = "0.0",
    keyboardType: KeyboardType = KeyboardType.Decimal
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(placeholder) },
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
            
            SingleChoiceSegmentedButtonRow {
                units.forEachIndexed { index, u ->
                    SegmentedButton(
                        selected = unit == u,
                        onClick = { onUnitToggle(u) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = units.size),
                        label = { Text(u) }
                    )
                }
            }
        }
    }
}

@Composable
fun GenderSelector(
    selectedGender: Int,
    onGenderChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Gender",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Female", "Male").forEachIndexed { index, label ->
                FilterChip(
                    selected = selectedGender == index,
                    onClick = { onGenderChange(index) },
                    label = { Text(label, modifier = Modifier.padding(horizontal = 16.dp)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PeriodSelector(
    selectedPeriod: String,
    onPeriodChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val periods = listOf("Morning", "Afternoon", "Evening")
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Time Period",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            periods.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { onPeriodChange(period) },
                    label = { Text(period) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

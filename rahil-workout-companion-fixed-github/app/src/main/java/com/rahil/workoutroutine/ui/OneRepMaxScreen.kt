package com.rahil.workoutroutine.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rahil.workoutroutine.data.OneRepMaxes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneRepMaxScreen(
    current: OneRepMaxes,
    onSave: (OneRepMaxes) -> Unit,
    onBack: () -> Unit,
) {
    var backSquat by remember(current) { mutableStateOf(formatInput(current.backSquatKg)) }
    var latPulldown by remember(current) { mutableStateOf(formatInput(current.latPulldownKg)) }
    var benchPress by remember(current) { mutableStateOf(formatInput(current.benchPressKg)) }
    var rdl by remember(current) { mutableStateOf(formatInput(current.rdlKg)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit 1RM values") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Update your current maxes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "These values are used to calculate suggested loads for the exercises in your plan that use %1RM.",
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        OneRepMaxField(
                            label = "Back Squat (kg)",
                            value = backSquat,
                            onValueChange = { backSquat = it },
                        )
                        OneRepMaxField(
                            label = "Lat Pulldown (kg)",
                            value = latPulldown,
                            onValueChange = { latPulldown = it },
                        )
                        OneRepMaxField(
                            label = "Bench Press (kg)",
                            value = benchPress,
                            onValueChange = { benchPress = it },
                        )
                        OneRepMaxField(
                            label = "RDL (kg)",
                            value = rdl,
                            onValueChange = { rdl = it },
                        )

                        Button(
                            onClick = {
                                onSave(
                                    OneRepMaxes(
                                        backSquatKg = backSquat.toDoubleOrNull() ?: current.backSquatKg,
                                        latPulldownKg = latPulldown.toDoubleOrNull() ?: current.latPulldownKg,
                                        benchPressKg = benchPress.toDoubleOrNull() ?: current.benchPressKg,
                                        rdlKg = rdl.toDoubleOrNull() ?: current.rdlKg,
                                    ),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Save values")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneRepMaxField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = { updated ->
            if (updated.all { it.isDigit() || it == '.' }) {
                onValueChange(updated)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
    )
}

private fun formatInput(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}

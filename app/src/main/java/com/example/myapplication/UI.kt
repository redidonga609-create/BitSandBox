package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.*

@Composable
fun BitCalculatorApp() {
    var valueA by remember { mutableStateOf(0) }
    var valueB by remember { mutableStateOf(0) }
    var operation by remember { mutableStateOf("AND") }
    var inputValue by remember { mutableStateOf("") }

    val result = when (operation) {
        "AND" -> BitCalculator.and(valueA, valueB)
        "OR" -> BitCalculator.or(valueA, valueB)
        "XOR" -> BitCalculator.xor(valueA, valueB)
        else -> 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ValueDisplay(valueA, "A")
        Spacer(modifier = Modifier.height(16.dp))
        ValueDisplay(valueB, "B")
        Spacer(modifier = Modifier.height(16.dp))
        ValueDisplay(result, "Результат", isResult = true)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = inputValue,
            onValueChange = { inputValue = it },
            label = { Text("Введите число") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                inputValue.toIntOrNull()?.let { valueA = it }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Применить к A")
        }

        Spacer(modifier = Modifier.height(16.dp))

        BitRow(valueA, "A", onBitClick = { pos ->
            valueA = BitCalculator.toggleBit(valueA, pos)
        })

        Spacer(modifier = Modifier.height(8.dp))

        ShiftButtons(
            onShiftLeft = { valueA = BitCalculator.shiftLeft(valueA, 1) },
            onShiftRight = { valueA = BitCalculator.shiftRight(valueA, 1) },
            onShiftRightUnsigned = { valueA = BitCalculator.shiftRightUnsigned(valueA, 1) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        BitRow(valueB, "B", onBitClick = { pos ->
            valueB = BitCalculator.toggleBit(valueB, pos)
        })

        Spacer(modifier = Modifier.height(8.dp))

        ShiftButtons(
            onShiftLeft = { valueB = BitCalculator.shiftLeft(valueB, 1) },
            onShiftRight = { valueB = BitCalculator.shiftRight(valueB, 1) },
            onShiftRightUnsigned = { valueB = BitCalculator.shiftRightUnsigned(valueB, 1) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OperationSelector(operation) { operation = it }

        Spacer(modifier = Modifier.height(16.dp))

        BitRow(result, "Результат", onBitClick = {}, isResult = true)

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                valueA = BitCalculator.reset()
                valueB = BitCalculator.reset()
            }) {
                Text("Сброс")
            }

            Button(onClick = {
                valueA = BitCalculator.random()
                valueB = BitCalculator.random()
            }) {
                Text("Случайное")
            }

            Button(onClick = {
                valueA = BitCalculator.not(valueA)
            }) {
                Text("NOT A")
            }
        }
    }
}

@Composable
fun ValueDisplay(value: Int, label: String, isResult: Boolean = false) {
    val bgColor = if (isResult) ResultBackground else BackgroundGray

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "$label DEC: $value",
                style = AppTypography.headlineLarge,
                color = LightOnSurface
            )
            Text(
                "$label HEX: ${BitCalculator.toHexString(value)}",
                style = AppTypography.headlineMedium,
                color = LightOnSurface
            )
            Text(
                "$label BIN: ${BitCalculator.toBinaryString(value).chunked(8).joinToString(" ")}",
                style = AppTypography.headlineSmall,
                color = LightOnSurface
            )
        }
    }
}

@Composable
fun BitRow(value: Int, label: String, onBitClick: (Int) -> Unit, isResult: Boolean = false) {
    val bitOnColor = if (isResult) ResultBitOn else BitOn

    Column {
        Text(
            text = label,
            style = AppTypography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        for (row in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until 8) {
                    val bitPosition = 31 - (row * 8 + col)
                    val bitValue = BitCalculator.getBit(value, bitPosition)
                    val isOn = bitValue == 1

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(if (isOn) bitOnColor else BitOff)
                            .border(1.dp, BitBorder)
                            .clickable(enabled = !isResult) { onBitClick(bitPosition) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bitValue.toString(),
                            color = if (isOn) BitTextOn else BitTextOff,
                            style = AppTypography.bodyLarge
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
fun ShiftButtons(
    onShiftLeft: () -> Unit,
    onShiftRight: () -> Unit,
    onShiftRightUnsigned: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(onClick = onShiftLeft) {
            Text("<<")
        }
        Button(onClick = onShiftRight) {
            Text(">>")
        }
        Button(onClick = onShiftRightUnsigned) {
            Text(">>>")
        }
    }
}

@Composable
fun OperationSelector(currentOperation: String, onOperationChange: (String) -> Unit) {
    val operations = listOf("AND", "OR", "XOR")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        operations.forEach { op ->
            FilterChip(
                selected = currentOperation == op,
                onClick = { onOperationChange(op) },
                label = { Text(op) }
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}
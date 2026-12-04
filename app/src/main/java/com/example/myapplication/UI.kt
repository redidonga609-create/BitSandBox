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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Отображение значений
        ValueDisplay(valueA, "A")
        Spacer(modifier = Modifier.height(16.dp))
        ValueDisplay(valueB, "B")
        Spacer(modifier = Modifier.height(16.dp))
        ValueDisplay(result, "Результат", isResult = true)

        Spacer(modifier = Modifier.height(24.dp))

        // Поле ввода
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

        // Ряд A с битами
        BitRow(valueA, "A", onBitClick = { pos ->
            valueA = BitCalculator.toggleBit(valueA, pos)
        })

        Spacer(modifier = Modifier.height(8.dp))

        // Кнопки сдвига для A
        ShiftButtons(
            onShiftLeft = { valueA = BitCalculator.shiftLeft(valueA, 1) },
            onShiftRight = { valueA = BitCalculator.shiftRight(valueA, 1) },
            onShiftRightUnsigned = { valueA = BitCalculator.shiftRightUnsigned(valueA, 1) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Ряд B с битами
        BitRow(valueB, "B", onBitClick = { pos ->
            valueB = BitCalculator.toggleBit(valueB, pos)
        })

        Spacer(modifier = Modifier.height(8.dp))

        // Кнопки сдвига для B
        ShiftButtons(
            onShiftLeft = { valueB = BitCalculator.shiftLeft(valueB, 1) },
            onShiftRight = { valueB = BitCalculator.shiftRight(valueB, 1) },
            onShiftRightUnsigned = { valueB = BitCalculator.shiftRightUnsigned(valueB, 1) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Выбор операции
        OperationSelector(operation) { operation = it }

        Spacer(modifier = Modifier.height(16.dp))

        // Ряд результата
        BitRow(result, "Результат", onBitClick = {}, isResult = true)

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопки управления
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
    val backgroundColor = if (isResult) Color(0xFFE3F2FD) else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("$label DEC: $value", fontWeight = FontWeight.Bold)
            Text("$label HEX: ${BitCalculator.toHexString(value)}", fontFamily = FontFamily.Monospace)
            Text(
                "$label BIN: ${BitCalculator.toBinaryString(value).chunked(8).joinToString(" ")}",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BitRow(value: Int, label: String, onBitClick: (Int) -> Unit, isResult: Boolean = false) {
    val bitColor = if (isResult) Color(0xFF64B5F6) else Color(0xFF42A5F5)

    Column {
        Text(label, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))

        // 4 ряда по 8 бит
        for (row in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until 8) {
                    val bitPosition = 31 - (row * 8 + col)
                    val bitValue = BitCalculator.getBit(value, bitPosition)

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(if (bitValue == 1) bitColor else Color.LightGray)
                            .border(1.dp, Color.DarkGray)
                            .clickable(enabled = !isResult) { onBitClick(bitPosition) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bitValue.toString(),
                            color = if (bitValue == 1) Color.White else Color.Black,
                            fontWeight = FontWeight.Bold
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
                label = { Text(op) },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
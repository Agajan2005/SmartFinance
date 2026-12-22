package com.example.smartfinance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val incomeCategories = listOf(
    CategoryUi("Зарплата", Icons.Default.Work, Color(0xFF43A047)),
    CategoryUi("Фриланс", Icons.Default.AttachMoney, Color(0xFF00ACC1)),
    CategoryUi("Подарки", Icons.Default.CardGiftcard, Color(0xFF8E24AA))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    initialType: String,
    initialCategory: String,
    onSave: (amount: Double, type: String, category: String, note: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedType by remember { mutableStateOf(initialType) }
    val currentCategories = if (selectedType == "expense") expenseCategories else incomeCategories
    var selectedCategory by remember {
        mutableStateOf(
            if (currentCategories.any { it.name == initialCategory }) initialCategory
            else currentCategories.first().name
        )
    }
    var amountText by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }

    val accentColor = if (selectedType == "expense") Color(0xFFE53935) else Color(0xFF43A047)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedType == "expense") "Новый расход" else "Новый доход") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Переключатель Расход / Доход
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp)
            ) {
                listOf("expense" to "Расход", "income" to "Доход").forEach { (type, title) ->
                    val isSelected = selectedType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) accentColor else Color.Transparent)
                            .clickable {
                                selectedType = type
                                selectedCategory = (if (type == "expense") expenseCategories else incomeCategories).first().name
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Дисплей суммы
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = "$amountText ₽",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1
                )
            }

            // Поле для заметки в одну строку
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("Комментарий (Кофе, Такси...)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Выбор категории
            Text(
                text = "Категория:",
                style = MaterialTheme.typography.labelMedium
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.height(114.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(currentCategories) { cat ->
                    val isSelected = cat.name == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) cat.color.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, cat.color) else null,
                        modifier = Modifier.clickable { selectedCategory = cat.name }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(cat.icon, contentDescription = cat.name, tint = cat.color, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(cat.name, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Цифровая клавиатура (калькулятор)
            val buttons = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "DEL")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                buttons.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { key ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clickable {
                                        amountText = when (key) {
                                            "DEL" -> if (amountText.length > 1) amountText.dropLast(1) else "0"
                                            "." -> if (!amountText.contains(".")) "$amountText." else amountText
                                            else -> if (amountText == "0") key else if (amountText.length < 9) amountText + key else amountText
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "DEL") {
                                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Стереть", modifier = Modifier.size(20.dp))
                                    } else {
                                        Text(key, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Кнопка сохранения — теперь видна сразу без прокрутки
            Button(
                onClick = {
                    val finalAmount = amountText.toDoubleOrNull() ?: 0.0
                    if (finalAmount > 0) {
                        onSave(finalAmount, selectedType, selectedCategory, note)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить операцию", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
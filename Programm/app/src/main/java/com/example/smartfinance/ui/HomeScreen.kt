package com.example.smartfinance.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartfinance.data.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CategoryUi(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

val expenseCategories = listOf(
    CategoryUi("Еда", Icons.Default.Restaurant, Color(0xFFFF7043)),
    CategoryUi("Транспорт", Icons.Default.DirectionsBus, Color(0xFF42A5F5)),
    CategoryUi("Жилье", Icons.Default.Home, Color(0xFFAB47BC)),
    CategoryUi("Связь", Icons.Default.Wifi, Color(0xFF26A69A)),
    CategoryUi("Здоровье", Icons.Default.Favorite, Color(0xFFEF5350)),
    CategoryUi("Развлечения", Icons.Default.SportsEsports, Color(0xFFFFCA28)),
    CategoryUi("Одежда", Icons.Default.ShoppingBag, Color(0xFF7E57C2)),
    CategoryUi("Подарки", Icons.Default.CardGiftcard, Color(0xFFEC407A))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TransactionViewModel,
    onAddTransactionClick: (String, String) -> Unit
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val balance by viewModel.balance.collectAsState()

    var showHistorySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    // Фильтруем операции за текущий календарный месяц
    val cal = Calendar.getInstance()
    val curMonth = cal.get(Calendar.MONTH)
    val curYear = cal.get(Calendar.YEAR)

    val monthTransactions = transactions.filter { tx ->
        val txCal = Calendar.getInstance().apply { timeInMillis = tx.date }
        txCal.get(Calendar.MONTH) == curMonth && txCal.get(Calendar.YEAR) == curYear
    }

    val monthIncome = monthTransactions.filter { it.type == "income" }.sumOf { it.amount }
    val monthExpense = monthTransactions.filter { it.type == "expense" }.sumOf { it.amount }
    val monthNet = monthIncome - monthExpense

    val expensesByCategory = transactions
        .filter { it.type == "expense" }
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val totalExpense = expensesByCategory.values.sum()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Верхняя капсула: Общий баланс + кнопка Истории операций
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Баланс",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Общий баланс",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${String.format("%.2f", balance ?: 0.0)} BYN",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // Кнопка истории операций наверху
                    FilledTonalButton(
                        onClick = { showHistorySheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "История",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "История (${transactions.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Компактный отчет за текущий месяц (Доход / Расход / Остаток)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonthStatItem(
                        title = "Доход (мес.)",
                        value = "+${String.format("%.2f", monthIncome)} BYN",
                        color = Color(0xFF4CAF50)
                    )
                    MonthStatItem(
                        title = "Расход (мес.)",
                        value = "-${String.format("%.2f", monthExpense)} BYN",
                        color = Color(0xFFEF5350)
                    )
                    MonthStatItem(
                        title = "Остаток (мес.)",
                        value = "${if (monthNet >= 0) "+" else ""}${String.format("%.2f", monthNet)} BYN",
                        color = if (monthNet >= 0) MaterialTheme.colorScheme.primary else Color(0xFFEF5350)
                    )
                }
            }

            // 3. Центральный блок: Категории вокруг круговой диаграммы
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                DonutExpenseChart(
                    expensesByCategory = expensesByCategory,
                    categories = expenseCategories,
                    totalExpense = totalExpense,
                    modifier = Modifier.size(165.dp)
                )

                // Верхний ряд (3 категории)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    expenseCategories.slice(0..2).forEach { cat ->
                        CategoryNode(
                            item = cat,
                            amount = expensesByCategory[cat.name] ?: 0.0,
                            onClick = { onAddTransactionClick("expense", cat.name) }
                        )
                    }
                }

                // Средний ряд (слева и справа от диаграммы)
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CategoryNode(
                        item = expenseCategories[3],
                        amount = expensesByCategory[expenseCategories[3].name] ?: 0.0,
                        onClick = { onAddTransactionClick("expense", expenseCategories[3].name) }
                    )
                    CategoryNode(
                        item = expenseCategories[4],
                        amount = expensesByCategory[expenseCategories[4].name] ?: 0.0,
                        onClick = { onAddTransactionClick("expense", expenseCategories[4].name) }
                    )
                }

                // Нижний ряд (3 категории)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    expenseCategories.slice(5..7).forEach { cat ->
                        CategoryNode(
                            item = cat,
                            amount = expensesByCategory[cat.name] ?: 0.0,
                            onClick = { onAddTransactionClick("expense", cat.name) }
                        )
                    }
                }
            }

            // 4. Нижняя кнопка добавления дохода (удобно под большой палец)
            Button(
                onClick = { onAddTransactionClick("income", "Зарплата") },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить доход"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Добавить доход",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Выдвижная шторка с фильтрами по дате
        if (showHistorySheet) {
            ModalBottomSheet(
                onDismissRequest = { showHistorySheet = false },
                sheetState = sheetState,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                TransactionHistorySheetContent(
                    transactions = transactions,
                    onDeleteTransaction = { viewModel.deleteTransaction(it) }
                )
            }
        }
    }
}

@Composable
fun MonthStatItem(
    title: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun DonutExpenseChart(
    expensesByCategory: Map<String, Double>,
    categories: List<CategoryUi>,
    totalExpense: Double,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 700),
        label = "donutAnimation"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 22.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2f
            val topLeft = Offset((size.width - radius * 2) / 2f, (size.height - radius * 2) / 2f)
            val arcSize = Size(radius * 2, radius * 2)

            if (totalExpense <= 0.0) {
                drawArc(
                    color = Color.Gray.copy(alpha = 0.25f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
            } else {
                var startAngle = -90f
                categories.forEach { category ->
                    val amount = expensesByCategory[category.name] ?: 0.0
                    if (amount > 0) {
                        val sweepAngle = ((amount / totalExpense) * 360f).toFloat() * animatedProgress
                        drawArc(
                            color = category.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += sweepAngle
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Расходы",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${String.format("%.2f", totalExpense)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "BYN",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CategoryNode(
    item: CategoryUi,
    amount: Double,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Text(
            text = item.name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(item.color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.name,
                tint = item.color,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (amount > 0) "${String.format("%.0f", amount)} р." else "0 р.",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            color = if (amount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun TransactionHistorySheetContent(
    transactions: List<Transaction>,
    onDeleteTransaction: (Transaction) -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) }
    val filters = listOf("Все", "Сегодня", "7 дней", "Месяц")

    val filteredTransactions = remember(transactions, selectedFilter) {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        when (selectedFilter) {
            1 -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                transactions.filter { it.date >= cal.timeInMillis }
            }
            2 -> {
                val weekAgo = now - 7L * 24 * 60 * 60 * 1000
                transactions.filter { it.date >= weekAgo }
            }
            3 -> {
                val monthAgo = now - 30L * 24 * 60 * 60 * 1000
                transactions.filter { it.date >= monthAgo }
            }
            else -> transactions
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "История операций",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEachIndexed { index, title ->
                FilterChip(
                    selected = selectedFilter == index,
                    onClick = { selectedFilter = index },
                    label = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет операций за выбранный период",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTransactions, key = { it.id }) { transaction ->
                    TransactionRowItem(
                        transaction = transaction,
                        onDelete = { onDeleteTransaction(transaction) }
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: Transaction,
    onDelete: () -> Unit
) {
    val isExpense = transaction.type == "expense"
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm", Locale("ru")) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (!transaction.note.isNullOrBlank()) {
                    Text(
                        text = transaction.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = dateFormat.format(Date(transaction.date)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isExpense) "-" else "+"}${String.format("%.2f", transaction.amount)} BYN",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpense) Color(0xFFEF5350) else Color(0xFF4CAF50)
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
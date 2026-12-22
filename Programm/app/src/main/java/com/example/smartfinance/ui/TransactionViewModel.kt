package com.example.smartfinance.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartfinance.data.AppDatabase
import com.example.smartfinance.data.PromoCode
import com.example.smartfinance.data.Subscription
import com.example.smartfinance.data.Transaction
import com.example.smartfinance.data.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar

// Вставь сюда свой API-ключ от Mistral AI между кавычками:
private const val MISTRAL_API_KEY = "mstrl_WWEPQHyeVbhpcA5GChIEv1CdMjg9J0Gh_0wqyED"

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
    }

    // Транзакции и баланс
    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val balance: StateFlow<Double?> = repository.balance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addTransaction(amount: Double, type: String, category: String, note: String?) {
        viewModelScope.launch {
            repository.insert(
                Transaction(
                    amount = amount,
                    type = type,
                    category = category,
                    date = System.currentTimeMillis(),
                    note = note
                )
            )
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    // Подписки
    val allSubscriptions: StateFlow<List<Subscription>> = repository.allSubscriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSubscription(name: String, price: Double, billingDay: Int, category: String) {
        viewModelScope.launch {
            repository.insertSubscription(
                Subscription(
                    name = name,
                    price = price,
                    billingDay = billingDay,
                    category = category
                )
            )
        }
    }

    fun deleteSubscription(subscription: Subscription) {
        viewModelScope.launch {
            repository.deleteSubscription(subscription)
        }
    }

    fun paySubscription(subscription: Subscription) {
        addTransaction(
            amount = subscription.price,
            type = "expense",
            category = subscription.category,
            note = "Оплата подписки: ${subscription.name}"
        )
    }

    // Промокоды
    val allPromoCodes: StateFlow<List<PromoCode>> = repository.allPromoCodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addPromoCode(storeName: String, code: String, discountInfo: String, expiryDate: String) {
        viewModelScope.launch {
            repository.insertPromoCode(
                PromoCode(
                    storeName = storeName,
                    code = code,
                    discountInfo = discountInfo,
                    expiryDate = expiryDate
                )
            )
        }
    }

    fun deletePromoCode(promoCode: PromoCode) {
        viewModelScope.launch {
            repository.deletePromoCode(promoCode)
        }
    }

    var isAiLoading by mutableStateOf(false)
        private set

    // История сообщений ИИ-Советника
    val chatMessages = mutableStateListOf(
        ChatMessage(
            text = "Привет! Я твой персональный финансовый ассистент. Спроси о своих расходах, балансе или выбери быструю подсказку ниже.",
            isUser = false
        )
    )

    fun sendChatMessage(question: String) {
        chatMessages.add(ChatMessage(question, isUser = true))

        viewModelScope.launch {
            isAiLoading = true
            val aiResponse = askMistralLlm(question)
            isAiLoading = false
            chatMessages.add(ChatMessage(aiResponse, isUser = false))
        }
    }

    private suspend fun askMistralLlm(userQuestion: String): String = withContext(Dispatchers.IO) {
        val currentTransactions = allTransactions.value
        val currentSubs = allSubscriptions.value
        val currentPromos = allPromoCodes.value
        val currentBalance = balance.value ?: 0.0

        val expensesByCategory = currentTransactions
            .filter { it.type == "expense" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .entries
            .joinToString(", ") { "${it.key}: ${String.format("%.2f", it.value)} BYN" }

        val recentTx = currentTransactions.take(12).joinToString("; ") {
            "${it.category} (${if (it.type == "expense") "-" else "+"}${it.amount} BYN${if (!it.note.isNullOrBlank()) ", заметка: ${it.note}" else ""})"
        }

        val subsList = currentSubs.joinToString(", ") { "${it.name} (${it.price} BYN/мес, списание ${it.billingDay}-го)" }
        val promosList = currentPromos.joinToString(", ") { "${it.storeName}: код ${it.code} (${it.discountInfo})" }

        val systemPrompt = buildString {
            appendLine("Ты — умный персональный финансовый консультант в мобильном приложении SmartFinance (валюта: белорусские рубли, BYN).")
            appendLine("Отвечай строго на русском языке, кратко, точно, дружелюбно и структурированно.")
            appendLine("Актуальные данные пользователя из базы данных:")
            appendLine("- Текущий баланс: ${String.format("%.2f", currentBalance)} BYN")
            appendLine("- Расходы по категориям: ${expensesByCategory.ifBlank { "пока нет расходов" }}")
            appendLine("- Последние операции: ${recentTx.ifBlank { "операций пока нет" }}")
            appendLine("- Активные подписки: ${subsList.ifBlank { "нет подписок" }}")
            append("- Сохраненные промокоды: ${promosList.ifBlank { "нет промокодов" }}")
        }

        val candidateModels = listOf(
            "mistral-small-latest",
            "ministral-8b-latest",
            "ministral-3b-latest"
        )

        for (modelName in candidateModels) {
            try {
                val url = URL("https://api.mistral.ai/v1/chat/completions")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer $MISTRAL_API_KEY")
                    connectTimeout = 15000
                    readTimeout = 25000
                    doOutput = true
                }

                val messagesArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userQuestion)
                    })
                }

                val requestBody = JSONObject().apply {
                    put("model", modelName)
                    put("messages", messagesArray)
                    put("max_tokens", 500)
                    put("temperature", 0.5)
                }

                connection.outputStream.use { os ->
                    os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                if (responseCode in 200..299) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonResponse = JSONObject(responseText)
                    val choices = jsonResponse.getJSONArray("choices")
                    return@withContext choices.getJSONObject(0).getJSONObject("message").getString("content").trim()
                }
            } catch (_: Exception) {
                // Пробуем следующую модель
            }
        }

        return@withContext generateAnalyticalAnswer(userQuestion)
    }

    private fun generateAnalyticalAnswer(question: String): String {
        val currentTransactions = allTransactions.value
        val currentSubs = allSubscriptions.value
        val currentPromos = allPromoCodes.value
        val currentBalance = balance.value ?: 0.0

        val totalExpense = currentTransactions.filter { it.type == "expense" }.sumOf { it.amount }
        val totalIncome = currentTransactions.filter { it.type == "income" }.sumOf { it.amount }
        val subsTotal = currentSubs.sumOf { it.price }

        val topCategory = currentTransactions
            .filter { it.type == "expense" }
            .groupBy { it.category }
            .maxByOrNull { entry -> entry.value.sumOf { it.amount } }

        return when {
            question.contains("привет", ignoreCase = true) ||
                    question.contains("здравствуй", ignoreCase = true) ||
                    question.contains("как дела", ignoreCase = true) -> {
                "Привет! Готов помочь с анализом твоего бюджета. Могу рассчитать расходы за месяц, найти самую затратную категорию или дать совет по экономии."
            }
            question.contains("больше всего", ignoreCase = true) -> {
                if (topCategory != null) {
                    val sum = topCategory.value.sumOf { it.amount }
                    val percent = if (totalExpense > 0) ((sum / totalExpense) * 100).toInt() else 0
                    "Больше всего средств уходит на категорию «${topCategory.key}» — ${String.format("%.2f", sum)} BYN ($percent% от всех расходов)."
                } else {
                    "В базе пока нет зафиксированных расходов. Добавь пару трат на главном экране!"
                }
            }
            question.contains("подписк", ignoreCase = true) -> {
                if (currentSubs.isEmpty()) {
                    "У тебя пока нет активных подписок. Можешь добавить их во второй вкладке."
                } else {
                    val yearly = subsTotal * 12
                    "На ${currentSubs.size} активных подписок уходит ${String.format("%.2f", subsTotal)} BYN в месяц. За год это составит ${String.format("%.2f", yearly)} BYN."
                }
            }
            question.contains("месяц", ignoreCase = true) ||
                    question.contains("трат", ignoreCase = true) ||
                    question.contains("расход", ignoreCase = true) ||
                    question.contains("затрат", ignoreCase = true) -> {
                val cal = Calendar.getInstance()
                val curMonth = cal.get(Calendar.MONTH)
                val curYear = cal.get(Calendar.YEAR)
                val monthTransactions = currentTransactions.filter {
                    val tCal = Calendar.getInstance().apply { timeInMillis = it.date }
                    tCal.get(Calendar.MONTH) == curMonth && tCal.get(Calendar.YEAR) == curYear
                }
                val monthExpense = monthTransactions.filter { it.type == "expense" }.sumOf { it.amount }
                val monthIncome = monthTransactions.filter { it.type == "income" }.sumOf { it.amount }
                buildString {
                    appendLine("За текущий месяц у тебя ${monthTransactions.size} операций:")
                    appendLine("• Расходы: -${String.format("%.2f", monthExpense)} BYN")
                    append("• Доходы: +${String.format("%.2f", monthIncome)} BYN")
                }
            }
            question.contains("сводк", ignoreCase = true) || question.contains("баланс", ignoreCase = true) -> {
                buildString {
                    appendLine("Текущий баланс: ${String.format("%.2f", currentBalance)} BYN.")
                    appendLine("• Доходы: +${String.format("%.2f", totalIncome)} BYN")
                    appendLine("• Расходы: -${String.format("%.2f", totalExpense)} BYN")
                    append("• Промокодов: ${currentPromos.size} шт.")
                }
            }
            question.contains("сэконом", ignoreCase = true) || question.contains("совет", ignoreCase = true) -> {
                if (topCategory != null) {
                    "Главная точка оптимизации бюджета — категория «${topCategory.key}». Попробуй сократить траты в ней на 15% и используй сохранённые промокоды."
                } else {
                    "Фиксируй все ежедневные расходы — это позволит выявить необязательные траты уже через неделю."
                }
            }
            else -> {
                "Твой текущий баланс: ${String.format("%.2f", currentBalance)} BYN (учтено ${currentTransactions.size} операций). Спроси про траты за месяц, подписки или самую дорогую категорию."
            }
        }
    }

    fun clearChatHistory() {
        chatMessages.clear()
        chatMessages.add(
            ChatMessage(
                text = "История очищена. Чем помочь по твоим финансам?",
                isUser = false
            )
        )
    }
}
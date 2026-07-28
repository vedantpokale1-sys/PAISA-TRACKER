package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.BillEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.remote.GeminiAssistant
import com.example.data.remote.ScannedReceiptResult
import com.example.data.repository.PaisaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class FinancialSummary(
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val netSavings: Double = 0.0,
    val savingsRate: Double = 0.0
)

data class CategorySpend(
    val categoryName: String,
    val amount: Double,
    val colorHex: String,
    val percentage: Float
)

data class AiInsightState(
    val isLoading: Boolean = false,
    val responseText: String = "",
    val error: String? = null
)

data class ReceiptScanState(
    val isScanning: Boolean = false,
    val scannedResult: ScannedReceiptResult? = null,
    val error: String? = null
)

class PaisaViewModel(
    private val repository: PaisaRepository
) : ViewModel() {

    private val geminiAssistant = GeminiAssistant()

    init {
        viewModelScope.launch {
            repository.initializeAppDataIfNeeded()
        }
    }

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val goals: StateFlow<List<GoalEntity>> = repository.allGoals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val bills: StateFlow<List<BillEntity>> = repository.allBills
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val currentMonthStr: String = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

    val currentMonthBudgets: StateFlow<List<BudgetEntity>> = repository.getBudgetsForMonth(currentMonthStr)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Derived Financial Summary
    val financialSummary: StateFlow<FinancialSummary> = transactions.map { txList ->
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        var totalIncome = 0.0
        var totalExpense = 0.0
        var monthlyIncome = 0.0
        var monthlyExpense = 0.0

        txList.forEach { tx ->
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.date }
            if (tx.type == "INCOME") {
                totalIncome += tx.amount
                if (txCal.get(Calendar.MONTH) == currentMonth && txCal.get(Calendar.YEAR) == currentYear) {
                    monthlyIncome += tx.amount
                }
            } else {
                totalExpense += tx.amount
                if (txCal.get(Calendar.MONTH) == currentMonth && txCal.get(Calendar.YEAR) == currentYear) {
                    monthlyExpense += tx.amount
                }
            }
        }

        val balance = totalIncome - totalExpense
        val netSavings = monthlyIncome - monthlyExpense
        val savingsRate = if (monthlyIncome > 0) (netSavings / monthlyIncome) * 100 else 0.0

        FinancialSummary(
            totalBalance = balance,
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpense,
            netSavings = netSavings,
            savingsRate = savingsRate
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinancialSummary()
    )

    // Category Spend Breakdown
    val categorySpends: StateFlow<List<CategorySpend>> = combine(transactions, categories) { txList, catList ->
        val expenseTxs = txList.filter { it.type == "EXPENSE" }
        val totalExpense = expenseTxs.sumOf { it.amount }
        if (totalExpense == 0.0) return@combine emptyList<CategorySpend>()

        val grouped = expenseTxs.groupBy { it.category }
        val colorMap = catList.associate { it.name to it.colorHex }

        grouped.map { (catName, list) ->
            val sum = list.sumOf { it.amount }
            val color = colorMap[catName] ?: "#6B7280"
            val pct = (sum / totalExpense * 100).toFloat()
            CategorySpend(
                categoryName = catName,
                amount = sum,
                colorHex = color,
                percentage = pct
            )
        }.sortedByDescending { it.amount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // AI Insight State
    private val _aiInsightState = MutableStateFlow(AiInsightState())
    val aiInsightState: StateFlow<AiInsightState> = _aiInsightState.asStateFlow()

    // Receipt Scan State
    private val _receiptScanState = MutableStateFlow(ReceiptScanState())
    val receiptScanState: StateFlow<ReceiptScanState> = _receiptScanState.asStateFlow()

    // Filter & Search State
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow("ALL")
    val selectedTypeFilter = MutableStateFlow("ALL")

    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        transactions,
        searchQuery,
        selectedCategoryFilter,
        selectedTypeFilter
    ) { txList, query, cat, type ->
        txList.filter { tx ->
            val matchesQuery = query.isBlank() ||
                    tx.category.contains(query, ignoreCase = true) ||
                    tx.notes.contains(query, ignoreCase = true) ||
                    tx.merchant.contains(query, ignoreCase = true) ||
                    tx.amount.toString().contains(query)

            val matchesCat = (cat == "ALL" || tx.category.equals(cat, ignoreCase = true))
            val matchesType = (type == "ALL" || tx.type.equals(type, ignoreCase = true))

            matchesQuery && matchesCat && matchesType
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addTransaction(
        type: String,
        amount: Double,
        category: String,
        paymentMethod: String,
        notes: String,
        merchant: String,
        date: Long = System.currentTimeMillis(),
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    type = type,
                    amount = amount,
                    category = category,
                    date = date,
                    paymentMethod = paymentMethod,
                    notes = notes,
                    merchant = merchant,
                    photoUri = photoUri
                )
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun addOrUpdateBudget(category: String, limitAmount: Double) {
        viewModelScope.launch {
            repository.addOrUpdateBudget(
                BudgetEntity(
                    monthYear = currentMonthStr,
                    category = category,
                    limitAmount = limitAmount
                )
            )
        }
    }

    fun addGoal(title: String, targetAmount: Double, targetDate: Long, category: String, notes: String) {
        viewModelScope.launch {
            repository.addGoal(
                GoalEntity(
                    title = title,
                    targetAmount = targetAmount,
                    targetDate = targetDate,
                    category = category,
                    notes = notes
                )
            )
        }
    }

    fun addDepositToGoal(goal: GoalEntity, depositAmount: Double) {
        viewModelScope.launch {
            val updatedAmount = goal.currentAmount + depositAmount
            val isCompleted = updatedAmount >= goal.targetAmount
            repository.updateGoal(goal.copy(currentAmount = updatedAmount, isCompleted = isCompleted))
        }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteGoal(id)
        }
    }

    fun addBill(title: String, amount: Double, dueDate: Long, category: String) {
        viewModelScope.launch {
            repository.addBill(
                BillEntity(
                    title = title,
                    amount = amount,
                    dueDate = dueDate,
                    category = category,
                    isPaid = false
                )
            )
        }
    }

    fun toggleBillPaid(bill: BillEntity) {
        viewModelScope.launch {
            val updated = bill.copy(isPaid = !bill.isPaid)
            repository.updateBill(updated)
            if (updated.isPaid) {
                // Auto create transaction record when bill marked paid
                repository.addTransaction(
                    TransactionEntity(
                        type = "EXPENSE",
                        amount = bill.amount,
                        category = bill.category,
                        date = System.currentTimeMillis(),
                        paymentMethod = "UPI",
                        notes = "Bill Paid: ${bill.title}",
                        merchant = bill.title
                    )
                )
            }
        }
    }

    fun deleteBill(id: Long) {
        viewModelScope.launch {
            repository.deleteBill(id)
        }
    }

    fun askAiAssistant(userPrompt: String) {
        viewModelScope.launch {
            _aiInsightState.value = AiInsightState(isLoading = true)

            val summary = financialSummary.value
            val spends = categorySpends.value.take(5).joinToString(", ") { "${it.categoryName}: ₹${it.amount.toInt()}" }

            val contextData = """
                Total Balance: ₹${summary.totalBalance}
                Monthly Income: ₹${summary.monthlyIncome}
                Monthly Expenses: ₹${summary.monthlyExpenses}
                Net Savings: ₹${summary.netSavings} (Rate: ${String.format("%.1f", summary.savingsRate)}%)
                Top Expense Categories: $spends
            """.trimIndent()

            val response = geminiAssistant.analyzeFinancials(userPrompt, contextData)
            _aiInsightState.value = AiInsightState(isLoading = false, responseText = response)
        }
    }

    fun scanReceiptBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _receiptScanState.value = ReceiptScanState(isScanning = true)
            val result = geminiAssistant.scanReceiptOcr(bitmap)
            _receiptScanState.value = ReceiptScanState(isScanning = false, scannedResult = result)
        }
    }

    fun resetReceiptScan() {
        _receiptScanState.value = ReceiptScanState()
    }

    fun performCloudBackup() {
        viewModelScope.launch {
            repository.performCloudBackupSync()
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val current = userProfile.value ?: return@launch
            repository.updateProfile(current.copy(isDarkMode = !current.isDarkMode))
        }
    }
}

class PaisaViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaisaViewModel::class.java)) {
            val db = AppDatabase::class.java.let { clazz ->
                androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "paisatrack_ai.db"
                ).fallbackToDestructiveMigration().build()
            }
            val repo = PaisaRepository(
                db.transactionDao(),
                db.categoryDao(),
                db.budgetDao(),
                db.goalDao(),
                db.billDao(),
                db.userProfileDao()
            )
            @Suppress("UNCHECKED_CAST")
            return PaisaViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

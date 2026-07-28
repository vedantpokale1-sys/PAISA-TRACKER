package com.example.data.repository

import com.example.data.local.BillDao
import com.example.data.local.BudgetDao
import com.example.data.local.CategoryDao
import com.example.data.local.GoalDao
import com.example.data.local.TransactionDao
import com.example.data.local.UserProfileDao
import com.example.data.model.BillEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class PaisaRepository(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao,
    private val goalDao: GoalDao,
    private val billDao: BillDao,
    private val userProfileDao: UserProfileDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    val allGoals: Flow<List<GoalEntity>> = goalDao.getAllGoals()
    val allBills: Flow<List<BillEntity>> = billDao.getAllBills()
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()

    fun getBudgetsForMonth(monthYear: String): Flow<List<BudgetEntity>> {
        return budgetDao.getBudgetsForMonth(monthYear)
    }

    suspend fun initializeAppDataIfNeeded() = withContext(Dispatchers.IO) {
        // 1. Ensure User Profile with Private Device ID exists
        val profile = userProfileDao.getUserProfileDirect()
        if (profile == null) {
            val randomSuffix = UUID.randomUUID().toString().take(6).uppercase()
            val newProfile = UserProfileEntity(
                id = 1,
                privateDeviceId = "PT-AI-$randomSuffix",
                deviceName = "Android Personal Device",
                googleBackupEmail = "vedantpokale1@gmail.com",
                isCloudSyncEnabled = true,
                lastSyncTime = System.currentTimeMillis(),
                isDarkMode = true,
                currencySymbol = "₹"
            )
            userProfileDao.insertOrUpdateProfile(newProfile)
        }

        // 2. Ensure default categories
        val categories = categoryDao.getAllCategories().firstOrNull()
        if (categories.isNullOrEmpty()) {
            val defaultCategories = listOf(
                CategoryEntity(name = "Food", type = "EXPENSE", iconName = "Restaurant", colorHex = "#EF4444"),
                CategoryEntity(name = "Travel", type = "EXPENSE", iconName = "DirectionsCar", colorHex = "#3B82F6"),
                CategoryEntity(name = "Shopping", type = "EXPENSE", iconName = "ShoppingBag", colorHex = "#EC4899"),
                CategoryEntity(name = "Education", type = "EXPENSE", iconName = "School", colorHex = "#8B5CF6"),
                CategoryEntity(name = "Health", type = "EXPENSE", iconName = "MedicalServices", colorHex = "#10B981"),
                CategoryEntity(name = "Bills", type = "EXPENSE", iconName = "ReceiptLong", colorHex = "#F59E0B"),
                CategoryEntity(name = "Rent", type = "EXPENSE", iconName = "Home", colorHex = "#6366F1"),
                CategoryEntity(name = "Entertainment", type = "EXPENSE", iconName = "Movie", colorHex = "#14B8A6"),
                CategoryEntity(name = "Investment", type = "EXPENSE", iconName = "TrendingUp", colorHex = "#059669"),
                CategoryEntity(name = "Other", type = "EXPENSE", iconName = "MoreHoriz", colorHex = "#6B7280"),
                // Income
                CategoryEntity(name = "Salary", type = "INCOME", iconName = "Payments", colorHex = "#10B981"),
                CategoryEntity(name = "Business", type = "INCOME", iconName = "Store", colorHex = "#3B82F6"),
                CategoryEntity(name = "Freelance", type = "INCOME", iconName = "Work", colorHex = "#8B5CF6"),
                CategoryEntity(name = "Investment Return", type = "INCOME", iconName = "AccountBalance", colorHex = "#F59E0B")
            )
            categoryDao.insertCategories(defaultCategories)
        }

        // 3. Populate sample initial records if brand fresh database
        val transactions = transactionDao.getAllTransactions().firstOrNull()
        if (transactions.isNullOrEmpty()) {
            val now = System.currentTimeMillis()
            val dayMs = 86400000L

            val sampleTxs = listOf(
                TransactionEntity(type = "INCOME", amount = 85000.0, category = "Salary", date = now - 2 * dayMs, paymentMethod = "Net Banking", notes = "July Monthly Salary Credited", merchant = "Company Payroll"),
                TransactionEntity(type = "EXPENSE", amount = 500.0, category = "Food", date = now, paymentMethod = "UPI", notes = "Dinner with friends at Social", merchant = "Social Restaurant"),
                TransactionEntity(type = "EXPENSE", amount = 1200.0, category = "Travel", date = now - 1 * dayMs, paymentMethod = "UPI", notes = "Cab fare for office commute", merchant = "Uber India"),
                TransactionEntity(type = "EXPENSE", amount = 18000.0, category = "Rent", date = now - 5 * dayMs, paymentMethod = "UPI", notes = "Monthly apartment rent paid", merchant = "House Owner"),
                TransactionEntity(type = "EXPENSE", amount = 3400.0, category = "Shopping", date = now - 3 * dayMs, paymentMethod = "Credit Card", notes = "Groceries and household items", merchant = "DMart Supermarket"),
                TransactionEntity(type = "EXPENSE", amount = 5000.0, category = "Investment", date = now - 4 * dayMs, paymentMethod = "Net Banking", notes = "Monthly Index Fund SIP", merchant = "Zerodha Coin"),
                TransactionEntity(type = "EXPENSE", amount = 1500.0, category = "Bills", date = now - 6 * dayMs, paymentMethod = "UPI", notes = "Broadband & Electricity bill", merchant = "Airtel / Electricity Board")
            )

            sampleTxs.forEach { transactionDao.insertTransaction(it) }

            // Sample budgets
            val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
            budgetDao.insertOrUpdateBudget(BudgetEntity(monthYear = currentMonth, category = "ALL", limitAmount = 45000.0))
            budgetDao.insertOrUpdateBudget(BudgetEntity(monthYear = currentMonth, category = "Food", limitAmount = 8000.0))
            budgetDao.insertOrUpdateBudget(BudgetEntity(monthYear = currentMonth, category = "Travel", limitAmount = 5000.0))
            budgetDao.insertOrUpdateBudget(BudgetEntity(monthYear = currentMonth, category = "Shopping", limitAmount = 10000.0))

            // Sample goals
            goalDao.insertGoal(GoalEntity(title = "Emergency Fund", targetAmount = 150000.0, currentAmount = 85000.0, targetDate = now + 180 * dayMs, category = "Savings"))
            goalDao.insertGoal(GoalEntity(title = "New Tech Setup", targetAmount = 80000.0, currentAmount = 35000.0, targetDate = now + 90 * dayMs, category = "Tech"))

            // Sample bills
            billDao.insertBill(BillEntity(title = "Wifi & Broadband", amount = 999.0, dueDate = now + 5 * dayMs, category = "Bills", isPaid = false))
            billDao.insertBill(BillEntity(title = "Electricity Bill", amount = 1850.0, dueDate = now + 8 * dayMs, category = "Bills", isPaid = false))
            billDao.insertBill(BillEntity(title = "Credit Card Payment", amount = 12400.0, dueDate = now + 12 * dayMs, category = "Bills", isPaid = false))
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity): Long = withContext(Dispatchers.IO) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(id: Long) = withContext(Dispatchers.IO) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun addOrUpdateBudget(budget: BudgetEntity) = withContext(Dispatchers.IO) {
        budgetDao.insertOrUpdateBudget(budget)
    }

    suspend fun addGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
        goalDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
        goalDao.updateGoal(goal)
    }

    suspend fun deleteGoal(id: Long) = withContext(Dispatchers.IO) {
        goalDao.deleteGoal(id)
    }

    suspend fun addBill(bill: BillEntity) = withContext(Dispatchers.IO) {
        billDao.insertBill(bill)
    }

    suspend fun updateBill(bill: BillEntity) = withContext(Dispatchers.IO) {
        billDao.updateBill(bill)
    }

    suspend fun deleteBill(id: Long) = withContext(Dispatchers.IO) {
        billDao.deleteBill(id)
    }

    suspend fun addCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        categoryDao.insertCategory(category)
    }

    suspend fun updateProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        userProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun performCloudBackupSync(): Boolean = withContext(Dispatchers.IO) {
        val profile = userProfileDao.getUserProfileDirect()
        if (profile != null) {
            val updated = profile.copy(lastSyncTime = System.currentTimeMillis())
            userProfileDao.insertOrUpdateProfile(updated)
        }
        true
    }
}

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    EXPENSE, INCOME
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // EXPENSE or INCOME
    val amount: Double,
    val category: String,
    val date: Long, // timestamp
    val paymentMethod: String, // UPI, Credit Card, Cash, Net Banking, Debit Card
    val notes: String = "",
    val photoUri: String? = null,
    val merchant: String = "",
    val isSynced: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // EXPENSE or INCOME
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean = true
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monthYear: String, // e.g. "2026-07"
    val category: String, // "ALL" or specific category name
    val limitAmount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDate: Long,
    val category: String = "General",
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val dueDate: Long,
    val category: String,
    val isPaid: Boolean = false,
    val autoRemind: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val privateDeviceId: String,
    val deviceName: String = "Android Mobile Device",
    val googleBackupEmail: String? = null,
    val isCloudSyncEnabled: Boolean = true,
    val lastSyncTime: Long = System.currentTimeMillis(),
    val isDarkMode: Boolean = true,
    val currencySymbol: String = "₹"
)

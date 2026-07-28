package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AddTransactionScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.BillScannerScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PaisaTrackTheme
import com.example.ui.viewmodel.PaisaViewModel
import com.example.ui.viewmodel.PaisaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val viewModel: PaisaViewModel = viewModel(factory = PaisaViewModelFactory(context))
            val userProfile by viewModel.userProfile.collectAsState()

            PaisaTrackTheme(darkTheme = userProfile?.isDarkMode ?: true) {
                PaisaTrackApp(viewModel = viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Splash : Screen("splash", "Splash", Icons.Default.Home)
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Home)
    object Reports : Screen("reports", "Analytics", Icons.Default.PieChart)
    object AddTransaction : Screen("add_transaction", "Add", Icons.Default.Add)
    object AiAssistant : Screen("ai_assistant", "AI Advisor", Icons.Default.AutoAwesome)
    object Tools : Screen("tools", "Calculators", Icons.Default.Calculate)

    object History : Screen("history", "History", Icons.Default.ReceiptLong)
    object Budget : Screen("budget", "Budget", Icons.Default.TableChart)
    object Goals : Screen("goals", "Goals", Icons.Default.Savings)
    object BillScanner : Screen("bill_scanner", "Scan", Icons.Default.ReceiptLong)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun PaisaTrackApp(viewModel: PaisaViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val summary by viewModel.financialSummary.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val categorySpends by viewModel.categorySpends.collectAsState()
    val budgets by viewModel.currentMonthBudgets.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val aiInsightState by viewModel.aiInsightState.collectAsState()
    val receiptScanState by viewModel.receiptScanState.collectAsState()
    val filteredTransactions by viewModel.filteredTransactions.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCatFilter by viewModel.selectedCategoryFilter.collectAsState()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsState()

    val bottomNavScreens = listOf(
        Screen.Dashboard,
        Screen.Reports,
        Screen.Budget,
        Screen.AiAssistant,
        Screen.Tools,
        Screen.Settings
    )

    val showBottomBar = currentRoute != Screen.Splash.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavScreens.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title,
                                    tint = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    privateDeviceId = userProfile?.privateDeviceId ?: "PT-AI-LOCAL",
                    onStartClick = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    summary = summary,
                    profile = userProfile,
                    recentTransactions = transactions,
                    categorySpends = categorySpends,
                    categories = categories,
                    onAddExpenseClick = { navController.navigate(Screen.AddTransaction.route) },
                    onScanReceiptClick = { navController.navigate(Screen.BillScanner.route) },
                    onAiAssistantClick = { navController.navigate(Screen.AiAssistant.route) },
                    onCalculatorsClick = { navController.navigate(Screen.Tools.route) },
                    onSeeAllHistoryClick = { navController.navigate(Screen.History.route) },
                    onToggleThemeClick = { viewModel.toggleTheme() },
                    onDeleteTransactionClick = { viewModel.deleteTransaction(it) }
                )
            }

            composable(Screen.AddTransaction.route) {
                AddTransactionScreen(
                    categories = categories,
                    onBackClick = { navController.popBackStack() },
                    onSaveTransaction = { type, amount, cat, method, notes, merchant ->
                        viewModel.addTransaction(type, amount, cat, method, notes, merchant)
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    transactions = filteredTransactions,
                    categories = categories,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCatFilter,
                    selectedType = selectedTypeFilter,
                    onSearchChange = { viewModel.searchQuery.value = it },
                    onCategorySelect = { viewModel.selectedCategoryFilter.value = it },
                    onTypeSelect = { viewModel.selectedTypeFilter.value = it },
                    onDeleteTransaction = { viewModel.deleteTransaction(it) }
                )
            }

            composable(Screen.Budget.route) {
                BudgetScreen(
                    budgets = budgets,
                    categorySpends = categorySpends,
                    categories = categories,
                    totalMonthlyExpense = summary.monthlyExpenses,
                    onSaveBudget = { category, limitAmount ->
                        viewModel.addOrUpdateBudget(category, limitAmount)
                    }
                )
            }

            composable(Screen.AiAssistant.route) {
                AiAssistantScreen(
                    aiState = aiInsightState,
                    onAskAi = { viewModel.askAiAssistant(it) }
                )
            }

            composable(Screen.BillScanner.route) {
                BillScannerScreen(
                    scanState = receiptScanState,
                    onScanBitmap = { viewModel.scanReceiptBitmap(it) },
                    onConfirmExpense = { merchant, amount, category, notes ->
                        viewModel.addTransaction(
                            type = "EXPENSE",
                            amount = amount,
                            category = category,
                            paymentMethod = "UPI",
                            notes = notes,
                            merchant = merchant
                        )
                        navController.navigate(Screen.Dashboard.route)
                    },
                    onResetScan = { viewModel.resetReceiptScan() }
                )
            }

            composable(Screen.Reports.route) {
                ReportsScreen(
                    summary = summary,
                    categorySpends = categorySpends,
                    transactions = transactions
                )
            }

            composable(Screen.Goals.route) {
                GoalsScreen(
                    goals = goals,
                    onAddGoal = { title, targetAmount, targetDate, category, notes ->
                        viewModel.addGoal(title, targetAmount, targetDate, category, notes)
                    },
                    onAddDeposit = { goal, amount ->
                        viewModel.addDepositToGoal(goal, amount)
                    },
                    onDeleteGoal = { viewModel.deleteGoal(it) }
                )
            }

            composable(Screen.Tools.route) {
                ToolsScreen()
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    profile = userProfile,
                    onPerformCloudSync = { viewModel.performCloudBackup() },
                    onToggleTheme = { viewModel.toggleTheme() }
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.formatInr
import com.example.ui.theme.EmeraldPrimary
import kotlin.math.pow

@Composable
fun ToolsScreen() {
    var selectedToolTab by remember { mutableStateOf("EMI") }

    val tools = listOf("EMI", "SIP", "GST", "FD", "Tax 80C")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Indian Financial Calculators",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Smart financial tools tailored for India",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tools Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp)
        ) {
            tools.forEach { tool ->
                val isSelected = selectedToolTab == tool
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) EmeraldPrimary else Color.Transparent)
                        .clickable { selectedToolTab = tool }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tool,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when (selectedToolTab) {
            "EMI" -> EmiCalculatorWidget()
            "SIP" -> SipCalculatorWidget()
            "GST" -> GstCalculatorWidget()
            "FD" -> FdCalculatorWidget()
            "Tax 80C" -> TaxSavingTrackerWidget()
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun EmiCalculatorWidget() {
    var loanAmount by remember { mutableStateOf("500000") }
    var interestRate by remember { mutableStateOf("9.5") }
    var tenureYears by remember { mutableStateOf("5") }

    val p = loanAmount.toDoubleOrNull() ?: 0.0
    val r = (interestRate.toDoubleOrNull() ?: 0.0) / 12 / 100
    val n = (tenureYears.toDoubleOrNull() ?: 0.0) * 12

    val emi = if (p > 0 && r > 0 && n > 0) {
        val emiVal = (p * r * (1 + r).pow(n)) / ((1 + r).pow(n) - 1)
        emiVal
    } else 0.0

    val totalPayable = emi * n
    val totalInterest = (totalPayable - p).coerceAtLeast(0.0)

    Card(
        modifier = Modifier.fillMaxWidth().testTag("emi_calculator_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Loan EMI Calculator (₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = loanAmount,
                onValueChange = { loanAmount = it },
                label = { Text("Loan Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = interestRate,
                    onValueChange = { interestRate = it },
                    label = { Text("Annual Interest Rate (%)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tenureYears,
                    onValueChange = { tenureYears = it },
                    label = { Text("Tenure (Years)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldPrimary.copy(alpha = 0.15f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcResultRow("Monthly EMI", formatInr(emi), isHighlight = true)
                CalcResultRow("Total Interest Payable", formatInr(totalInterest))
                CalcResultRow("Total Amount Payable", formatInr(totalPayable))
            }
        }
    }
}

@Composable
fun SipCalculatorWidget() {
    var monthlyInvest by remember { mutableStateOf("5000") }
    var returnRate by remember { mutableStateOf("12") }
    var tenureYears by remember { mutableStateOf("10") }

    val p = monthlyInvest.toDoubleOrNull() ?: 0.0
    val i = (returnRate.toDoubleOrNull() ?: 0.0) / 12 / 100
    val n = (tenureYears.toDoubleOrNull() ?: 0.0) * 12

    val investedAmount = p * n
    val maturityValue = if (p > 0 && i > 0 && n > 0) {
        p * (((1 + i).pow(n) - 1) / i) * (1 + i)
    } else investedAmount

    val estimatedReturns = (maturityValue - investedAmount).coerceAtLeast(0.0)

    Card(
        modifier = Modifier.fillMaxWidth().testTag("sip_calculator_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("SIP Mutual Fund Investment Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = monthlyInvest,
                onValueChange = { monthlyInvest = it },
                label = { Text("Monthly SIP Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = returnRate,
                    onValueChange = { returnRate = it },
                    label = { Text("Expected Annual Return (%)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tenureYears,
                    onValueChange = { tenureYears = it },
                    label = { Text("Duration (Years)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF3B82F6).copy(alpha = 0.15f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcResultRow("Total Amount Invested", formatInr(investedAmount))
                CalcResultRow("Estimated Wealth Gain", formatInr(estimatedReturns))
                CalcResultRow("Maturity Wealth Projection", formatInr(maturityValue), isHighlight = true)
            }
        }
    }
}

@Composable
fun GstCalculatorWidget() {
    var amount by remember { mutableStateOf("1000") }
    var selectedSlab by remember { mutableStateOf(18.0) } // 5%, 12%, 18%, 28%

    val amt = amount.toDoubleOrNull() ?: 0.0
    val gstAmount = amt * (selectedSlab / 100.0)
    val totalExclusive = amt + gstAmount

    Card(
        modifier = Modifier.fillMaxWidth().testTag("gst_calculator_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Goods & Services Tax (GST) Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Net Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("GST Rate Slab", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(5.0, 12.0, 18.0, 28.0).forEach { slab ->
                    val isSel = selectedSlab == slab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedSlab = slab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${slab.toInt()}%", fontWeight = FontWeight.Bold, color = if (isSel) Color.Black else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldPrimary.copy(alpha = 0.15f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcResultRow("Base Price", formatInr(amt))
                CalcResultRow("GST Amount (${selectedSlab.toInt()}%)", formatInr(gstAmount))
                CalcResultRow("Total Price (Inclusive GST)", formatInr(totalExclusive), isHighlight = true)
            }
        }
    }
}

@Composable
fun FdCalculatorWidget() {
    var depositAmount by remember { mutableStateOf("100000") }
    var interestRate by remember { mutableStateOf("7.2") }
    var tenureYears by remember { mutableStateOf("3") }

    val p = depositAmount.toDoubleOrNull() ?: 0.0
    val r = (interestRate.toDoubleOrNull() ?: 0.0) / 100
    val t = tenureYears.toDoubleOrNull() ?: 0.0

    // Quarterly compounding formula
    val n = 4.0
    val maturityValue = if (p > 0 && r > 0 && t > 0) {
        p * (1 + r / n).pow(n * t)
    } else p

    val totalInterest = (maturityValue - p).coerceAtLeast(0.0)

    Card(
        modifier = Modifier.fillMaxWidth().testTag("fd_calculator_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Fixed Deposit (FD) Maturity Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = depositAmount,
                onValueChange = { depositAmount = it },
                label = { Text("Deposit Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = interestRate,
                    onValueChange = { interestRate = it },
                    label = { Text("Annual Interest (%)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tenureYears,
                    onValueChange = { tenureYears = it },
                    label = { Text("Tenure (Years)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF8B5CF6).copy(alpha = 0.15f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcResultRow("Principal Deposit", formatInr(p))
                CalcResultRow("Total Compound Interest", formatInr(totalInterest))
                CalcResultRow("FD Maturity Value", formatInr(maturityValue), isHighlight = true)
            }
        }
    }
}

@Composable
fun TaxSavingTrackerWidget() {
    var elssInput by remember { mutableStateOf("50000") }
    var ppfInput by remember { mutableStateOf("75000") }
    var epfInput by remember { mutableStateOf("25000") }

    val elss = elssInput.toDoubleOrNull() ?: 0.0
    val ppf = ppfInput.toDoubleOrNull() ?: 0.0
    val epf = epfInput.toDoubleOrNull() ?: 0.0

    val total80C = (elss + ppf + epf).coerceAtMost(150000.0)
    val remaining80C = (150000.0 - (elss + ppf + epf)).coerceAtLeast(0.0)

    Card(
        modifier = Modifier.fillMaxWidth().testTag("tax_saving_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Income Tax Section 80C Investment Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = elssInput,
                onValueChange = { elssInput = it },
                label = { Text("ELSS Mutual Funds (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = ppfInput,
                onValueChange = { ppfInput = it },
                label = { Text("Public Provident Fund - PPF (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = epfInput,
                onValueChange = { epfInput = it },
                label = { Text("Employee Provident Fund - EPF (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldPrimary.copy(alpha = 0.15f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalcResultRow("Total 80C Deduction Utilized", "${formatInr(total80C)} / ₹1,50,000", isHighlight = true)
                CalcResultRow("Remaining Tax Saving Limit", formatInr(remaining80C))
            }
        }
    }
}

@Composable
fun CalcResultRow(label: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isHighlight) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = if (isHighlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (isHighlight) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

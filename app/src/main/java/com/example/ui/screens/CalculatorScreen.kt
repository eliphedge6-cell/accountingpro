package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AccountingCalculatorEngine
import com.example.data.CalcMode
import com.example.model.CalculatorResult
import com.example.model.UiState
import com.example.ui.components.AiResponseCard
import com.example.ui.components.GoldBadge
import com.example.ui.components.JournalTableCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.MonoFontFamily

@Composable
fun CalculatorScreen(
    calcAiState: UiState<String>?,
    onClearAi: () -> Unit,
    onExplainWithAi: (CalculatorResult, String) -> Unit,
    onPrepareJournalEntry: (String, String) -> Unit
) {
    var mode by remember { mutableStateOf(CalcMode.DEPRECIATION) }
    var currency by remember { mutableStateOf("₦") }
    var resultState by remember { mutableStateOf<CalculatorResult?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    // Shared / per-mode inputs
    var f1 by remember(mode) { mutableStateOf(defaultVal(mode, 1)) }
    var f2 by remember(mode) { mutableStateOf(defaultVal(mode, 2)) }
    var f3 by remember(mode) { mutableStateOf(defaultVal(mode, 3)) }
    var f4 by remember(mode) { mutableStateOf(defaultVal(mode, 4)) }
    var f5 by remember(mode) { mutableStateOf(defaultVal(mode, 5)) }
    var f6 by remember(mode) { mutableStateOf(defaultVal(mode, 6)) }
    var f7 by remember(mode) { mutableStateOf(defaultVal(mode, 7)) }
    var f8 by remember(mode) { mutableStateOf(defaultVal(mode, 8)) }
    var f9 by remember(mode) { mutableStateOf(defaultVal(mode, 9)) }
    var boolOpt by remember(mode) { mutableStateOf(false) }

    var journalPrompt by remember { mutableStateOf("Bought delivery van for ₦4,500,000, paying ₦1,500,000 by bank transfer and the balance on credit.") }

    // Trial Balance dynamic rows
    val tbRows = remember {
        mutableStateListOf(
            Triple("Cash at Bank", 250000.0, true),
            Triple("Capital", 500000.0, false),
            Triple("Equipment", 350000.0, true),
            Triple("Trade Payables", 100000.0, false)
        )
    }
    var newTbName by remember { mutableStateOf("") }
    var newTbAmount by remember { mutableStateOf("") }
    var newTbIsDebit by remember { mutableStateOf(true) }

    fun d(s: String): Double = s.trim().replace(",", "").toDoubleOrNull() ?: 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Accounting Calculator", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Verified step-by-step formulas & zero invented figures",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("₦", "$", "£", "€").forEach { sym ->
                        FilterChip(
                            selected = currency == sym,
                            onClick = { currency = sym },
                            label = { Text(sym) }
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CalcMode.entries) { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = {
                            mode = m
                            resultState = null
                            errorText = null
                            onClearAi()
                        },
                        label = { Text(m.title) }
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(mode.title, style = MaterialTheme.typography.titleMedium)
                    Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    when (mode) {
                        CalcMode.DEPRECIATION -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Use Reducing Balance Method")
                                Switch(checked = boolOpt, onCheckedChange = { boolOpt = it })
                            }
                            NumField("Asset Cost ($currency)", f1) { f1 = it }
                            if (!boolOpt) {
                                NumField("Residual / Scrap Value ($currency)", f2) { f2 = it }
                                NumField("Useful Life (Years)", f3) { f3 = it }
                            } else {
                                NumField("Annual Depreciation Rate (%)", f4) { f4 = it }
                            }
                        }
                        CalcMode.PROFIT_LOSS, CalcMode.INCOME_STATEMENT -> {
                            NumField("Sales Revenue ($currency)", f1) { f1 = it }
                            NumField("Opening Inventory ($currency)", f2) { f2 = it }
                            NumField("Purchases ($currency)", f3) { f3 = it }
                            NumField("Closing Inventory ($currency)", f4) { f4 = it }
                            NumField("Other Income ($currency)", f5) { f5 = it }
                            NumField("Operating Expenses ($currency)", f6) { f6 = it }
                        }
                        CalcMode.TRIAL_BALANCE -> {
                            tbRows.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(row.first, modifier = Modifier.weight(1.4f), style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "$currency${row.second} (${if (row.third) "Dr" else "Cr"})",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { tbRows.removeAt(idx) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove account")
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = newTbName,
                                    onValueChange = { newTbName = it },
                                    label = { Text("Account") },
                                    modifier = Modifier.weight(1.2f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newTbAmount,
                                    onValueChange = { newTbAmount = it },
                                    label = { Text("Amount") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(selected = newTbIsDebit, onClick = { newTbIsDebit = true }, label = { Text("Debit") })
                                    FilterChip(selected = !newTbIsDebit, onClick = { newTbIsDebit = false }, label = { Text("Credit") })
                                }
                                OutlinedButton(onClick = {
                                    val amt = newTbAmount.toDoubleOrNull()
                                    if (newTbName.isNotBlank() && amt != null && amt > 0) {
                                        tbRows.add(Triple(newTbName.trim(), amt, newTbIsDebit))
                                        newTbName = ""
                                        newTbAmount = ""
                                    }
                                }) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Text("Add Row")
                                }
                            }
                        }
                        CalcMode.RATIOS -> {
                            NumField("Current Assets ($currency)", f1) { f1 = it }
                            NumField("Inventory ($currency)", f2) { f2 = it }
                            NumField("Current Liabilities ($currency)", f3) { f3 = it }
                            NumField("Revenue ($currency)", f4) { f4 = it }
                            NumField("Net Profit ($currency)", f5) { f5 = it }
                            NumField("Shareholders' Equity ($currency)", f6) { f6 = it }
                            NumField("Total Debt ($currency)", f7) { f7 = it }
                        }
                        CalcMode.BALANCE_SHEET -> {
                            NumField("Non-Current Assets ($currency)", f1) { f1 = it }
                            NumField("Current Assets ($currency)", f2) { f2 = it }
                            NumField("Opening Equity / Capital ($currency)", f3) { f3 = it }
                            NumField("Net Profit ($currency)", f4) { f4 = it }
                            NumField("Drawings / Dividends ($currency)", f5) { f5 = it }
                            NumField("Non-Current Liabilities ($currency)", f6) { f6 = it }
                            NumField("Current Liabilities ($currency)", f7) { f7 = it }
                        }
                        CalcMode.COST_OF_PRODUCTION -> {
                            NumField("Direct Materials Consumed ($currency)", f1) { f1 = it }
                            NumField("Direct Labour ($currency)", f2) { f2 = it }
                            NumField("Direct Expenses ($currency)", f3) { f3 = it }
                            NumField("Factory Overheads ($currency)", f4) { f4 = it }
                            NumField("Opening Work-in-Progress ($currency)", f5) { f5 = it }
                            NumField("Closing Work-in-Progress ($currency)", f6) { f6 = it }
                            NumField("Units Produced", f7) { f7 = it }
                        }
                        CalcMode.VARIANCES -> {
                            NumField("Actual Units Produced", f1) { f1 = it }
                            NumField("Std Material Qty per Unit", f2) { f2 = it }
                            NumField("Std Material Price ($currency)", f3) { f3 = it }
                            NumField("Actual Material Qty Used", f4) { f4 = it }
                            NumField("Actual Material Price ($currency)", f5) { f5 = it }
                            NumField("Std Labour Hours per Unit", f6) { f6 = it }
                            NumField("Std Wage Rate ($currency/hr)", f7) { f7 = it }
                            NumField("Actual Labour Hours Worked", f8) { f8 = it }
                            NumField("Actual Wage Rate ($currency/hr)", f9) { f9 = it }
                        }
                        CalcMode.MARGINAL_ABSORPTION -> {
                            NumField("Selling Price per Unit ($currency)", f1) { f1 = it }
                            NumField("Variable Production Cost/Unit ($currency)", f2) { f2 = it }
                            NumField("Fixed Production Overhead ($currency)", f3) { f3 = it }
                            NumField("Budgeted Output (Units)", f4) { f4 = it }
                            NumField("Actual Units Produced", f5) { f5 = it }
                            NumField("Actual Units Sold", f6) { f6 = it }
                        }
                        CalcMode.BREAK_EVEN -> {
                            NumField("Selling Price per Unit ($currency)", f1) { f1 = it }
                            NumField("Variable Cost per Unit ($currency)", f2) { f2 = it }
                            NumField("Total Fixed Costs ($currency)", f3) { f3 = it }
                            NumField("Target Profit ($currency)", f4) { f4 = it }
                            NumField("Expected Sales Volume (Units)", f5) { f5 = it }
                        }
                        CalcMode.INVESTMENT_APPRAISAL -> {
                            NumField("Initial Outlay Year 0 ($currency)", f1) { f1 = it }
                            NumField("Annual Net Cash Inflow ($currency)", f2) { f2 = it }
                            NumField("Project Life (Years)", f3) { f3 = it }
                            NumField("Cost of Capital (%)", f4) { f4 = it }
                        }
                        CalcMode.JOURNAL_ENTRY -> {
                            OutlinedTextField(
                                value = journalPrompt,
                                onValueChange = { journalPrompt = it },
                                label = { Text("Describe the accounting transaction") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )
                        }
                    }

                    if (errorText != null) {
                        Text(errorText ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = {
                            errorText = null
                            if (mode == CalcMode.JOURNAL_ENTRY) {
                                onPrepareJournalEntry(journalPrompt, currency)
                                return@Button
                            }
                            onClearAi()
                            val res = when (mode) {
                                CalcMode.DEPRECIATION -> AccountingCalculatorEngine.calculateDepreciation(d(f1), d(f2), d(f3), d(f4), boolOpt, currency)
                                CalcMode.PROFIT_LOSS, CalcMode.INCOME_STATEMENT -> AccountingCalculatorEngine.calculateProfitAndIncomeStatement(d(f1), d(f2), d(f3), d(f4), d(f6), d(f5), currency)
                                CalcMode.TRIAL_BALANCE -> AccountingCalculatorEngine.calculateTrialBalance(tbRows.toList(), currency)
                                CalcMode.RATIOS -> AccountingCalculatorEngine.calculateRatios(d(f1), d(f2), d(f3), d(f5), d(f4), d(f6), d(f7), currency)
                                CalcMode.BALANCE_SHEET -> AccountingCalculatorEngine.calculateBalanceSheet(d(f1), d(f2), d(f3), d(f4), d(f5), d(f6), d(f7), currency)
                                CalcMode.COST_OF_PRODUCTION -> AccountingCalculatorEngine.calculateCostOfProduction(d(f1), d(f2), d(f3), d(f4), d(f5), d(f6), d(f7), currency)
                                CalcMode.VARIANCES -> AccountingCalculatorEngine.calculateVariances(d(f2), d(f1), d(f3), d(f4), d(f5), d(f6), d(f7), d(f8), d(f9), currency)
                                CalcMode.MARGINAL_ABSORPTION -> AccountingCalculatorEngine.calculateMarginalVsAbsorption(d(f1), d(f2), d(f3), d(f4), d(f5), d(f6), currency)
                                CalcMode.BREAK_EVEN -> AccountingCalculatorEngine.calculateBreakEven(d(f1), d(f2), d(f3), d(f4), d(f5), currency)
                                CalcMode.INVESTMENT_APPRAISAL -> AccountingCalculatorEngine.calculateInvestmentAppraisal(d(f1), d(f2), d(f3).toInt(), d(f4), currency)
                                CalcMode.JOURNAL_ENTRY -> Result.failure(IllegalStateException())
                            }
                            res.onSuccess { resultState = it }.onFailure { errorText = it.message }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("calculate_button")
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (mode == CalcMode.JOURNAL_ENTRY) "Generate Journal Entry" else "Calculate Step-by-Step", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (resultState != null) {
            val r = resultState!!
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            GoldBadge(text = "6-Step Solution")
                        }

                        StepSection("1. Given Information", r.givenInformation.joinToString("\n• ", prefix = "• "))
                        StepSection("2. Formula", r.formula, mono = true)
                        StepSection("3. Substitution", r.substitution, mono = true)
                        StepSection("4. Step-by-Step Calculation", r.stepByStep.mapIndexed { idx, s -> "${idx + 1}. $s" }.joinToString("\n"))

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("5. Final Answer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    r.finalAnswer,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        StepSection("6. Lecturer Explanation", r.explanation)

                        if (r.journalRows.isNotEmpty()) {
                            Text("Ledger / Statement Summary", style = MaterialTheme.typography.titleSmall)
                            JournalTableCard(rows = r.journalRows)
                        }

                        OutlinedButton(
                            onClick = { onExplainWithAi(r, "Give an everyday analogy and highlight one common exam pitfall for this calculation.") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ask AI Tutor for Deeper Analogy & Exam Trap")
                        }
                    }
                }
            }
        }

        if (calcAiState != null) {
            item {
                AiResponseCard(
                    title = if (mode == CalcMode.JOURNAL_ENTRY) "AI Journal Entry Breakdown" else "AI Lecturer Walkthrough",
                    state = calcAiState
                )
            }
        }
    }
}

@Composable
private fun NumField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun StepSection(title: String, body: String, mono: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            body,
            style = if (mono) MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily) else MaterialTheme.typography.bodyMedium
        )
    }
}

private fun defaultVal(mode: CalcMode, field: Int): String = when (mode) {
    CalcMode.DEPRECIATION -> when (field) { 1 -> "1000000"; 2 -> "100000"; 3 -> "5"; 4 -> "20"; else -> "0" }
    CalcMode.PROFIT_LOSS, CalcMode.INCOME_STATEMENT -> when (field) { 1 -> "1500000"; 2 -> "180000"; 3 -> "820000"; 4 -> "210000"; 5 -> "35000"; 6 -> "320000"; else -> "0" }
    CalcMode.RATIOS -> when (field) { 1 -> "650000"; 2 -> "200000"; 3 -> "300000"; 4 -> "1800000"; 5 -> "270000"; 6 -> "900000"; 7 -> "300000"; else -> "0" }
    CalcMode.BALANCE_SHEET -> when (field) { 1 -> "1200000"; 2 -> "450000"; 3 -> "1000000"; 4 -> "280000"; 5 -> "80000"; 6 -> "300000"; 7 -> "150000"; else -> "0" }
    CalcMode.COST_OF_PRODUCTION -> when (field) { 1 -> "450000"; 2 -> "250000"; 3 -> "50000"; 4 -> "180000"; 5 -> "40000"; 6 -> "30000"; 7 -> "1000"; else -> "0" }
    CalcMode.VARIANCES -> when (field) { 1 -> "500"; 2 -> "2"; 3 -> "100"; 4 -> "1040"; 5 -> "96"; 6 -> "1.5"; 7 -> "500"; 8 -> "780"; 9 -> "510"; else -> "0" }
    CalcMode.MARGINAL_ABSORPTION -> when (field) { 1 -> "500"; 2 -> "280"; 3 -> "120000"; 4 -> "1000"; 5 -> "1100"; 6 -> "950"; else -> "0" }
    CalcMode.BREAK_EVEN -> when (field) { 1 -> "1200"; 2 -> "700"; 3 -> "250000"; 4 -> "100000"; 5 -> "800"; else -> "0" }
    CalcMode.INVESTMENT_APPRAISAL -> when (field) { 1 -> "1000000"; 2 -> "350000"; 3 -> "5"; 4 -> "12"; else -> "0" }
    else -> ""
}

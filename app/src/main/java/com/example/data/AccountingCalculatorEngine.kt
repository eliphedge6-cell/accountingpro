package com.example.data

import com.example.model.CalculatorResult
import com.example.model.JournalRow
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

enum class CalcMode(val title: String, val subtitle: String) {
    DEPRECIATION("Depreciation", "Straight-line & reducing balance"),
    PROFIT_LOSS("Gross & Net Profit", "Trading & profit/loss calculation"),
    TRIAL_BALANCE("Trial Balance", "Verify Dr = Cr totals & suspense"),
    RATIOS("Accounting Ratios", "Liquidity, profitability & gearing"),
    INCOME_STATEMENT("Income Statement", "Full Statement of Profit or Loss"),
    BALANCE_SHEET("Financial Position", "Assets = Equity + Liabilities check"),
    COST_OF_PRODUCTION("Cost of Production", "Prime cost & manufacturing cost"),
    VARIANCES("Standard Variances", "Material & labour price/usage"),
    MARGINAL_ABSORPTION("Marginal vs Absorption", "Unit cost & profit reconciliation"),
    BREAK_EVEN("Break-Even Point", "BEP units, revenue & safety margin"),
    INVESTMENT_APPRAISAL("Investment Appraisal", "NPV, Payback Period & ARR"),
    JOURNAL_ENTRY("AI Journal Entry", "Double-entry Dr/Cr generator")
}

object AccountingCalculatorEngine {

    private fun fmt(value: Double, currency: String = "₦"): String {
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "$currency${nf.format(value)}"
    }

    private fun fmtNum(value: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return nf.format(value)
    }

    fun calculateDepreciation(
        cost: Double,
        residualValue: Double,
        usefulLifeYears: Double,
        reducingRatePercent: Double,
        isReducingBalance: Boolean,
        currency: String
    ): Result<CalculatorResult> {
        if (cost <= 0) return Result.failure(IllegalArgumentException("Asset cost must be greater than 0."))
        if (residualValue < 0 || residualValue >= cost) {
            return Result.failure(IllegalArgumentException("Residual value must be >= 0 and less than asset cost."))
        }
        return if (!isReducingBalance) {
            if (usefulLifeYears <= 0) return Result.failure(IllegalArgumentException("Useful life must be > 0 years."))
            val depreciableAmount = cost - residualValue
            val annualDep = depreciableAmount / usefulLifeYears
            val year1Nbv = cost - annualDep
            Result.success(
                CalculatorResult(
                    title = "Straight-Line Depreciation (IAS 16)",
                    givenInformation = listOf(
                        "Cost of Asset = ${fmt(cost, currency)}",
                        "Residual (Scrap) Value = ${fmt(residualValue, currency)}",
                        "Useful Life = ${fmtNum(usefulLifeYears)} years"
                    ),
                    formula = "Annual Depreciation = (Cost - Residual Value) / Useful Life",
                    substitution = "(${fmt(cost, currency)} - ${fmt(residualValue, currency)}) / ${fmtNum(usefulLifeYears)}",
                    stepByStep = listOf(
                        "Depreciable Amount = ${fmt(cost, currency)} - ${fmt(residualValue, currency)} = ${fmt(depreciableAmount, currency)}",
                        "Annual Depreciation = ${fmt(depreciableAmount, currency)} / ${fmtNum(usefulLifeYears)} = ${fmt(annualDep, currency)}",
                        "Year 1 Carrying Amount (NBV) = ${fmt(cost, currency)} - ${fmt(annualDep, currency)} = ${fmt(year1Nbv, currency)}"
                    ),
                    finalAnswer = "${fmt(annualDep, currency)} per year (Year 1 NBV: ${fmt(year1Nbv, currency)})",
                    explanation = "Under the straight-line method (IAS 16), the asset's depreciable amount is allocated evenly over each year of its useful life because economic benefits are consumed uniformly.",
                    journalRows = listOf(
                        JournalRow("Depreciation Expense (P&L)", fmt(annualDep, currency), "-"),
                        JournalRow("Accumulated Depreciation (SFP)", "-", fmt(annualDep, currency))
                    )
                )
            )
        } else {
            if (reducingRatePercent <= 0 || reducingRatePercent >= 100) {
                return Result.failure(IllegalArgumentException("Reducing balance rate must be between 0% and 100%."))
            }
            val rate = reducingRatePercent / 100.0
            val year1Dep = cost * rate
            val year1Nbv = cost - year1Dep
            val year2Dep = year1Nbv * rate
            val year2Nbv = year1Nbv - year2Dep
            Result.success(
                CalculatorResult(
                    title = "Reducing Balance Depreciation (IAS 16)",
                    givenInformation = listOf(
                        "Cost of Asset = ${fmt(cost, currency)}",
                        "Depreciation Rate = ${fmtNum(reducingRatePercent)}% p.a."
                    ),
                    formula = "Annual Depreciation = Carrying Amount (NBV) × Rate",
                    substitution = "Year 1: ${fmt(cost, currency)} × ${fmtNum(reducingRatePercent)}%",
                    stepByStep = listOf(
                        "Year 1 Depreciation = ${fmt(cost, currency)} × $rate = ${fmt(year1Dep, currency)}",
                        "Year 1 NBV = ${fmt(cost, currency)} - ${fmt(year1Dep, currency)} = ${fmt(year1Nbv, currency)}",
                        "Year 2 Depreciation = ${fmt(year1Nbv, currency)} × $rate = ${fmt(year2Dep, currency)}",
                        "Year 2 NBV = ${fmt(year1Nbv, currency)} - ${fmt(year2Dep, currency)} = ${fmt(year2Nbv, currency)}"
                    ),
                    finalAnswer = "Year 1: ${fmt(year1Dep, currency)} | Year 2: ${fmt(year2Dep, currency)}",
                    explanation = "The reducing balance method charges higher depreciation in earlier years when the asset is most productive and repair costs are lower.",
                    journalRows = listOf(
                        JournalRow("Depreciation Expense (Year 1)", fmt(year1Dep, currency), "-"),
                        JournalRow("Accumulated Depreciation", "-", fmt(year1Dep, currency))
                    )
                )
            )
        }
    }

    fun calculateProfitAndIncomeStatement(
        revenue: Double,
        openingInventory: Double,
        purchases: Double,
        closingInventory: Double,
        operatingExpenses: Double,
        otherIncome: Double,
        currency: String
    ): Result<CalculatorResult> {
        if (revenue < 0 || openingInventory < 0 || purchases < 0 || closingInventory < 0 || operatingExpenses < 0) {
            return Result.failure(IllegalArgumentException("Monetary inputs cannot be negative."))
        }
        val goodsAvailable = openingInventory + purchases
        val costOfSales = goodsAvailable - closingInventory
        val grossProfit = revenue - costOfSales
        val netProfit = grossProfit + otherIncome - operatingExpenses
        val gpMargin = if (revenue > 0) (grossProfit / revenue) * 100.0 else 0.0
        val npMargin = if (revenue > 0) (netProfit / revenue) * 100.0 else 0.0

        return Result.success(
            CalculatorResult(
                title = "Income Statement & Profit Calculation",
                givenInformation = listOf(
                    "Sales Revenue = ${fmt(revenue, currency)}",
                    "Opening Inventory = ${fmt(openingInventory, currency)}",
                    "Purchases = ${fmt(purchases, currency)}",
                    "Closing Inventory = ${fmt(closingInventory, currency)}",
                    "Other Income = ${fmt(otherIncome, currency)}",
                    "Operating Expenses = ${fmt(operatingExpenses, currency)}"
                ),
                formula = "Cost of Sales = Opening Inventory + Purchases - Closing Inventory; Gross Profit = Revenue - Cost of Sales; Net Profit = Gross Profit + Other Income - Operating Expenses",
                substitution = "COS = ${fmt(openingInventory, currency)} + ${fmt(purchases, currency)} - ${fmt(closingInventory, currency)}",
                stepByStep = listOf(
                    "Goods Available for Sale = ${fmt(openingInventory, currency)} + ${fmt(purchases, currency)} = ${fmt(goodsAvailable, currency)}",
                    "Cost of Sales = ${fmt(goodsAvailable, currency)} - ${fmt(closingInventory, currency)} = ${fmt(costOfSales, currency)}",
                    "Gross Profit = ${fmt(revenue, currency)} - ${fmt(costOfSales, currency)} = ${fmt(grossProfit, currency)} (Margin: ${fmtNum(gpMargin)}%)",
                    "Net Profit = ${fmt(grossProfit, currency)} + ${fmt(otherIncome, currency)} - ${fmt(operatingExpenses, currency)} = ${fmt(netProfit, currency)} (Margin: ${fmtNum(npMargin)}%)"
                ),
                finalAnswer = "Gross Profit: ${fmt(grossProfit, currency)} | Net Profit: ${fmt(netProfit, currency)}",
                explanation = "Under the matching/accrual concept, closing inventory is deducted from goods available for sale because unsold goods remain an asset at period-end rather than an expense.",
                journalRows = listOf(
                    JournalRow("Sales Revenue", fmt(revenue, currency), "-"),
                    JournalRow("Cost of Sales", "-", fmt(costOfSales, currency)),
                    JournalRow("Operating Expenses", "-", fmt(operatingExpenses, currency)),
                    JournalRow("Net Profit transferred to Capital/Retained Earnings", "-", fmt(netProfit, currency))
                )
            )
        )
    }

    fun calculateTrialBalance(
        entries: List<Triple<String, Double, Boolean>>, // name, amount, isDebit
        currency: String
    ): Result<CalculatorResult> {
        if (entries.isEmpty()) return Result.failure(IllegalArgumentException("Add at least one ledger balance."))
        val totalDr = entries.filter { it.third }.sumOf { it.second }
        val totalCr = entries.filter { !it.third }.sumOf { it.second }
        val diff = kotlin.math.abs(totalDr - totalCr)
        val balanced = diff < 0.005

        val rows = entries.map { (name, amt, isDr) ->
            JournalRow(
                account = name,
                debit = if (isDr) fmt(amt, currency) else "-",
                credit = if (!isDr) fmt(amt, currency) else "-"
            )
        }.toMutableList()

        if (!balanced) {
            rows.add(
                JournalRow(
                    account = "Suspense Account (Balancing Figure)",
                    debit = if (totalDr < totalCr) fmt(diff, currency) else "-",
                    credit = if (totalCr < totalDr) fmt(diff, currency) else "-"
                )
            )
        }

        return Result.success(
            CalculatorResult(
                title = "Trial Balance Verification",
                givenInformation = entries.map { "${it.first}: ${fmt(it.second, currency)} (${if (it.third) "Dr" else "Cr"})" },
                formula = "Total Debit Balances = Total Credit Balances",
                substitution = "Dr ${fmt(totalDr, currency)} vs Cr ${fmt(totalCr, currency)}",
                stepByStep = listOf(
                    "Sum of Debit Balances = ${fmt(totalDr, currency)}",
                    "Sum of Credit Balances = ${fmt(totalCr, currency)}",
                    if (balanced) "Difference = ${fmt(0.0, currency)} (Trial Balance agrees!)"
                    else "Imbalance = ${fmt(diff, currency)} placed temporarily in Suspense Account (${if (totalDr < totalCr) "Debit" else "Credit"} side)"
                ),
                finalAnswer = if (balanced) "Balanced at ${fmt(totalDr, currency)}" else "Out of balance by ${fmt(diff, currency)}",
                explanation = if (balanced) {
                    "Every debit entry had an equal and opposite credit entry. Note that a balanced trial balance confirms arithmetic accuracy, though errors of omission, commission, or principle may still exist."
                } else {
                    "Debits and credits do not match. Temporarily open a Suspense Account for ${fmt(diff, currency)} while investigating single-sided entries or casting errors."
                },
                journalRows = rows
            )
        )
    }

    fun calculateRatios(
        currentAssets: Double,
        inventory: Double,
        currentLiabilities: Double,
        netProfit: Double,
        revenue: Double,
        equity: Double,
        totalDebt: Double,
        currency: String
    ): Result<CalculatorResult> {
        if (currentLiabilities <= 0 || equity <= 0 || revenue <= 0) {
            return Result.failure(IllegalArgumentException("Current liabilities, equity, and revenue must be greater than 0."))
        }
        val currentRatio = currentAssets / currentLiabilities
        val quickRatio = (currentAssets - inventory) / currentLiabilities
        val netMargin = (netProfit / revenue) * 100.0
        val roe = (netProfit / equity) * 100.0
        val gearing = (totalDebt / (totalDebt + equity)) * 100.0

        return Result.success(
            CalculatorResult(
                title = "Financial Ratio Analysis",
                givenInformation = listOf(
                    "Current Assets = ${fmt(currentAssets, currency)}, Inventory = ${fmt(inventory, currency)}",
                    "Current Liabilities = ${fmt(currentLiabilities, currency)}",
                    "Revenue = ${fmt(revenue, currency)}, Net Profit = ${fmt(netProfit, currency)}",
                    "Shareholders' Equity = ${fmt(equity, currency)}, Total Debt = ${fmt(totalDebt, currency)}"
                ),
                formula = "Current Ratio = CA/CL; Quick Ratio = (CA-Inv)/CL; Net Margin = (NP/Rev)×100; ROE = (NP/Equity)×100; Gearing = Debt/(Debt+Equity)×100",
                substitution = "CR = ${fmtNum(currentAssets)}/${fmtNum(currentLiabilities)}; QR = (${fmtNum(currentAssets)}-${fmtNum(inventory)})/${fmtNum(currentLiabilities)}",
                stepByStep = listOf(
                    "Current Ratio = ${fmtNum(currentRatio)} : 1",
                    "Quick (Acid-Test) Ratio = ${fmtNum(quickRatio)} : 1",
                    "Net Profit Margin = ${fmtNum(netMargin)}%",
                    "Return on Equity (ROE) = ${fmtNum(roe)}%",
                    "Capital Gearing = ${fmtNum(gearing)}%"
                ),
                finalAnswer = "Current: ${fmtNum(currentRatio)}:1 | Quick: ${fmtNum(quickRatio)}:1 | ROE: ${fmtNum(roe)}%",
                explanation = "Liquidity ratios assess short-term solvency (quick ratio excludes slower-moving inventory). Profitability and gearing measure shareholder return against financial leverage risk."
            )
        )
    }

    fun calculateBalanceSheet(
        nonCurrentAssets: Double,
        currentAssets: Double,
        equityCapital: Double,
        netProfit: Double,
        drawingsOrDividends: Double,
        nonCurrentLiabilities: Double,
        currentLiabilities: Double,
        currency: String
    ): Result<CalculatorResult> {
        val totalAssets = nonCurrentAssets + currentAssets
        val closingEquity = equityCapital + netProfit - drawingsOrDividends
        val totalLiabilities = nonCurrentLiabilities + currentLiabilities
        val equityPlusLiab = closingEquity + totalLiabilities
        val diff = kotlin.math.abs(totalAssets - equityPlusLiab)

        return Result.success(
            CalculatorResult(
                title = "Statement of Financial Position (IAS 1)",
                givenInformation = listOf(
                    "Non-Current Assets = ${fmt(nonCurrentAssets, currency)}, Current Assets = ${fmt(currentAssets, currency)}",
                    "Opening Capital/Equity = ${fmt(equityCapital, currency)}, Net Profit = ${fmt(netProfit, currency)}, Drawings/Dividends = ${fmt(drawingsOrDividends, currency)}",
                    "Non-Current Liabilities = ${fmt(nonCurrentLiabilities, currency)}, Current Liabilities = ${fmt(currentLiabilities, currency)}"
                ),
                formula = "Accounting Equation: Total Assets = Closing Equity + Total Liabilities",
                substitution = "${fmt(totalAssets, currency)} vs (${fmt(closingEquity, currency)} + ${fmt(totalLiabilities, currency)})",
                stepByStep = listOf(
                    "Total Assets = ${fmt(nonCurrentAssets, currency)} + ${fmt(currentAssets, currency)} = ${fmt(totalAssets, currency)}",
                    "Closing Equity = ${fmt(equityCapital, currency)} + ${fmt(netProfit, currency)} - ${fmt(drawingsOrDividends, currency)} = ${fmt(closingEquity, currency)}",
                    "Total Liabilities = ${fmt(nonCurrentLiabilities, currency)} + ${fmt(currentLiabilities, currency)} = ${fmt(totalLiabilities, currency)}",
                    "Equity + Liabilities = ${fmt(equityPlusLiab, currency)} (Variance: ${fmt(diff, currency)})"
                ),
                finalAnswer = if (diff < 0.01) "Balanced at ${fmt(totalAssets, currency)}" else "Assets: ${fmt(totalAssets, currency)} | Eq+Liab: ${fmt(equityPlusLiab, currency)} (Diff: ${fmt(diff, currency)})",
                explanation = "The Statement of Financial Position reflects the fundamental accounting equation at a specific reporting date: resources controlled (Assets) equal claims by owners (Equity) and external creditors (Liabilities)."
            )
        )
    }

    fun calculateCostOfProduction(
        directMaterials: Double,
        directLabour: Double,
        directExpenses: Double,
        factoryOverheads: Double,
        openingWip: Double,
        closingWip: Double,
        unitsProduced: Double,
        currency: String
    ): Result<CalculatorResult> {
        val primeCost = directMaterials + directLabour + directExpenses
        val totalFactoryCost = primeCost + factoryOverheads
        val costOfProduction = totalFactoryCost + openingWip - closingWip
        val unitCost = if (unitsProduced > 0) costOfProduction / unitsProduced else 0.0

        return Result.success(
            CalculatorResult(
                title = "Manufacturing Cost of Production",
                givenInformation = listOf(
                    "Direct Materials = ${fmt(directMaterials, currency)}, Direct Labour = ${fmt(directLabour, currency)}, Direct Expenses = ${fmt(directExpenses, currency)}",
                    "Factory Overheads = ${fmt(factoryOverheads, currency)}",
                    "Opening WIP = ${fmt(openingWip, currency)}, Closing WIP = ${fmt(closingWip, currency)}",
                    "Units Produced = ${fmtNum(unitsProduced)}"
                ),
                formula = "Prime Cost = DM + DL + DE; Cost of Production = Prime Cost + Factory Overheads + Opening WIP - Closing WIP",
                substitution = "${fmt(primeCost, currency)} + ${fmt(factoryOverheads, currency)} + ${fmt(openingWip, currency)} - ${fmt(closingWip, currency)}",
                stepByStep = listOf(
                    "Prime Cost = ${fmt(primeCost, currency)}",
                    "Total Manufacturing Cost = ${fmt(primeCost, currency)} + ${fmt(factoryOverheads, currency)} = ${fmt(totalFactoryCost, currency)}",
                    "Production Cost of Completed Goods = ${fmt(totalFactoryCost, currency)} + ${fmt(openingWip, currency)} - ${fmt(closingWip, currency)} = ${fmt(costOfProduction, currency)}",
                    if (unitsProduced > 0) "Unit Production Cost = ${fmt(costOfProduction, currency)} / ${fmtNum(unitsProduced)} = ${fmt(unitCost, currency)} per unit" else "Enter units > 0 for unit cost"
                ),
                finalAnswer = "Cost of Production: ${fmt(costOfProduction, currency)}" + if (unitsProduced > 0) " (${fmt(unitCost, currency)}/unit)" else "",
                explanation = "Prime cost captures all traceable direct costs. Adding factory overheads and adjusting for unfinished work-in-progress gives the factory cost of finished goods transferred to the Income Statement."
            )
        )
    }

    fun calculateVariances(
        stdQtyPerUnit: Double,
        actualUnits: Double,
        stdPrice: Double,
        actualQtyPurchasedUsed: Double,
        actualPrice: Double,
        stdHoursPerUnit: Double,
        stdWageRate: Double,
        actualHoursWorked: Double,
        actualWageRate: Double,
        currency: String
    ): Result<CalculatorResult> {
        val stdQtyAllowed = stdQtyPerUnit * actualUnits
        val matPriceVar = (stdPrice - actualPrice) * actualQtyPurchasedUsed
        val matUsageVar = (stdQtyAllowed - actualQtyPurchasedUsed) * stdPrice
        val totalMatVar = matPriceVar + matUsageVar

        val stdHoursAllowed = stdHoursPerUnit * actualUnits
        val labRateVar = (stdWageRate - actualWageRate) * actualHoursWorked
        val labEffVar = (stdHoursAllowed - actualHoursWorked) * stdWageRate
        val totalLabVar = labRateVar + labEffVar

        fun tag(v: Double): String = if (v >= 0) "${fmt(v, currency)} (F)" else "${fmt(kotlin.math.abs(v), currency)} (A)"

        return Result.success(
            CalculatorResult(
                title = "Standard Costing Variance Analysis",
                givenInformation = listOf(
                    "Actual Output = ${fmtNum(actualUnits)} units",
                    "Material Std: ${fmtNum(stdQtyPerUnit)}/unit @ ${fmt(stdPrice, currency)}; Actual: ${fmtNum(actualQtyPurchasedUsed)} @ ${fmt(actualPrice, currency)}",
                    "Labour Std: ${fmtNum(stdHoursPerUnit)} hrs/unit @ ${fmt(stdWageRate, currency)}; Actual: ${fmtNum(actualHoursWorked)} hrs @ ${fmt(actualWageRate, currency)}"
                ),
                formula = "MPV = (SP - AP) × AQ; MUV = (SQ - AQ) × SP; LRV = (SR - AR) × AH; LEV = (SH - AH) × SR",
                substitution = "SQ = ${fmtNum(stdQtyAllowed)}, SH = ${fmtNum(stdHoursAllowed)}",
                stepByStep = listOf(
                    "Material Price Variance = (${fmtNum(stdPrice)} - ${fmtNum(actualPrice)}) × ${fmtNum(actualQtyPurchasedUsed)} = ${tag(matPriceVar)}",
                    "Material Usage Variance = (${fmtNum(stdQtyAllowed)} - ${fmtNum(actualQtyPurchasedUsed)}) × ${fmtNum(stdPrice)} = ${tag(matUsageVar)}",
                    "Total Material Variance = ${tag(totalMatVar)}",
                    "Labour Rate Variance = (${fmtNum(stdWageRate)} - ${fmtNum(actualWageRate)}) × ${fmtNum(actualHoursWorked)} = ${tag(labRateVar)}",
                    "Labour Efficiency Variance = (${fmtNum(stdHoursAllowed)} - ${fmtNum(actualHoursWorked)}) × ${fmtNum(stdWageRate)} = ${tag(labEffVar)}",
                    "Total Labour Variance = ${tag(totalLabVar)}"
                ),
                finalAnswer = "Material: ${tag(totalMatVar)} | Labour: ${tag(totalLabVar)}",
                explanation = "Favourable (F) variances mean actual costs were lower than standard flexed for actual output; Adverse (A) variances indicate overspending or inefficiency."
            )
        )
    }

    fun calculateMarginalVsAbsorption(
        sellingPrice: Double,
        variableCostPerUnit: Double,
        fixedProductionOverhead: Double,
        budgetedUnits: Double,
        unitsProduced: Double,
        unitsSold: Double,
        currency: String
    ): Result<CalculatorResult> {
        if (budgetedUnits <= 0 || unitsProduced < 0 || unitsSold < 0) {
            return Result.failure(IllegalArgumentException("Budgeted units must be > 0 and production/sales cannot be negative."))
        }
        val oar = fixedProductionOverhead / budgetedUnits
        val absorptionUnitCost = variableCostPerUnit + oar
        val closingInventoryUnits = unitsProduced - unitsSold

        val revenue = sellingPrice * unitsSold
        val marginalProfit = (sellingPrice - variableCostPerUnit) * unitsSold - fixedProductionOverhead
        val absorptionCostOfSales = (unitsProduced * absorptionUnitCost) - (closingInventoryUnits * absorptionUnitCost)
        val underOverAbsorbed = (unitsProduced * oar) - fixedProductionOverhead
        val absorptionProfit = revenue - absorptionCostOfSales + underOverAbsorbed
        val profitDiff = absorptionProfit - marginalProfit

        return Result.success(
            CalculatorResult(
                title = "Marginal vs Absorption Costing",
                givenInformation = listOf(
                    "Selling Price = ${fmt(sellingPrice, currency)}/unit, Variable Cost = ${fmt(variableCostPerUnit, currency)}/unit",
                    "Fixed Production Overhead = ${fmt(fixedProductionOverhead, currency)}, Budgeted Output = ${fmtNum(budgetedUnits)} units",
                    "Produced = ${fmtNum(unitsProduced)} units, Sold = ${fmtNum(unitsSold)} units (Closing Inv Change = ${fmtNum(closingInventoryUnits)} units)"
                ),
                formula = "OAR = Fixed Overhead / Budgeted Units; Profit Difference = Change in Inventory Units × OAR",
                substitution = "OAR = ${fmt(fixedProductionOverhead, currency)} / ${fmtNum(budgetedUnits)} = ${fmt(oar, currency)}/unit",
                stepByStep = listOf(
                    "Fixed Overhead Absorption Rate (OAR) = ${fmt(oar, currency)}/unit",
                    "Full Absorption Cost/unit = ${fmt(variableCostPerUnit, currency)} + ${fmt(oar, currency)} = ${fmt(absorptionUnitCost, currency)}",
                    "Marginal Costing Profit = Contribution (${fmt((sellingPrice - variableCostPerUnit) * unitsSold, currency)}) - Fixed OH (${fmt(fixedProductionOverhead, currency)}) = ${fmt(marginalProfit, currency)}",
                    "Over/(Under)-Absorption = ${fmt(underOverAbsorbed, currency)}",
                    "Absorption Costing Profit = ${fmt(absorptionProfit, currency)}",
                    "Reconciliation Difference = ${fmtNum(closingInventoryUnits)} × ${fmt(oar, currency)} = ${fmt(profitDiff, currency)}"
                ),
                finalAnswer = "Marginal: ${fmt(marginalProfit, currency)} | Absorption: ${fmt(absorptionProfit, currency)}",
                explanation = "When production exceeds sales, absorption costing defers part of fixed production overhead in closing inventory, yielding higher profit than marginal costing by (Inventory Change × OAR)."
            )
        )
    }

    fun calculateBreakEven(
        sellingPrice: Double,
        variableCost: Double,
        fixedCosts: Double,
        targetProfit: Double,
        expectedSalesUnits: Double,
        currency: String
    ): Result<CalculatorResult> {
        val contribution = sellingPrice - variableCost
        if (contribution <= 0) {
            return Result.failure(IllegalArgumentException("Selling price must exceed variable cost per unit for positive contribution."))
        }
        val bepUnits = fixedCosts / contribution
        val bepRevenue = bepUnits * sellingPrice
        val csRatio = (contribution / sellingPrice) * 100.0
        val targetUnits = (fixedCosts + targetProfit) / contribution
        val marginOfSafetyUnits = expectedSalesUnits - bepUnits
        val marginOfSafetyPct = if (expectedSalesUnits > 0) (marginOfSafetyUnits / expectedSalesUnits) * 100.0 else 0.0

        return Result.success(
            CalculatorResult(
                title = "CVP & Break-Even Analysis",
                givenInformation = listOf(
                    "Selling Price = ${fmt(sellingPrice, currency)}/unit, Variable Cost = ${fmt(variableCost, currency)}/unit",
                    "Total Fixed Costs = ${fmt(fixedCosts, currency)}, Target Profit = ${fmt(targetProfit, currency)}",
                    "Expected Sales Volume = ${fmtNum(expectedSalesUnits)} units"
                ),
                formula = "BEP (Units) = Fixed Costs / Contribution per Unit; BEP (Revenue) = BEP Units × Selling Price",
                substitution = "${fmt(fixedCosts, currency)} / (${fmt(sellingPrice, currency)} - ${fmt(variableCost, currency)})",
                stepByStep = listOf(
                    "Contribution per Unit = ${fmt(contribution, currency)} (C/S Ratio = ${fmtNum(csRatio)}%)",
                    "Break-Even Point (Units) = ${fmtNum(bepUnits)} units",
                    "Break-Even Revenue = ${fmt(bepRevenue, currency)}",
                    "Units for Target Profit (${fmt(targetProfit, currency)}) = ${fmtNum(targetUnits)} units",
                    "Margin of Safety = ${fmtNum(marginOfSafetyUnits)} units (${fmtNum(marginOfSafetyPct)}%)"
                ),
                finalAnswer = "BEP: ${fmtNum(bepUnits)} units (${fmt(bepRevenue, currency)})",
                explanation = "At the break-even point, total contribution equals total fixed costs, yielding zero profit or loss. Every unit sold beyond BEP adds full unit contribution directly to profit."
            )
        )
    }

    fun calculateInvestmentAppraisal(
        initialOutlay: Double,
        annualCashInflow: Double,
        projectYears: Int,
        costOfCapitalPercent: Double,
        currency: String
    ): Result<CalculatorResult> {
        if (initialOutlay <= 0 || projectYears <= 0 || costOfCapitalPercent <= 0) {
            return Result.failure(IllegalArgumentException("Outlay, project years, and cost of capital must be > 0."))
        }
        val r = costOfCapitalPercent / 100.0
        var pvTotal = 0.0
        val pvSteps = mutableListOf<String>()
        for (t in 1..projectYears) {
            val df = 1.0 / (1.0 + r).pow(t)
            val pv = annualCashInflow * df
            pvTotal += pv
            if (t <= 5) {
                pvSteps.add("Year $t PV = ${fmt(annualCashInflow, currency)} × ${String.format(Locale.US, "%.4f", df)} = ${fmt(pv, currency)}")
            }
        }
        val npv = pvTotal - initialOutlay
        val paybackYears = if (annualCashInflow > 0) initialOutlay / annualCashInflow else 0.0
        val totalProfit = (annualCashInflow * projectYears) - initialOutlay
        val avgAnnualProfit = totalProfit / projectYears
        val arr = (avgAnnualProfit / (initialOutlay / 2.0)) * 100.0

        return Result.success(
            CalculatorResult(
                title = "Investment Appraisal (NPV, Payback & ARR)",
                givenInformation = listOf(
                    "Initial Outlay (Year 0) = ${fmt(initialOutlay, currency)}",
                    "Annual Cash Inflow = ${fmt(annualCashInflow, currency)} for $projectYears years",
                    "Cost of Capital (Discount Rate) = ${fmtNum(costOfCapitalPercent)}%"
                ),
                formula = "NPV = Σ[CF_t / (1 + r)^t] - Initial Outlay; Payback = Outlay / Annual Cash Inflow",
                substitution = "Total PV = ${fmt(pvTotal, currency)} - Outlay ${fmt(initialOutlay, currency)}",
                stepByStep = pvSteps + listOf(
                    "Total Present Value of Cash Flows = ${fmt(pvTotal, currency)}",
                    "Net Present Value (NPV) = ${fmt(npv, currency)} -> ${if (npv >= 0) "ACCEPT (positive NPV)" else "REJECT (negative NPV)"}",
                    "Payback Period = ${fmtNum(paybackYears)} years",
                    "ARR (on Average Investment) = ${fmtNum(arr)}%"
                ),
                finalAnswer = "NPV: ${fmt(npv, currency)} | Payback: ${fmtNum(paybackYears)} yrs",
                explanation = "NPV is the gold-standard appraisal method because it accounts for the time value of money and all project cash flows. A positive NPV increases shareholder wealth."
            )
        )
    }
}

export interface JournalRow {
  account: string
  debit: string
  credit: string
}

export interface CalculatorResult {
  title: string
  givenInformation: string[]
  formula: string
  substitution: string
  stepByStep: string[]
  finalAnswer: string
  explanation: string
  journalRows?: JournalRow[]
}

export type CalcOutcome = { ok: true; result: CalculatorResult } | { ok: false; error: string }

export interface CalcField {
  key: string
  label: string
  defaultValue: number
  isMoney?: boolean
}

export interface CalcMode {
  id: string
  title: string
  subtitle: string
  fields: CalcField[]
  toggle?: { key: string; label: string; options: [string, string] }
  compute: (v: Record<string, number>, currency: string, toggle: number) => CalcOutcome
}

const nf = new Intl.NumberFormat("en-US", { minimumFractionDigits: 2, maximumFractionDigits: 2 })
const num = (v: number) => nf.format(v)
const money = (v: number, c: string) => `${v < 0 ? "-" : ""}${c}${nf.format(Math.abs(v))}`
const fail = (error: string): CalcOutcome => ({ ok: false, error })
const ok = (result: CalculatorResult): CalcOutcome => ({ ok: true, result })

function depreciation(v: Record<string, number>, c: string, reducing: number): CalcOutcome {
  const { cost, residual, life, rate } = v
  if (cost <= 0) return fail("Asset cost must be greater than 0.")
  if (!reducing) {
    if (residual < 0 || residual >= cost) return fail("Residual value must be >= 0 and less than asset cost.")
    if (life <= 0) return fail("Useful life must be > 0 years.")
    const depreciable = cost - residual
    const annual = depreciable / life
    const nbv1 = cost - annual
    return ok({
      title: "Straight-Line Depreciation (IAS 16)",
      givenInformation: [
        `Cost of Asset = ${money(cost, c)}`,
        `Residual (Scrap) Value = ${money(residual, c)}`,
        `Useful Life = ${num(life)} years`,
      ],
      formula: "Annual Depreciation = (Cost − Residual Value) ÷ Useful Life",
      substitution: `(${money(cost, c)} − ${money(residual, c)}) ÷ ${num(life)}`,
      stepByStep: [
        `Depreciable Amount = ${money(cost, c)} − ${money(residual, c)} = ${money(depreciable, c)}`,
        `Annual Depreciation = ${money(depreciable, c)} ÷ ${num(life)} = ${money(annual, c)}`,
        `Year 1 Carrying Amount (NBV) = ${money(cost, c)} − ${money(annual, c)} = ${money(nbv1, c)}`,
      ],
      finalAnswer: `${money(annual, c)} per year (Year 1 NBV: ${money(nbv1, c)})`,
      explanation:
        "Under the straight-line method (IAS 16), the asset's depreciable amount is allocated evenly over each year of its useful life because economic benefits are consumed uniformly.",
      journalRows: [
        { account: "Depreciation Expense (P&L)", debit: money(annual, c), credit: "—" },
        { account: "Accumulated Depreciation (SFP)", debit: "—", credit: money(annual, c) },
      ],
    })
  }
  if (rate <= 0 || rate >= 100) return fail("Reducing balance rate must be between 0% and 100%.")
  const r = rate / 100
  const dep1 = cost * r
  const nbv1 = cost - dep1
  const dep2 = nbv1 * r
  const nbv2 = nbv1 - dep2
  return ok({
    title: "Reducing Balance Depreciation (IAS 16)",
    givenInformation: [`Cost of Asset = ${money(cost, c)}`, `Depreciation Rate = ${num(rate)}% p.a.`],
    formula: "Annual Depreciation = Carrying Amount (NBV) × Rate",
    substitution: `Year 1: ${money(cost, c)} × ${num(rate)}%`,
    stepByStep: [
      `Year 1 Depreciation = ${money(cost, c)} × ${r} = ${money(dep1, c)}`,
      `Year 1 NBV = ${money(cost, c)} − ${money(dep1, c)} = ${money(nbv1, c)}`,
      `Year 2 Depreciation = ${money(nbv1, c)} × ${r} = ${money(dep2, c)}`,
      `Year 2 NBV = ${money(nbv1, c)} − ${money(dep2, c)} = ${money(nbv2, c)}`,
    ],
    finalAnswer: `Year 1: ${money(dep1, c)} | Year 2: ${money(dep2, c)}`,
    explanation:
      "The reducing balance method charges higher depreciation in earlier years when the asset is most productive and repair costs are lower.",
    journalRows: [
      { account: "Depreciation Expense (Year 1)", debit: money(dep1, c), credit: "—" },
      { account: "Accumulated Depreciation", debit: "—", credit: money(dep1, c) },
    ],
  })
}

function incomeStatement(v: Record<string, number>, c: string): CalcOutcome {
  const { revenue, openingInventory, purchases, closingInventory, operatingExpenses, otherIncome } = v
  if ([revenue, openingInventory, purchases, closingInventory, operatingExpenses].some((x) => x < 0)) {
    return fail("Monetary inputs cannot be negative.")
  }
  const available = openingInventory + purchases
  const cos = available - closingInventory
  const gp = revenue - cos
  const np = gp + otherIncome - operatingExpenses
  const gpm = revenue > 0 ? (gp / revenue) * 100 : 0
  const npm = revenue > 0 ? (np / revenue) * 100 : 0
  return ok({
    title: "Income Statement & Profit Calculation",
    givenInformation: [
      `Sales Revenue = ${money(revenue, c)}`,
      `Opening Inventory = ${money(openingInventory, c)}`,
      `Purchases = ${money(purchases, c)}`,
      `Closing Inventory = ${money(closingInventory, c)}`,
      `Other Income = ${money(otherIncome, c)}`,
      `Operating Expenses = ${money(operatingExpenses, c)}`,
    ],
    formula:
      "Cost of Sales = Opening Inventory + Purchases − Closing Inventory; Gross Profit = Revenue − Cost of Sales; Net Profit = Gross Profit + Other Income − Operating Expenses",
    substitution: `COS = ${money(openingInventory, c)} + ${money(purchases, c)} − ${money(closingInventory, c)}`,
    stepByStep: [
      `Goods Available for Sale = ${money(openingInventory, c)} + ${money(purchases, c)} = ${money(available, c)}`,
      `Cost of Sales = ${money(available, c)} − ${money(closingInventory, c)} = ${money(cos, c)}`,
      `Gross Profit = ${money(revenue, c)} − ${money(cos, c)} = ${money(gp, c)} (Margin: ${num(gpm)}%)`,
      `Net Profit = ${money(gp, c)} + ${money(otherIncome, c)} − ${money(operatingExpenses, c)} = ${money(np, c)} (Margin: ${num(npm)}%)`,
    ],
    finalAnswer: `Gross Profit: ${money(gp, c)} | Net Profit: ${money(np, c)}`,
    explanation:
      "Under the matching/accrual concept, closing inventory is deducted from goods available for sale because unsold goods remain an asset at period-end rather than an expense.",
    journalRows: [
      { account: "Sales Revenue", debit: money(revenue, c), credit: "—" },
      { account: "Cost of Sales", debit: "—", credit: money(cos, c) },
      { account: "Operating Expenses", debit: "—", credit: money(operatingExpenses, c) },
      { account: "Net Profit to Capital / Retained Earnings", debit: "—", credit: money(np, c) },
    ],
  })
}

function ratios(v: Record<string, number>, c: string): CalcOutcome {
  const { currentAssets, inventory, currentLiabilities, netProfit, revenue, equity, totalDebt } = v
  if (currentLiabilities <= 0 || equity <= 0 || revenue <= 0) {
    return fail("Current liabilities, equity, and revenue must be greater than 0.")
  }
  const cr = currentAssets / currentLiabilities
  const qr = (currentAssets - inventory) / currentLiabilities
  const npm = (netProfit / revenue) * 100
  const roe = (netProfit / equity) * 100
  const gearing = (totalDebt / (totalDebt + equity)) * 100
  return ok({
    title: "Financial Ratio Analysis",
    givenInformation: [
      `Current Assets = ${money(currentAssets, c)}, Inventory = ${money(inventory, c)}`,
      `Current Liabilities = ${money(currentLiabilities, c)}`,
      `Revenue = ${money(revenue, c)}, Net Profit = ${money(netProfit, c)}`,
      `Shareholders' Equity = ${money(equity, c)}, Total Debt = ${money(totalDebt, c)}`,
    ],
    formula:
      "Current Ratio = CA ÷ CL; Quick Ratio = (CA − Inv) ÷ CL; Net Margin = NP ÷ Rev × 100; ROE = NP ÷ Equity × 100; Gearing = Debt ÷ (Debt + Equity) × 100",
    substitution: `CR = ${num(currentAssets)} ÷ ${num(currentLiabilities)}; QR = (${num(currentAssets)} − ${num(inventory)}) ÷ ${num(currentLiabilities)}`,
    stepByStep: [
      `Current Ratio = ${num(cr)} : 1`,
      `Quick (Acid-Test) Ratio = ${num(qr)} : 1`,
      `Net Profit Margin = ${num(npm)}%`,
      `Return on Equity (ROE) = ${num(roe)}%`,
      `Capital Gearing = ${num(gearing)}%`,
    ],
    finalAnswer: `Current: ${num(cr)}:1 | Quick: ${num(qr)}:1 | ROE: ${num(roe)}%`,
    explanation:
      "Liquidity ratios assess short-term solvency (the quick ratio excludes slower-moving inventory). Profitability and gearing measure shareholder return against financial leverage risk.",
  })
}

function balanceSheet(v: Record<string, number>, c: string): CalcOutcome {
  const { nonCurrentAssets, currentAssets, capital, netProfit, drawings, nonCurrentLiabilities, currentLiabilities } = v
  const totalAssets = nonCurrentAssets + currentAssets
  const closingEquity = capital + netProfit - drawings
  const totalLiab = nonCurrentLiabilities + currentLiabilities
  const eqLiab = closingEquity + totalLiab
  const diff = Math.abs(totalAssets - eqLiab)
  return ok({
    title: "Statement of Financial Position (IAS 1)",
    givenInformation: [
      `Non-Current Assets = ${money(nonCurrentAssets, c)}, Current Assets = ${money(currentAssets, c)}`,
      `Opening Capital = ${money(capital, c)}, Net Profit = ${money(netProfit, c)}, Drawings/Dividends = ${money(drawings, c)}`,
      `Non-Current Liabilities = ${money(nonCurrentLiabilities, c)}, Current Liabilities = ${money(currentLiabilities, c)}`,
    ],
    formula: "Accounting Equation: Total Assets = Closing Equity + Total Liabilities",
    substitution: `${money(totalAssets, c)} vs (${money(closingEquity, c)} + ${money(totalLiab, c)})`,
    stepByStep: [
      `Total Assets = ${money(nonCurrentAssets, c)} + ${money(currentAssets, c)} = ${money(totalAssets, c)}`,
      `Closing Equity = ${money(capital, c)} + ${money(netProfit, c)} − ${money(drawings, c)} = ${money(closingEquity, c)}`,
      `Total Liabilities = ${money(nonCurrentLiabilities, c)} + ${money(currentLiabilities, c)} = ${money(totalLiab, c)}`,
      `Equity + Liabilities = ${money(eqLiab, c)} (Variance: ${money(diff, c)})`,
    ],
    finalAnswer:
      diff < 0.01
        ? `Balanced at ${money(totalAssets, c)}`
        : `Assets: ${money(totalAssets, c)} | Eq + Liab: ${money(eqLiab, c)} (Diff: ${money(diff, c)})`,
    explanation:
      "The Statement of Financial Position reflects the accounting equation at the reporting date: resources controlled (Assets) equal claims by owners (Equity) and external creditors (Liabilities).",
  })
}

function costOfProduction(v: Record<string, number>, c: string): CalcOutcome {
  const { directMaterials, directLabour, directExpenses, factoryOverheads, openingWip, closingWip, units } = v
  const prime = directMaterials + directLabour + directExpenses
  const factory = prime + factoryOverheads
  const production = factory + openingWip - closingWip
  const unitCost = units > 0 ? production / units : 0
  return ok({
    title: "Manufacturing Cost of Production",
    givenInformation: [
      `Direct Materials = ${money(directMaterials, c)}, Direct Labour = ${money(directLabour, c)}, Direct Expenses = ${money(directExpenses, c)}`,
      `Factory Overheads = ${money(factoryOverheads, c)}`,
      `Opening WIP = ${money(openingWip, c)}, Closing WIP = ${money(closingWip, c)}`,
      `Units Produced = ${num(units)}`,
    ],
    formula: "Prime Cost = DM + DL + DE; Cost of Production = Prime Cost + Factory Overheads + Opening WIP − Closing WIP",
    substitution: `${money(prime, c)} + ${money(factoryOverheads, c)} + ${money(openingWip, c)} − ${money(closingWip, c)}`,
    stepByStep: [
      `Prime Cost = ${money(prime, c)}`,
      `Total Manufacturing Cost = ${money(prime, c)} + ${money(factoryOverheads, c)} = ${money(factory, c)}`,
      `Cost of Completed Goods = ${money(factory, c)} + ${money(openingWip, c)} − ${money(closingWip, c)} = ${money(production, c)}`,
      units > 0
        ? `Unit Production Cost = ${money(production, c)} ÷ ${num(units)} = ${money(unitCost, c)} per unit`
        : "Enter units > 0 for unit cost",
    ],
    finalAnswer: `Cost of Production: ${money(production, c)}${units > 0 ? ` (${money(unitCost, c)}/unit)` : ""}`,
    explanation:
      "Prime cost captures all traceable direct costs. Adding factory overheads and adjusting for unfinished work-in-progress gives the factory cost of finished goods.",
  })
}

function variances(v: Record<string, number>, c: string): CalcOutcome {
  const { stdQty, actualUnits, stdPrice, actualQty, actualPrice, stdHours, stdRate, actualHours, actualRate } = v
  const sq = stdQty * actualUnits
  const mpv = (stdPrice - actualPrice) * actualQty
  const muv = (sq - actualQty) * stdPrice
  const sh = stdHours * actualUnits
  const lrv = (stdRate - actualRate) * actualHours
  const lev = (sh - actualHours) * stdRate
  const tag = (x: number) => (x >= 0 ? `${money(x, c)} (F)` : `${money(Math.abs(x), c)} (A)`)
  return ok({
    title: "Standard Costing Variance Analysis",
    givenInformation: [
      `Actual Output = ${num(actualUnits)} units`,
      `Material Std: ${num(stdQty)}/unit @ ${money(stdPrice, c)}; Actual: ${num(actualQty)} @ ${money(actualPrice, c)}`,
      `Labour Std: ${num(stdHours)} hrs/unit @ ${money(stdRate, c)}; Actual: ${num(actualHours)} hrs @ ${money(actualRate, c)}`,
    ],
    formula: "MPV = (SP − AP) × AQ; MUV = (SQ − AQ) × SP; LRV = (SR − AR) × AH; LEV = (SH − AH) × SR",
    substitution: `SQ = ${num(sq)}, SH = ${num(sh)}`,
    stepByStep: [
      `Material Price Variance = (${num(stdPrice)} − ${num(actualPrice)}) × ${num(actualQty)} = ${tag(mpv)}`,
      `Material Usage Variance = (${num(sq)} − ${num(actualQty)}) × ${num(stdPrice)} = ${tag(muv)}`,
      `Total Material Variance = ${tag(mpv + muv)}`,
      `Labour Rate Variance = (${num(stdRate)} − ${num(actualRate)}) × ${num(actualHours)} = ${tag(lrv)}`,
      `Labour Efficiency Variance = (${num(sh)} − ${num(actualHours)}) × ${num(stdRate)} = ${tag(lev)}`,
      `Total Labour Variance = ${tag(lrv + lev)}`,
    ],
    finalAnswer: `Material: ${tag(mpv + muv)} | Labour: ${tag(lrv + lev)}`,
    explanation:
      "Favourable (F) variances mean actual costs were lower than standard flexed for actual output; Adverse (A) variances indicate overspending or inefficiency.",
  })
}

function marginalAbsorption(v: Record<string, number>, c: string): CalcOutcome {
  const { price, variableCost, fixedOverhead, budgetedUnits, produced, sold } = v
  if (budgetedUnits <= 0 || produced < 0 || sold < 0) {
    return fail("Budgeted units must be > 0 and production/sales cannot be negative.")
  }
  const oar = fixedOverhead / budgetedUnits
  const absUnit = variableCost + oar
  const closingUnits = produced - sold
  const revenue = price * sold
  const contribution = (price - variableCost) * sold
  const marginal = contribution - fixedOverhead
  const absCos = produced * absUnit - closingUnits * absUnit
  const overUnder = produced * oar - fixedOverhead
  const absorption = revenue - absCos + overUnder
  return ok({
    title: "Marginal vs Absorption Costing",
    givenInformation: [
      `Selling Price = ${money(price, c)}/unit, Variable Cost = ${money(variableCost, c)}/unit`,
      `Fixed Production Overhead = ${money(fixedOverhead, c)}, Budgeted Output = ${num(budgetedUnits)} units`,
      `Produced = ${num(produced)} units, Sold = ${num(sold)} units (Inventory change = ${num(closingUnits)} units)`,
    ],
    formula: "OAR = Fixed Overhead ÷ Budgeted Units; Profit Difference = Change in Inventory Units × OAR",
    substitution: `OAR = ${money(fixedOverhead, c)} ÷ ${num(budgetedUnits)} = ${money(oar, c)}/unit`,
    stepByStep: [
      `Fixed Overhead Absorption Rate (OAR) = ${money(oar, c)}/unit`,
      `Full Absorption Cost/unit = ${money(variableCost, c)} + ${money(oar, c)} = ${money(absUnit, c)}`,
      `Marginal Costing Profit = Contribution (${money(contribution, c)}) − Fixed OH (${money(fixedOverhead, c)}) = ${money(marginal, c)}`,
      `Over/(Under)-Absorption = ${money(overUnder, c)}`,
      `Absorption Costing Profit = ${money(absorption, c)}`,
      `Reconciliation Difference = ${num(closingUnits)} × ${money(oar, c)} = ${money(absorption - marginal, c)}`,
    ],
    finalAnswer: `Marginal: ${money(marginal, c)} | Absorption: ${money(absorption, c)}`,
    explanation:
      "When production exceeds sales, absorption costing defers part of fixed production overhead in closing inventory, yielding higher profit than marginal costing by (Inventory Change × OAR).",
  })
}

function breakEven(v: Record<string, number>, c: string): CalcOutcome {
  const { price, variableCost, fixedCosts, targetProfit, expectedUnits } = v
  const contribution = price - variableCost
  if (contribution <= 0) return fail("Selling price must exceed variable cost per unit for positive contribution.")
  const bepUnits = fixedCosts / contribution
  const bepRevenue = bepUnits * price
  const cs = (contribution / price) * 100
  const targetUnits = (fixedCosts + targetProfit) / contribution
  const mos = expectedUnits - bepUnits
  const mosPct = expectedUnits > 0 ? (mos / expectedUnits) * 100 : 0
  return ok({
    title: "CVP & Break-Even Analysis",
    givenInformation: [
      `Selling Price = ${money(price, c)}/unit, Variable Cost = ${money(variableCost, c)}/unit`,
      `Total Fixed Costs = ${money(fixedCosts, c)}, Target Profit = ${money(targetProfit, c)}`,
      `Expected Sales Volume = ${num(expectedUnits)} units`,
    ],
    formula: "BEP (Units) = Fixed Costs ÷ Contribution per Unit; BEP (Revenue) = BEP Units × Selling Price",
    substitution: `${money(fixedCosts, c)} ÷ (${money(price, c)} − ${money(variableCost, c)})`,
    stepByStep: [
      `Contribution per Unit = ${money(contribution, c)} (C/S Ratio = ${num(cs)}%)`,
      `Break-Even Point (Units) = ${num(bepUnits)} units`,
      `Break-Even Revenue = ${money(bepRevenue, c)}`,
      `Units for Target Profit (${money(targetProfit, c)}) = ${num(targetUnits)} units`,
      `Margin of Safety = ${num(mos)} units (${num(mosPct)}%)`,
    ],
    finalAnswer: `BEP: ${num(bepUnits)} units (${money(bepRevenue, c)})`,
    explanation:
      "At the break-even point, total contribution equals total fixed costs, yielding zero profit or loss. Every unit sold beyond BEP adds its full contribution directly to profit.",
  })
}

function investmentAppraisal(v: Record<string, number>, c: string): CalcOutcome {
  const { outlay, inflow, years: rawYears, costOfCapital } = v
  const years = Math.floor(rawYears)
  if (outlay <= 0 || years <= 0 || costOfCapital <= 0) {
    return fail("Outlay, project years, and cost of capital must be > 0.")
  }
  if (years > 50) return fail("Project life is limited to 50 years.")
  const r = costOfCapital / 100
  let pvTotal = 0
  const steps: string[] = []
  for (let t = 1; t <= years; t++) {
    const df = 1 / Math.pow(1 + r, t)
    const pv = inflow * df
    pvTotal += pv
    if (t <= 5) steps.push(`Year ${t} PV = ${money(inflow, c)} × ${df.toFixed(4)} = ${money(pv, c)}`)
  }
  const npv = pvTotal - outlay
  const payback = inflow > 0 ? outlay / inflow : 0
  const avgProfit = (inflow * years - outlay) / years
  const arr = (avgProfit / (outlay / 2)) * 100
  return ok({
    title: "Investment Appraisal (NPV, Payback & ARR)",
    givenInformation: [
      `Initial Outlay (Year 0) = ${money(outlay, c)}`,
      `Annual Cash Inflow = ${money(inflow, c)} for ${years} years`,
      `Cost of Capital (Discount Rate) = ${num(costOfCapital)}%`,
    ],
    formula: "NPV = Σ[CFₜ ÷ (1 + r)ᵗ] − Initial Outlay; Payback = Outlay ÷ Annual Cash Inflow",
    substitution: `Total PV = ${money(pvTotal, c)} − Outlay ${money(outlay, c)}`,
    stepByStep: [
      ...steps,
      `Total Present Value of Cash Flows = ${money(pvTotal, c)}`,
      `Net Present Value (NPV) = ${money(npv, c)} → ${npv >= 0 ? "ACCEPT (positive NPV)" : "REJECT (negative NPV)"}`,
      `Payback Period = ${num(payback)} years`,
      `ARR (on Average Investment) = ${num(arr)}%`,
    ],
    finalAnswer: `NPV: ${money(npv, c)} | Payback: ${num(payback)} yrs`,
    explanation:
      "NPV is the preferred appraisal method because it accounts for the time value of money and all project cash flows. A positive NPV increases shareholder wealth.",
  })
}

export function trialBalance(
  entries: { name: string; amount: number; isDebit: boolean }[],
  c: string,
): CalcOutcome {
  const valid = entries.filter((e) => e.name.trim() && Number.isFinite(e.amount))
  if (valid.length === 0) return fail("Add at least one ledger balance.")
  const dr = valid.filter((e) => e.isDebit).reduce((s, e) => s + e.amount, 0)
  const cr = valid.filter((e) => !e.isDebit).reduce((s, e) => s + e.amount, 0)
  const diff = Math.abs(dr - cr)
  const balanced = diff < 0.005
  const rows: JournalRow[] = valid.map((e) => ({
    account: e.name,
    debit: e.isDebit ? money(e.amount, c) : "—",
    credit: e.isDebit ? "—" : money(e.amount, c),
  }))
  if (!balanced) {
    rows.push({
      account: "Suspense Account (Balancing Figure)",
      debit: dr < cr ? money(diff, c) : "—",
      credit: cr < dr ? money(diff, c) : "—",
    })
  }
  return ok({
    title: "Trial Balance Verification",
    givenInformation: valid.map((e) => `${e.name}: ${money(e.amount, c)} (${e.isDebit ? "Dr" : "Cr"})`),
    formula: "Total Debit Balances = Total Credit Balances",
    substitution: `Dr ${money(dr, c)} vs Cr ${money(cr, c)}`,
    stepByStep: [
      `Sum of Debit Balances = ${money(dr, c)}`,
      `Sum of Credit Balances = ${money(cr, c)}`,
      balanced
        ? `Difference = ${money(0, c)} (Trial Balance agrees)`
        : `Imbalance = ${money(diff, c)} placed temporarily in Suspense Account (${dr < cr ? "Debit" : "Credit"} side)`,
    ],
    finalAnswer: balanced ? `Balanced at ${money(dr, c)}` : `Out of balance by ${money(diff, c)}`,
    explanation: balanced
      ? "Every debit entry had an equal and opposite credit entry. A balanced trial balance confirms arithmetic accuracy, though errors of omission, commission, or principle may still exist."
      : `Debits and credits do not match. Temporarily open a Suspense Account for ${money(diff, c)} while investigating single-sided entries or casting errors.`,
    journalRows: rows,
  })
}

export const CALC_MODES: CalcMode[] = [
  {
    id: "depreciation",
    title: "Depreciation",
    subtitle: "Straight-line & reducing balance",
    toggle: { key: "method", label: "Method", options: ["Straight-line", "Reducing balance"] },
    fields: [
      { key: "cost", label: "Cost of asset", defaultValue: 1000000, isMoney: true },
      { key: "residual", label: "Residual value", defaultValue: 100000, isMoney: true },
      { key: "life", label: "Useful life (years)", defaultValue: 5 },
      { key: "rate", label: "Reducing rate (%)", defaultValue: 20 },
    ],
    compute: depreciation,
  },
  {
    id: "income-statement",
    title: "Income Statement",
    subtitle: "Gross & net profit",
    fields: [
      { key: "revenue", label: "Sales revenue", defaultValue: 2500000, isMoney: true },
      { key: "openingInventory", label: "Opening inventory", defaultValue: 300000, isMoney: true },
      { key: "purchases", label: "Purchases", defaultValue: 1400000, isMoney: true },
      { key: "closingInventory", label: "Closing inventory", defaultValue: 250000, isMoney: true },
      { key: "otherIncome", label: "Other income", defaultValue: 50000, isMoney: true },
      { key: "operatingExpenses", label: "Operating expenses", defaultValue: 600000, isMoney: true },
    ],
    compute: incomeStatement,
  },
  {
    id: "ratios",
    title: "Accounting Ratios",
    subtitle: "Liquidity, profitability & gearing",
    fields: [
      { key: "currentAssets", label: "Current assets", defaultValue: 900000, isMoney: true },
      { key: "inventory", label: "Inventory", defaultValue: 300000, isMoney: true },
      { key: "currentLiabilities", label: "Current liabilities", defaultValue: 450000, isMoney: true },
      { key: "netProfit", label: "Net profit", defaultValue: 400000, isMoney: true },
      { key: "revenue", label: "Revenue", defaultValue: 2500000, isMoney: true },
      { key: "equity", label: "Shareholders' equity", defaultValue: 2000000, isMoney: true },
      { key: "totalDebt", label: "Total debt", defaultValue: 800000, isMoney: true },
    ],
    compute: ratios,
  },
  {
    id: "balance-sheet",
    title: "Financial Position",
    subtitle: "Assets = Equity + Liabilities",
    fields: [
      { key: "nonCurrentAssets", label: "Non-current assets", defaultValue: 1800000, isMoney: true },
      { key: "currentAssets", label: "Current assets", defaultValue: 700000, isMoney: true },
      { key: "capital", label: "Opening capital", defaultValue: 1500000, isMoney: true },
      { key: "netProfit", label: "Net profit", defaultValue: 400000, isMoney: true },
      { key: "drawings", label: "Drawings / dividends", defaultValue: 150000, isMoney: true },
      { key: "nonCurrentLiabilities", label: "Non-current liabilities", defaultValue: 500000, isMoney: true },
      { key: "currentLiabilities", label: "Current liabilities", defaultValue: 250000, isMoney: true },
    ],
    compute: balanceSheet,
  },
  {
    id: "cost-of-production",
    title: "Cost of Production",
    subtitle: "Prime & manufacturing cost",
    fields: [
      { key: "directMaterials", label: "Direct materials", defaultValue: 450000, isMoney: true },
      { key: "directLabour", label: "Direct labour", defaultValue: 300000, isMoney: true },
      { key: "directExpenses", label: "Direct expenses", defaultValue: 50000, isMoney: true },
      { key: "factoryOverheads", label: "Factory overheads", defaultValue: 200000, isMoney: true },
      { key: "openingWip", label: "Opening WIP", defaultValue: 40000, isMoney: true },
      { key: "closingWip", label: "Closing WIP", defaultValue: 60000, isMoney: true },
      { key: "units", label: "Units produced", defaultValue: 10000 },
    ],
    compute: costOfProduction,
  },
  {
    id: "variances",
    title: "Standard Variances",
    subtitle: "Material & labour",
    fields: [
      { key: "actualUnits", label: "Actual output (units)", defaultValue: 1000 },
      { key: "stdQty", label: "Std material qty / unit", defaultValue: 4 },
      { key: "stdPrice", label: "Std material price", defaultValue: 250, isMoney: true },
      { key: "actualQty", label: "Actual material qty", defaultValue: 4200 },
      { key: "actualPrice", label: "Actual material price", defaultValue: 240, isMoney: true },
      { key: "stdHours", label: "Std hours / unit", defaultValue: 2 },
      { key: "stdRate", label: "Std wage rate", defaultValue: 500, isMoney: true },
      { key: "actualHours", label: "Actual hours worked", defaultValue: 1900 },
      { key: "actualRate", label: "Actual wage rate", defaultValue: 520, isMoney: true },
    ],
    compute: variances,
  },
  {
    id: "marginal-absorption",
    title: "Marginal vs Absorption",
    subtitle: "Profit reconciliation",
    fields: [
      { key: "price", label: "Selling price / unit", defaultValue: 1500, isMoney: true },
      { key: "variableCost", label: "Variable cost / unit", defaultValue: 800, isMoney: true },
      { key: "fixedOverhead", label: "Fixed production overhead", defaultValue: 2000000, isMoney: true },
      { key: "budgetedUnits", label: "Budgeted output (units)", defaultValue: 10000 },
      { key: "produced", label: "Units produced", defaultValue: 10000 },
      { key: "sold", label: "Units sold", defaultValue: 8000 },
    ],
    compute: marginalAbsorption,
  },
  {
    id: "break-even",
    title: "Break-Even Point",
    subtitle: "BEP, target profit & safety margin",
    fields: [
      { key: "price", label: "Selling price / unit", defaultValue: 2000, isMoney: true },
      { key: "variableCost", label: "Variable cost / unit", defaultValue: 1200, isMoney: true },
      { key: "fixedCosts", label: "Total fixed costs", defaultValue: 4000000, isMoney: true },
      { key: "targetProfit", label: "Target profit", defaultValue: 1000000, isMoney: true },
      { key: "expectedUnits", label: "Expected sales (units)", defaultValue: 7500 },
    ],
    compute: breakEven,
  },
  {
    id: "investment-appraisal",
    title: "Investment Appraisal",
    subtitle: "NPV, payback & ARR",
    fields: [
      { key: "outlay", label: "Initial outlay", defaultValue: 5000000, isMoney: true },
      { key: "inflow", label: "Annual cash inflow", defaultValue: 1500000, isMoney: true },
      { key: "years", label: "Project life (years)", defaultValue: 5 },
      { key: "costOfCapital", label: "Cost of capital (%)", defaultValue: 10 },
    ],
    compute: investmentAppraisal,
  },
]

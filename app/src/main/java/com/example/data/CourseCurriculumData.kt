package com.example.data

import com.example.model.ExamQuestion
import com.example.model.LessonTopic
import com.example.model.SubjectCategory

object CourseCurriculumData {

    private fun topic(
        id: String,
        cat: SubjectCategory,
        title: String,
        level: String,
        mins: Int,
        summary: String,
        concepts: List<String>,
        exampleTitle: String,
        exampleBody: String,
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) = LessonTopic(
        id = id,
        category = cat,
        title = title,
        levelHint = level,
        estimatedMinutes = mins,
        summary = summary,
        coreConcepts = concepts,
        workedExampleTitle = exampleTitle,
        workedExampleBody = exampleBody,
        practiceQuestion = question,
        practiceOptions = options,
        correctOptionIndex = correctIndex,
        practiceExplanation = explanation
    )

    val allLessons: List<LessonTopic> = listOf(
        // ================= FINANCIAL ACCOUNTING (14) =================
        topic(
            "fa_intro", SubjectCategory.FINANCIAL_ACCOUNTING, "Introduction to Accounting", "Foundation / SS1", 15,
            "Purpose of accounting, users of financial information, and the fundamental accounting equation.",
            listOf(
                "Accounting is the systematic recording, classifying, summarizing, and interpreting of financial transactions.",
                "Accounting Equation: Assets = Liabilities + Owner's Equity.",
                "Internal users (management, employees) vs External users (investors, lenders, FIRS/tax authorities, suppliers)."
            ),
            "Accounting Equation Effect",
            "Owner invests ₦500,000 cash into business and buys equipment for ₦150,000 cash.\n• Cash +₦500,000, Capital +₦500,000 -> Assets ₦500,000 = Equity ₦500,000.\n• Equipment +₦150,000, Cash -₦150,000 -> Total Assets remain ₦500,000.",
            "Which equation correctly expresses the accounting equation?",
            listOf("Assets + Liabilities = Equity", "Assets = Liabilities + Equity", "Liabilities = Assets + Equity", "Equity = Assets + Liabilities"),
            1,
            "Resources owned or controlled by the entity (Assets) are financed either by creditors (Liabilities) or by owners (Equity)."
        ),
        topic(
            "fa_concepts", SubjectCategory.FINANCIAL_ACCOUNTING, "Accounting Concepts and Principles", "Foundation / 100L", 20,
            "Accrual, going concern, consistency, prudence, materiality, and business entity conventions.",
            listOf(
                "Business Entity: Owner's personal finances are kept strictly separate from the business.",
                "Accrual Concept: Revenues and expenses are recognized when earned or incurred, not merely when cash moves.",
                "Prudence: Do not overstate assets/income or understate liabilities/expenses.",
                "Going Concern: Financial statements assume the entity continues operating for the foreseeable future."
            ),
            "Applying Accrual vs Cash",
            "Rent of ₦120,000 is paid for 12 months on Oct 1 (year-end Dec 31).\nOnly 3 months (Oct–Dec = ₦30,000) is expensed this year; 9 months (₦90,000) is a Prepayment (Current Asset).",
            "Keeping the owner's personal car repairs out of the company's ledger applies which concept?",
            listOf("Prudence", "Materiality", "Business Entity", "Consistency"),
            2,
            "The Business Entity concept treats the business as a distinct accounting unit separate from its proprietor."
        ),
        topic(
            "fa_double_entry", SubjectCategory.FINANCIAL_ACCOUNTING, "Double Entry System", "SS1 / 100L", 25,
            "Debit and Credit rules (DEAD CLIC) for every transaction across real, personal, and nominal accounts.",
            listOf(
                "Every transaction has two equal and opposite effects: at least one Debit (Dr) and one Credit (Cr).",
                "DEAD: Debit increases Expenses, Assets, and Drawings.",
                "CLIC: Credit increases Liabilities, Income, and Capital."
            ),
            "Recording Credit Sales & Cash Purchase",
            "Sold goods on credit to Musa for ₦85,000:\n  Dr Trade Receivables (Musa) ₦85,000 | Cr Sales Revenue ₦85,000.\nPaid electricity bill ₦12,000 by bank transfer:\n  Dr Electricity Expense ₦12,000 | Cr Bank ₦12,000.",
            "When a business buys inventory on credit from a supplier, which entry is correct?",
            listOf("Dr Payables, Cr Purchases", "Dr Purchases, Cr Trade Payables", "Dr Cash, Cr Purchases", "Dr Inventory, Cr Sales"),
            1,
            "Purchases (expense/inventory inflow) are debited, and Trade Payables (liability increase) are credited."
        ),
        topic(
            "fa_books_original", SubjectCategory.FINANCIAL_ACCOUNTING, "Books of Original Entry", "SS1 / ND1", 20,
            "Sales Day Book, Purchases Day Book, Returns Journals, Cash Book (2- and 3-column), and Petty Cash.",
            listOf(
                "Credit sales go to the Sales Day Book; credit purchases go to the Purchases Day Book.",
                "Cash & bank receipts/payments and cash discounts are recorded in the 3-column Cash Book.",
                "Imprest system restores petty cash back to a fixed float at period-end."
            ),
            "3-Column Cash Book Discount Rule",
            "Customer settles ₦50,000 invoice less 5% cash discount (₦2,500) by cheque.\nCash Book Debit side: Bank = ₦47,500 | Discount Allowed = ₦2,500.",
            "Where are credit sales of inventory first recorded?",
            listOf("Cash Book", "General Journal", "Sales Day Book", "Purchases Ledger"),
            2,
            "Routine credit sales of goods are first listed in the Sales Day Book (Sales Journal) before posting to ledgers."
        ),
        topic(
            "fa_trial_balance", SubjectCategory.FINANCIAL_ACCOUNTING, "Trial Balance", "SS2 / 100L", 20,
            "Extracting ledger balances, checking Dr = Cr, and identifying errors disclosed or not disclosed.",
            listOf(
                "Debit balances: Assets, Expenses, Drawings, Sales Returns.",
                "Credit balances: Liabilities, Capital, Revenue, Purchases Returns, Provisions.",
                "Errors NOT disclosed by Trial Balance: Omission, Commission, Principle, Original Entry, Reversal, Compensating."
            ),
            "Error of Principle Example",
            "Repairs to motor van (₦40,000) debited to Motor Van Account instead of Repairs Expense.\nTrial Balance still agrees, but profit is overstated and non-current assets are overstated.",
            "Which error will cause a Trial Balance to disagree?",
            listOf("Error of complete omission", "Error of principle", "Single-sided posting to Cash only", "Compensating error"),
            2,
            "Posting only one side of a transaction breaks the equality of debits and credits, causing the Trial Balance to disagree."
        ),
        topic(
            "fa_bank_recon", SubjectCategory.FINANCIAL_ACCOUNTING, "Bank Reconciliation", "SS2 / ICAN Foundation", 25,
            "Updating the Cash Book and reconciling timing differences (unpresented cheques & uncredited lodgements).",
            listOf(
                "Step 1: Update Cash Book for items on Bank Statement not yet in Cash Book (bank charges, standing orders, direct credits, dishonoured cheques).",
                "Step 2: Reconcile Adjusted Cash Book balance to Bank Statement balance using Unpresented Cheques (+) and Uncredited Deposits (-)."
            ),
            "Reconciliation Working",
            "Adjusted Cash Book (Dr) = ₦240,000.\nAdd Unpresented Cheques = +₦35,000.\nLess Uncredited Lodgements = -₦20,000.\nBalance per Bank Statement = ₦255,000.",
            "Which item appears in the Bank Reconciliation Statement rather than an adjustment to the Cash Book?",
            listOf("Bank service charges", "Dishonoured customer cheque", "Unpresented cheques", "Direct credit from customer"),
            2,
            "Unpresented cheques are already recorded in the Cash Book and represent a timing difference awaiting clearing by the bank."
        ),
        topic(
            "fa_control_accounts", SubjectCategory.FINANCIAL_ACCOUNTING, "Control Accounts", "SS2 / 200L", 20,
            "Sales Ledger Control Account (Receivables) and Purchases Ledger Control Account (Payables) reconciliation.",
            listOf(
                "Receivables Control: Opening Dr + Credit Sales + Dishonoured Cheques - Cash Received - Discount Allowed - Irrecoverable Debts - Contra = Closing Dr.",
                "Contra entries (set-offs) reduce both Receivables Control (Cr) and Payables Control (Dr)."
            ),
            "Receivables Control Balance",
            "Opening ₦100k + Credit Sales ₦400k - Receipts ₦320k - Returns Inwards ₦15k - Contra ₦10k = Closing Receivables ₦155k.",
            "On which side of the Sales Ledger Control Account does 'Discount Allowed' appear?",
            listOf("Debit side", "Credit side", "Not included", "Trial Balance only"),
            1,
            "Discount Allowed reduces the amount owed by credit customers, so it is credited in the Sales Ledger Control Account."
        ),
        topic(
            "fa_depreciation", SubjectCategory.FINANCIAL_ACCOUNTING, "Depreciation (IAS 16)", "SS2 / 200L / ICAN", 25,
            "Systematic allocation of depreciable amount: Straight-line, Reducing balance, and asset disposal entries.",
            listOf(
                "Depreciable Amount = Cost - Residual Value.",
                "Disposal Gain/Loss = Proceeds - Carrying Amount (Cost - Accumulated Depreciation).",
                "Land normally has an unlimited useful life and is not depreciated."
            ),
            "Asset Disposal Working",
            "Machine cost ₦600,000, Accumulated Dep ₦380,000 -> Carrying Amount = ₦220,000.\nSold for ₦250,000 -> Gain on Disposal = ₦30,000 (Cr P&L).",
            "A van costs ₦400,000 with ₦40,000 residual value and 4-year life. What is annual straight-line depreciation?",
            listOf("₦100,000", "₦90,000", "₦110,000", "₦80,000"),
            1,
            "(₦400,000 - ₦40,000) / 4 = ₦360,000 / 4 = ₦90,000 per year."
        ),
        topic(
            "fa_adjustments", SubjectCategory.FINANCIAL_ACCOUNTING, "Adjusting Entries", "SS2 / 200L", 25,
            "Year-end accruals, prepayments, irrecoverable debts, and allowance for doubtful receivables.",
            listOf(
                "Accrued Expense: Dr Expense, Cr Accrued Expense (Current Liability).",
                "Prepaid Expense: Dr Prepayment (Current Asset), Cr Expense.",
                "Increase in Allowance for Receivables: Dr Irrecoverable Debt Expense, Cr Allowance."
            ),
            "Allowance Adjustment",
            "Trade Receivables = ₦200,000; required allowance 5% = ₦10,000.\nExisting allowance = ₦7,000 -> Charge ₦3,000 increase to Profit or Loss.",
            "Wages owing at year-end of ₦25,000 are recorded as:",
            listOf("Dr Wages Expense, Cr Accrued Wages", "Dr Accrued Wages, Cr Wages Expense", "Dr Prepayment, Cr Bank", "No entry until paid"),
            0,
            "Under the accrual concept, unpaid expenses incurred in the period must be expensed (Dr) and recognized as a liability (Cr)."
        ),
        topic(
            "fa_fin_statements", SubjectCategory.FINANCIAL_ACCOUNTING, "Financial Statements (IAS 1)", "SS3 / 200L / ICAN", 30,
            "Preparing the Statement of Profit or Loss and Statement of Financial Position for sole traders and companies.",
            listOf(
                "Statement of Profit or Loss reports performance over a period (Revenue - Cost of Sales = Gross Profit -> Net Profit).",
                "Statement of Financial Position reports financial position at a point in time (Non-Current + Current Assets = Equity + Liabilities)."
            ),
            "Cost of Sales & Gross Profit",
            "Revenue ₦1,200k; Opening Inv ₦100k + Purchases ₦700k + Carriage Inwards ₦20k - Closing Inv ₦140k = Cost of Sales ₦680k -> Gross Profit = ₦520k.",
            "Carriage inwards is included in:",
            listOf("Operating expenses", "Cost of sales", "Other income", "Current liabilities"),
            1,
            "Carriage inwards is a cost directly incurred to bring inventory to its present location and condition, so it adds to Purchases in Cost of Sales."
        ),
        topic(
            "fa_partnership", SubjectCategory.FINANCIAL_ACCOUNTING, "Partnership Accounts", "SS3 / 200L", 25,
            "Appropriation account, interest on capital/drawings, partner salaries, goodwill, and admission/retirement.",
            listOf(
                "Appropriation: Net Profit + Interest on Drawings - Partner Salaries - Interest on Capital = Residual Profit shared in PSR.",
                "Fixed Capital vs Fluctuating Current Account keeps initial capital distinct from ongoing profit shares and drawings."
            ),
            "Profit Sharing Example",
            "Net Profit ₦900k; Salary to Ada ₦180k; Interest on Capital ₦120k -> Residual = ₦600k.\nShared 2:1 -> Ada gets ₦400k + ₦180k + IoC; Bola gets ₦200k + IoC.",
            "In a partnership Appropriation Account, Interest on Drawings is:",
            listOf("Deducted from Net Profit", "Added to Net Profit", "Shown in Trading Account", "Ignored in appropriation"),
            1,
            "Interest charged on partners' drawings increases the total profit pool available for appropriation among partners."
        ),
        topic(
            "fa_company", SubjectCategory.FINANCIAL_ACCOUNTING, "Company Accounts", "200L / ICAN Skills", 30,
            "Share capital, share premium, retained earnings, dividends, bonus & rights issues, and IAS 1 presentation.",
            listOf(
                "Issuing shares above par creates Share Capital (nominal value) and Share Premium (excess).",
                "Dividends are distributions from Retained Earnings, shown in Statement of Changes in Equity—not an expense in P&L."
            ),
            "Share Issue Entry",
            "Issued 100,000 ordinary shares of ₦1.00 par at ₦1.60 cash:\nDr Bank ₦160,000 | Cr Share Capital ₦100,000 | Cr Share Premium ₦60,000.",
            "Where are ordinary dividends paid during the year presented under IAS 1?",
            listOf("As an operating expense in P&L", "In Statement of Changes in Equity", "Under Non-Current Assets", "In Cost of Sales"),
            1,
            "Dividends are equity distributions to owners and appear in the Statement of Changes in Equity."
        ),
        topic(
            "fa_manufacturing", SubjectCategory.FINANCIAL_ACCOUNTING, "Manufacturing Accounts", "SS3 / 200L", 25,
            "Direct materials consumed, prime cost, factory overheads, work-in-progress, and cost of production.",
            listOf(
                "Raw Materials Consumed = Opening RM + Purchases RM + Carriage Inwards - Closing RM.",
                "Prime Cost = Direct Materials Consumed + Direct Labour + Direct Expenses.",
                "Production Cost = Prime Cost + Factory Overheads + Opening WIP - Closing WIP."
            ),
            "Prime Cost Calculation",
            "RM Consumed ₦350k + Direct Wages ₦200k + Royalties (Direct) ₦30k = Prime Cost ₦580k.",
            "Factory supervisor salary belongs to:",
            listOf("Prime cost", "Factory overheads", "Selling expenses", "Administration expenses"),
            1,
            "Indirect factory labour such as supervision cannot be traced directly to units and is classified as a factory overhead."
        ),
        topic(
            "fa_incomplete", SubjectCategory.FINANCIAL_ACCOUNTING, "Incomplete Records", "SS3 / 200L", 25,
            "Statement of Affairs (Net Worth method), reconstructing credit sales/purchases via control accounts, and mark-up vs margin.",
            listOf(
                "Profit = Closing Capital - Opening Capital + Drawings - Capital Introduced.",
                "Mark-up = GP / Cost; Margin = GP / Sales. Convert: 25% mark-up = 20% margin."
            ),
            "Mark-Up to Margin",
            "Sales = ₦500,000 with 25% mark-up on cost.\nMargin = 25 / (100 + 25) = 20% -> Gross Profit = ₦100,000; Cost of Sales = ₦400,000.",
            "If goods are sold at a 25% mark-up on cost, what is the gross profit margin on sales?",
            listOf("25%", "20%", "33.3%", "15%"),
            1,
            "A 25% mark-up (1/4 of cost) equals 1/(4+1) = 1/5 = 20% margin on selling price."
        ),

        // ================= COST & MANAGEMENT ACCOUNTING (12) =================
        topic(
            "cm_classification", SubjectCategory.COST_MANAGEMENT, "Cost Classification", "200L / ICAN", 20,
            "Direct vs indirect costs, fixed, variable, semi-variable (High-Low method), and functional classification.",
            listOf(
                "High-Low Method: Variable Cost/unit = (High Cost - Low Cost) / (High Activity - Low Activity).",
                "Fixed Cost = Total Cost - (Variable Cost/unit × Activity)."
            ),
            "High-Low Separation",
            "At 1,000 units cost = ₦50,000; at 1,800 units cost = ₦74,000.\nVC/unit = (74,000 - 50,000) / (1,800 - 1,000) = ₦30/unit. Fixed Cost = ₦50,000 - ₦30,000 = ₦20,000.",
            "Using the High-Low method, if cost is ₦35,000 at 500 units and ₦55,000 at 1,000 units, what is fixed cost?",
            listOf("₦15,000", "₦20,000", "₦10,000", "₦25,000"),
            0,
            "VC/unit = (55,000 - 35,000)/(1,000 - 500) = ₦40. Fixed cost = 35,000 - (40 × 500) = ₦15,000."
        ),
        topic(
            "cm_material", SubjectCategory.COST_MANAGEMENT, "Material Costing", "200L / ACCA MA", 25,
            "EOQ (Economic Order Quantity), inventory control levels, and FIFO / LIFO / Weighted Average valuation.",
            listOf(
                "EOQ = sqrt((2 × Demand × Ordering Cost) / Holding Cost per unit per year).",
                "Re-order Level = Maximum Usage × Maximum Lead Time."
            ),
            "EOQ Example",
            "Annual Demand = 10,000 units, Ordering Cost = ₦500, Holding Cost = ₦10/unit.\nEOQ = sqrt((2 × 10,000 × 500) / 10) = sqrt(1,000,000) = 1,000 units.",
            "In rising price inflation, which valuation method yields the highest closing inventory value?",
            listOf("LIFO", "FIFO", "Standard Cost", "Replacement Cost"),
            1,
            "FIFO issues oldest (cheapest) inventory first, leaving the most recent (highest-priced) units in closing inventory."
        ),
        topic(
            "cm_labour", SubjectCategory.COST_MANAGEMENT, "Labour Costing", "200L / ND2", 20,
            "Time-rate, piece-rate, Halsey & Rowan bonus schemes, overtime premium, and labour turnover.",
            listOf(
                "Halsey Bonus = 50% × Time Saved × Hourly Rate.",
                "Rowan Bonus = (Time Taken / Time Allowed) × Time Saved × Hourly Rate."
            ),
            "Halsey Bonus Calculation",
            "Time Allowed = 10 hrs, Time Taken = 8 hrs, Rate = ₦1,000/hr.\nTime Saved = 2 hrs -> Bonus = 50% × 2 × ₦1,000 = ₦1,000. Total Pay = ₦8,000 + ₦1,000 = ₦9,000.",
            "General overtime premium (not requested by a specific customer) is treated as:",
            listOf("Direct labour", "Production overhead", "Prime cost", "Selling cost"),
            1,
            "General overtime premium caused by overall capacity pressure is charged to production overheads."
        ),
        topic(
            "cm_overhead", SubjectCategory.COST_MANAGEMENT, "Overhead Allocation", "200L / ICAN", 25,
            "Allocation, apportionment, reapportionment of service centres, and Overhead Absorption Rate (OAR).",
            listOf(
                "OAR = Budgeted Production Overhead / Budgeted Activity Base (Machine hrs, Labour hrs, or Units).",
                "Over/Under-Absorption = Absorbed Overhead - Actual Overhead Incurred."
            ),
            "OAR & Under-Absorption",
            "Budgeted OH = ₦400,000; Budgeted Machine Hrs = 20,000 -> OAR = ₦20/hr.\nActual hrs = 19,000 -> Absorbed = ₦380,000. If Actual OH = ₦395,000 -> Under-absorbed by ₦15,000.",
            "If absorbed overheads are ₦180,000 and actual overheads are ₦168,000, overheads are:",
            listOf("Under-absorbed by ₦12,000", "Over-absorbed by ₦12,000", "Balanced", "Charged to prime cost"),
            1,
            "More overhead was charged to production (₦180k) than actually incurred (₦168k), creating ₦12,000 over-absorption."
        ),
        topic(
            "cm_job", SubjectCategory.COST_MANAGEMENT, "Job Costing", "200L / HND", 20,
            "Specific order costing for unique jobs, job cost cards, and batch costing.",
            listOf(
                "Each job is assigned a unique job number collecting direct materials, direct labour, and absorbed overheads.",
                "Batch Cost per Unit = Total Batch Cost / Number of Units in Batch."
            ),
            "Job Quotation Pricing",
            "Direct Mat ₦40k + Direct Lab ₦25k + Absorbed OH ₦15k = Total Cost ₦80k.\nWith 20% mark-up -> Quote Price = ₦96,000.",
            "Job costing is most suitable for:",
            listOf("Oil refining", "Custom printing or bespoke furniture", "Cement manufacturing", "Electricity generation"),
            1,
            "Job costing applies where work is undertaken to specific customer orders with distinct specifications."
        ),
        topic(
            "cm_process", SubjectCategory.COST_MANAGEMENT, "Process Costing", "300L / ICAN", 30,
            "Normal loss, abnormal loss/gain, scrap value, and equivalent units (FIFO & Weighted Average).",
            listOf(
                "Cost per Unit = (Total Input Cost - Scrap Value of Normal Loss) / Expected Output Units.",
                "Abnormal Loss = Expected Output - Actual Output (valued at full cost per good unit)."
            ),
            "Process Cost per Unit",
            "Input 1,000 kg costing ₦95,000; Normal loss 10% (100 kg) sold at ₦50/kg (₦5,000).\nCost/unit = (95,000 - 5,000) / 900 = ₦100/kg.",
            "How is normal loss scrap value treated in a Process Account?",
            listOf("Debited as extra cost", "Credited to reduce process cost", "Ignored completely", "Written off to sales"),
            1,
            "Expected scrap proceeds from normal loss reduce the net cost borne by good units produced."
        ),
        topic(
            "cm_marginal", SubjectCategory.COST_MANAGEMENT, "Marginal Costing", "200L / ACCA", 20,
            "Contribution margin, period cost treatment of fixed production overheads, and CVP decision insights.",
            listOf(
                "Contribution = Sales - Variable Costs.",
                "Inventory is valued strictly at variable production cost."
            ),
            "Contribution Statement",
            "Sales ₦200k - Variable Cost ₦120k = Contribution ₦80k - Fixed Costs ₦50k = Profit ₦30k.",
            "Under marginal costing, fixed production overheads are:",
            listOf("Included in closing inventory", "Written off in full as a period cost", "Excluded from P&L", "Capitalized as assets"),
            1,
            "Marginal costing treats all fixed production overheads as period expenses in the period incurred."
        ),
        topic(
            "cm_absorption", SubjectCategory.COST_MANAGEMENT, "Absorption Costing", "200L / ACCA", 25,
            "Full production cost valuation and profit reconciliation with marginal costing.",
            listOf(
                "Inventory includes both variable production cost and absorbed fixed production overhead.",
                "Profit Diff = (Closing Inventory - Opening Inventory in units) × Fixed OAR."
            ),
            "Profit Reconciliation",
            "Production 1,200 units, Sales 1,000 units, Fixed OAR ₦10/unit.\nInventory rose by 200 units -> Absorption Profit exceeds Marginal Profit by 200 × ₦10 = ₦2,000.",
            "When sales exceed production in a period, which method reports higher profit?",
            listOf("Absorption costing", "Marginal costing", "Both identical", "Cannot be determined"),
            1,
            "When inventory falls (sales > production), absorption costing releases prior-period fixed overheads into cost of sales, making marginal profit higher."
        ),
        topic(
            "cm_budgeting", SubjectCategory.COST_MANAGEMENT, "Budgeting", "300L / ICAN", 25,
            "Functional budgets, cash budgets, flexible budgets, and zero-based budgeting (ZBB).",
            listOf(
                "Production Budget (units) = Budgeted Sales + Closing Inventory - Opening Inventory.",
                "Cash Budget includes only actual cash inflows/outflows (excludes depreciation)."
            ),
            "Production Units Budget",
            "Sales 5,000 units, Opening Inv 600, Desired Closing Inv 800 -> Production = 5,000 + 800 - 600 = 5,200 units.",
            "Which item is excluded when preparing a Cash Budget?",
            listOf("Cash sales receipts", "Supplier payments", "Depreciation charge", "Loan interest paid"),
            2,
            "Depreciation is a non-cash accounting allocation and never involves a cash outflow."
        ),
        topic(
            "cm_standard", SubjectCategory.COST_MANAGEMENT, "Standard Costing", "300L / ACCA", 20,
            "Ideal, attainable, current, and basic standards; building a standard cost card.",
            listOf(
                "Attainable standards assume efficient operation with normal allowances for rest and waste, motivating staff.",
                "Flexed budget adjusts original standard cost to actual output volume for fair variance analysis."
            ),
            "Standard Cost Card",
            "Material 2kg @ ₦500 = ₦1,000 + Labour 1.5 hrs @ ₦800 = ₦1,200 + Overhead 1.5 hrs @ ₦400 = ₦600 -> Total Standard Cost = ₦2,800/unit.",
            "Which standard type is generally considered best for employee motivation?",
            listOf("Ideal standard", "Attainable standard", "Basic standard", "Historic standard"),
            1,
            "Attainable standards are challenging yet realistic, avoiding the demotivation of impossible ideal targets."
        ),
        topic(
            "cm_variance", SubjectCategory.COST_MANAGEMENT, "Variance Analysis", "300L / ICAN", 30,
            "Material price/usage, labour rate/efficiency, overhead expenditure/volume, and sales price/volume variances.",
            listOf(
                "Material Price Variance = (SP - AP) × Actual Qty Purchased.",
                "Material Usage Variance = (Std Qty for Actual Output - Actual Qty Used) × SP."
            ),
            "Material Variance Example",
            "Std 3kg/unit @ ₦100. Actual 100 units used 320kg costing ₦30,400 (AP = ₦95).\nPrice Var = (100 - 95) × 320 = ₦1,600 (F). Usage Var = (300 - 320) × 100 = ₦2,000 (A).",
            "A favourable material price variance paired with an adverse usage variance often indicates:",
            listOf("Buying higher-grade material", "Buying cheaper lower-quality material causing higher waste", "Wage rate reduction", "Lower machine hours"),
            1,
            "Purchasing cheaper, inferior materials creates a favourable price variance but leads to greater wastage during production."
        ),
        topic(
            "cm_decision", SubjectCategory.COST_MANAGEMENT, "Decision Making", "300L / ACCA PM", 25,
            "Relevant costing (incremental future cash flows), limiting factor analysis, and make-or-buy decisions.",
            listOf(
                "Sunk costs and committed fixed costs are irrelevant to short-term decisions.",
                "Limiting Factor ranking: Rank products by Contribution per Unit of Scarce Resource."
            ),
            "Limiting Factor Ranking",
            "Product A: Contribution ₦400, takes 2 labour hrs -> ₦200/hr.\nProduct B: Contribution ₦450, takes 3 labour hrs -> ₦150/hr.\nPrioritize Product A first!",
            "Which cost is relevant when evaluating a special one-off customer order?",
            listOf("Historical R&D spent last year", "Apportioned head office rent", "Incremental direct material needed for the order", "Book value of existing machine"),
            2,
            "Only future, incremental cash flows caused directly by the decision are relevant."
        ),

        // ================= AUDITING & ASSURANCE (7) =================
        topic(
            "au_intro", SubjectCategory.AUDITING, "Introduction to Auditing", "200L / ICAN", 20,
            "True and fair view, reasonable vs limited assurance, statutory vs internal audit, and stewardship.",
            listOf(
                "External audit provides reasonable assurance (not absolute certainty) that financial statements are free from material misstatement.",
                "Internal audit is appointed by management to evaluate controls and governance; external audit is appointed by shareholders."
            ),
            "Expectation Gap",
            "Many users wrongly believe auditors guarantee zero fraud exists. Auditors test samples on a risk basis to give reasonable assurance on material misstatements.",
            "External auditors are primarily appointed by and report to:",
            listOf("The Managing Director", "The Shareholders", "The Chief Accountant", "The Tax Authority"),
            1,
            "Under statutory company law, external auditors are appointed by shareholders to report independently on management's financial statements."
        ),
        topic(
            "au_control", SubjectCategory.AUDITING, "Internal Control", "300L / ACCA AA", 25,
            "COSO components (CRIME), segregation of duties, authorization, physical safeguards, and control limitations.",
            listOf(
                "Segregation of duties separates authorization, custody of assets, and recording.",
                "Inherent limitations: collusion, management override, human error, and cost-benefit constraints."
            ),
            "Payroll Control Weakness",
            "If the same clerk creates employee records, approves overtime, and distributes cash wages, fictitious 'ghost workers' could go undetected.",
            "Separating invoice approval from cheque signing is an example of:",
            listOf("Audit risk", "Segregation of duties", "Substantive testing", "Analytical procedure"),
            1,
            "Segregation of duties ensures no single individual controls all phases of a transaction."
        ),
        topic(
            "au_planning", SubjectCategory.AUDITING, "Audit Planning (ISA 300)", "300L / ICAN", 20,
            "Overall audit strategy, audit plan, materiality thresholds, and understanding the entity (ISA 315).",
            listOf(
                "Materiality benchmarks typically use 5% of Profit Before Tax or 0.5–1% of Revenue/Total Assets.",
                "Performance materiality is set lower than overall materiality to reduce aggregation risk."
            ),
            "Setting Materiality",
            "Company PBT = ₦40,000,000 -> Preliminary materiality ≈ 5% × ₦40m = ₦2,000,000.",
            "Why do auditors set performance materiality below overall materiality?",
            listOf("To increase audit fees", "To reduce the risk that aggregate uncorrected misstatements exceed overall materiality", "To eliminate sampling", "To replace internal control"),
            1,
            "Performance materiality provides a safety buffer for smaller uncorrected misstatements across balances."
        ),
        topic(
            "au_evidence", SubjectCategory.AUDITING, "Audit Evidence (ISA 500)", "300L / ACCA AA", 25,
            "Sufficiency and appropriateness, financial statement assertions, and audit procedures (AEIOU).",
            listOf(
                "External third-party evidence (e.g., bank confirmation) is more reliable than internal management representations.",
                "Procedures: Analytical procedures, Enquiry, Inspection, Observation, Recalculation/Reperformance."
            ),
            "Testing Receivables Existence",
            "Select a sample from the Receivables Ledger and send direct external confirmation letters to customers (ISA 505).",
            "Which audit evidence source is generally most reliable?",
            listOf("Oral assurance from the Finance Director", "Direct written confirmation from the bank", "Photocopy of an internal memo", "Unaudited draft schedule"),
            1,
            "Evidence obtained directly by the auditor from an independent external source carries higher reliability."
        ),
        topic(
            "au_risk", SubjectCategory.AUDITING, "Audit Risk", "300L / ICAN", 20,
            "Audit Risk = Inherent Risk × Control Risk × Detection Risk, and auditor responses.",
            listOf(
                "Inherent & Control Risks belong to the client entity; Detection Risk is controlled by the auditor via sample sizes and procedure quality.",
                "When Inherent/Control Risk is high, Detection Risk must be set low (more substantive testing)."
            ),
            "Risk Response Example",
            "Inventory contains perishable goods near expiry (high inherent valuation risk). Auditor lowers detection risk by attending stock count and testing post-year-end net realizable value.",
            "If Inherent Risk and Control Risk are assessed as high, the auditor must:",
            listOf("Increase Detection Risk", "Reduce Detection Risk by performing more substantive tests", "Issue an unmodified report immediately", "Skip analytical procedures"),
            1,
            "To keep overall Audit Risk acceptably low when IR and CR are high, the auditor must lower Detection Risk."
        ),
        topic(
            "au_reports", SubjectCategory.AUDITING, "Audit Reports (ISA 700/705)", "400L / ICAN", 25,
            "Unmodified opinion vs Modified opinions: Qualified ('Except for'), Adverse, and Disclaimer of Opinion.",
            listOf(
                "Material but NOT Pervasive -> Qualified ('Except for').",
                "Material AND Pervasive misstatement -> Adverse Opinion.",
                "Material AND Pervasive inability to obtain evidence -> Disclaimer of Opinion."
            ),
            "Opinion Matrix",
            "Inventory worth 60% of total assets was completely destroyed in a fire with no records -> Material & Pervasive limitation on scope -> Disclaimer of Opinion.",
            "A material misstatement that is also pervasive across the financial statements results in:",
            listOf("Qualified opinion", "Adverse opinion", "Disclaimer of opinion", "Emphasis of matter"),
            1,
            "When the auditor obtains evidence of a misstatement that is both material and pervasive, an Adverse opinion is issued."
        ),
        topic(
            "au_ethics", SubjectCategory.AUDITING, "Professional Ethics", "300L / ICAN / ACCA", 20,
            "Five fundamental principles (Integrity, Objectivity, Competence, Confidentiality, Professional Behaviour) and threats.",
            listOf(
                "Five Threats: Self-interest, Self-review, Advocacy, Familiarity, Intimidation.",
                "Safeguards include partner rotation, independent quality review, or declining the engagement."
            ),
            "Self-Review Threat",
            "Preparing the client's financial statements and then auditing those same statements creates a severe self-review threat.",
            "Holding shares in an audit client primarily creates which ethical threat?",
            listOf("Familiarity threat", "Self-interest threat", "Advocacy threat", "Intimidation threat"),
            1,
            "A direct financial interest in an audit client gives the auditor a personal financial stake in the outcome (Self-interest threat)."
        ),

        // ================= TAXATION (7) =================
        topic(
            "tx_principles", SubjectCategory.TAXATION, "Principles of Taxation", "200L / ICAN", 20,
            "Adam Smith's canons of taxation, direct vs indirect taxes, and progressive, proportional, regressive systems.",
            listOf(
                "Canons: Equity, Certainty, Convenience, Economy.",
                "Direct taxes (Income Tax, CIT) burden the payer directly; Indirect taxes (VAT, Customs) can be shifted to final consumers."
            ),
            "Progressive vs Regressive",
            "PAYE personal income tax rates rise from 7% to 24% as income increases (Progressive). Flat VAT takes a higher share of a low earner's income (Regressive in incidence).",
            "Which canon states that the time and manner of tax payment should be clear to the taxpayer?",
            listOf("Equity", "Certainty", "Economy", "Elasticity"),
            1,
            "The canon of Certainty requires tax amounts, timing, and payment procedures to be transparent and predictable."
        ),
        topic(
            "tx_pit", SubjectCategory.TAXATION, "Personal Income Tax (PITA)", "300L / ICAN", 25,
            "Gross Income, Consolidated Relief Allowance (CRA), tax-exempt deductions (Pension, NHF, NHIS), and graduated tax bands.",
            listOf(
                "CRA = Higher of ₦200,000 or 1% of Gross Income + 20% of Gross Income (per Nigerian PITA rules).",
                "Tax-exempt items: Pension (8%), NHF (2.5%), NHIS, Life Assurance."
            ),
            "Nigerian PITA Chargeable Income",
            "Gross Income ₦3,000,000, Pension ₦240,000.\nCRA = ₦200,000 + 20%(₦3,000,000 - ₦240,000) = ₦752,000.\nChargeable Income = ₦3,000,000 - ₦240,000 - ₦752,000 = ₦2,008,000.",
            "Under Nigerian PITA, the minimum fixed component of Consolidated Relief Allowance is the higher of 1% of Gross Income or:",
            listOf("₦100,000", "₦200,000", "₦250,000", "₦500,000"),
            1,
            "PITA sets the base CRA at the higher of ₦200,000 or 1% of Gross Income, plus 20% of Gross Income."
        ),
        topic(
            "tx_cit", SubjectCategory.TAXATION, "Company Income Tax (CITA)", "300L / ICAN", 25,
            "Adjusted profit, disallowable expenses, capital allowances, Tertiary Education Tax, and Finance Act company size thresholds.",
            listOf(
                "Small companies (Turnover <= ₦25m): 0% CIT rate.",
                "Medium companies (Turnover > ₦25m to < ₦100m): 20% CIT rate.",
                "Large companies (Turnover >= ₦100m): 30% CIT rate."
            ),
            "Adjusting Accounting Profit",
            "Accounting Profit ₦12m + Depreciation (disallowed) ₦2m + Donations to unapproved club ₦0.5m = Adjusted Profit ₦14.5m -> Less Capital Allowances.",
            "Under the Nigerian Finance Act, what CIT rate applies to a small company with annual turnover of ₦18 million?",
            listOf("30%", "20%", "10%", "0%"),
            3,
            "Small companies with gross turnover of ₦25 million or less are exempt from Companies Income Tax (0%)."
        ),
        topic(
            "tx_vat", SubjectCategory.TAXATION, "Value Added Tax (VAT)", "300L / ICAN", 20,
            "Output VAT vs Input VAT, 7.5% Nigerian VAT rate, exempt goods/services, and monthly remittance.",
            listOf(
                "Net VAT Payable = Output VAT collected on sales - Recoverable Input VAT on goods for resale.",
                "Exempt items include basic food items, medical/pharmaceutical products, and educational books/materials."
            ),
            "Net VAT Payable",
            "Taxable Sales = ₦2,000,000 -> Output VAT (7.5%) = ₦150,000.\nTaxable Resale Purchases = ₦1,200,000 -> Input VAT = ₦90,000.\nNet VAT Remittable to FIRS = ₦60,000.",
            "What is the standard Value Added Tax (VAT) rate in Nigeria?",
            listOf("5.0%", "7.5%", "10.0%", "12.5%"),
            1,
            "The Finance Act increased Nigeria's standard VAT rate from 5% to 7.5%."
        ),
        topic(
            "tx_computation", SubjectCategory.TAXATION, "Tax Computation & Capital Allowances", "400L / ICAN", 25,
            "Initial and Annual Allowances on Qualifying Capital Expenditure (QCE) and balancing adjustments.",
            listOf(
                "Depreciation is ALWAYS added back in tax computation and replaced by statutory Capital Allowances.",
                "Unabsorbed capital allowances can generally be carried forward against future assessable profits."
            ),
            "Capital Allowance Replacement",
            "Plant purchased ₦10,000,000. Initial Allowance (50%) = ₦5,000,000; Annual Allowance (25% on ₦5m) = ₦1,250,000 -> Total CA = ₦6,250,000.",
            "Why is accounting depreciation added back when computing taxable profit?",
            listOf("Depreciation is tax-exempt income", "Tax law uses statutory Capital Allowances instead of subjective accounting depreciation", "Depreciation is an indirect tax", "FIRS forbids owning machinery"),
            1,
            "Tax statutes disallow accounting depreciation to prevent manipulation and substitute uniform Capital Allowance rates."
        ),
        topic(
            "tx_admin", SubjectCategory.TAXATION, "Tax Administration", "300L / ICAN", 20,
            "FIRS, State IRS (SIRS), Joint Tax Board, filing deadlines, self-assessment, and penalties.",
            listOf(
                "FIRS administers CIT, PPT, VAT, and Education Tax; SIRS administers PIT for individuals.",
                "CIT returns are due within 6 months of the accounting year-end."
            ),
            "Filing Timeline",
            "Company with Dec 31 year-end must file audited accounts and CIT self-assessment with FIRS on or before June 30.",
            "Which body administers Personal Income Tax for resident individuals in a Nigerian state?",
            listOf("FIRS", "State Internal Revenue Service (SIRS)", "Corporate Affairs Commission", "Central Bank"),
            1,
            "State Boards of Internal Revenue (SIRS) collect Personal Income Tax from resident individuals."
        ),
        topic(
            "tx_nigerian", SubjectCategory.TAXATION, "Nigerian Taxation Highlights", "400L / ICAN", 25,
            "Finance Act updates, Withholding Tax (WHT), Tertiary Education Tax (3%), and Stamp Duties.",
            listOf(
                "Withholding Tax is an advance payment of income tax deducted at source (typically 5% or 10%).",
                "Tertiary Education Tax applies at 3% of Assessable Profit for medium/large Nigerian companies."
            ),
            "WHT Credit Note",
            "Consultant bills ₦1,000,000; client deducts 10% WHT (₦100,000) and pays ₦900,000 net, remitting ₦100,000 to FIRS for a WHT Credit Note.",
            "Withholding Tax (WHT) is best described as:",
            listOf("A completely separate extra tax with no offset", "An advance payment of income tax deducted at source", "A penalty for late filing", "An import duty"),
            1,
            "WHT deducted at source is an advance collection mechanism credited against the recipient's final tax liability."
        ),

        // ================= FINANCIAL MANAGEMENT (6) =================
        topic(
            "fm_tvm", SubjectCategory.FINANCIAL_MANAGEMENT, "Time Value of Money", "200L / ICAN / ACCA", 25,
            "Compounding, discounting, annuities, perpetuities, and effective annual rate (EAR).",
            listOf(
                "Future Value: FV = PV × (1 + r)^n; Present Value: PV = FV / (1 + r)^n.",
                "Perpetuity PV = Annual Cash Flow / r."
            ),
            "Discounting Future Sum",
            "Receive ₦121,000 in 2 years at 10% discount rate:\nPV = ₦121,000 / (1.10)^2 = ₦121,000 / 1.21 = ₦100,000.",
            "What is the Present Value of a perpetuity paying ₦50,000 annually at a 10% discount rate?",
            listOf("₦500,000", "₦50,000", "₦5,000", "₦450,000"),
            0,
            "PV of Perpetuity = Cash Flow / r = ₦50,000 / 0.10 = ₦500,000."
        ),
        topic(
            "fm_appraisal", SubjectCategory.FINANCIAL_MANAGEMENT, "Investment Appraisal", "300L / ACCA FM", 30,
            "Payback Period, Accounting Rate of Return (ARR), Net Present Value (NPV), and Internal Rate of Return (IRR).",
            listOf(
                "Accept projects when NPV >= 0 or IRR > Cost of Capital.",
                "NPV directly measures the absolute wealth added to shareholders."
            ),
            "NPV Decision Rule",
            "Outlay ₦1,000k; PV of future inflows at 12% = ₦1,140k -> NPV = +₦140k -> Accept project.",
            "When mutually exclusive projects conflict between IRR and NPV rankings, which method should prevail?",
            listOf("Payback Period", "ARR", "NPV", "Accounting Profit"),
            2,
            "NPV measures absolute wealth maximization and assumes reinvestment at the realistic cost of capital."
        ),
        topic(
            "fm_working_cap", SubjectCategory.FINANCIAL_MANAGEMENT, "Working Capital Management", "300L / ICAN", 25,
            "Cash operating cycle, receivables credit policy, Baumol/Miller-Orr cash models, and overtrading.",
            listOf(
                "Cash Operating Cycle = Inventory Days + Receivable Days - Payable Days.",
                "Overtrading occurs when rapid sales growth outpaces long-term working capital finance."
            ),
            "Cash Cycle Calculation",
            "Inventory Days = 45, Receivable Days = 50, Payable Days = 35 -> Cash Operating Cycle = 45 + 50 - 35 = 60 days.",
            "Shortening the Cash Operating Cycle is achieved by:",
            listOf("Slowing down inventory turnover", "Extending customer credit terms", "Collecting receivables faster", "Paying suppliers earlier"),
            2,
            "Faster receivable collection reduces Receivable Days and shortens the cash conversion cycle."
        ),
        topic(
            "fm_cap_struct", SubjectCategory.FINANCIAL_MANAGEMENT, "Capital Structure", "400L / ACCA FM", 25,
            "Operating vs financial gearing, Traditional view, Modigliani-Miller (with/without tax), and Pecking Order theory.",
            listOf(
                "Debt interest is tax-deductible, creating a valuable Tax Shield (MM with tax).",
                "Pecking Order: Internal Retained Earnings -> Debt -> New Equity."
            ),
            "Pecking Order Logic",
            "Managers prefer internal funds first to avoid issue costs and negative signalling associated with issuing new shares.",
            "According to Pecking Order Theory, which financing source is preferred first?",
            listOf("New ordinary shares", "Convertible bonds", "Retained earnings", "Bank overdraft"),
            2,
            "Retained earnings avoid information asymmetry and flotation costs, placing them first in the pecking order."
        ),
        topic(
            "fm_wacc", SubjectCategory.FINANCIAL_MANAGEMENT, "Cost of Capital (WACC)", "300L / ACCA FM", 25,
            "Cost of equity (CAPM & Dividend Growth Model), after-tax cost of debt, and Weighted Average Cost of Capital.",
            listOf(
                "CAPM: Ke = Rf + β(Rm - Rf).",
                "After-tax Cost of Irredeemable Debt: Kd(1-T) = [Interest(1 - Tax)] / Market Price."
            ),
            "CAPM Calculation",
            "Rf = 6%, Rm = 14%, Beta = 1.25 -> Ke = 6% + 1.25(14% - 6%) = 6% + 10% = 16%.",
            "Why are market values preferred over book values when weighting WACC?",
            listOf("Book values are easier to calculate", "Market values reflect current opportunity costs of capital", "Tax authorities require book values", "Debt has no market value"),
            1,
            "WACC represents current marginal funding costs, which market capitalizations reflect accurately."
        ),
        topic(
            "fm_ratios", SubjectCategory.FINANCIAL_MANAGEMENT, "Financial Ratios & Interpretation", "200L / ICAN", 25,
            "ROCE, EPS, P/E Ratio, Dividend Yield, Interest Cover, and Asset Turnover.",
            listOf(
                "ROCE = PBIT / Capital Employed × 100.",
                "Interest Cover = PBIT / Finance Costs (measures safety of debt servicing)."
            ),
            "DuPont ROCE Decomposition",
            "Operating Margin 12% × Asset Turnover 1.5x = ROCE 18%.",
            "Which ratio best indicates a company's ability to pay annual loan interest from operating profits?",
            listOf("Quick ratio", "Interest cover", "Dividend yield", "Inventory days"),
            1,
            "Interest Cover (PBIT / Interest Expense) shows how many times operating profit covers interest obligations."
        ),

        // ================= OTHER SUBJECTS (8) =================
        topic(
            "ot_public_sector", SubjectCategory.OTHER_SUBJECTS, "Public Sector Accounting", "300L / ICAN", 25,
            "IPSAS accrual vs cash basis, Consolidated Revenue Fund (CRF), Votes, and Virement.",
            listOf(
                "IPSAS (International Public Sector Accounting Standards) govern public sector reporting.",
                "Virement is the authorized transfer of funds between sub-heads within the same budget head."
            ),
            "CRF vs Development Fund",
            "Recurrent revenues (taxes, statutory allocations) flow into the Consolidated Revenue Fund; capital project grants flow into the Capital Development Fund.",
            "Which international standards govern accrual accounting for governments and public entities?",
            listOf("IFRS", "IPSAS", "ISA", "GAAP"),
            1,
            "IPSAS (International Public Sector Accounting Standards) are issued specifically for public sector entities."
        ),
        topic(
            "ot_govt_acc", SubjectCategory.OTHER_SUBJECTS, "Government Accounting & Treasury", "300L / ICAN", 20,
            "Treasury Single Account (TSA), Accountant-General vs Auditor-General, and Public Accounts Committee.",
            listOf(
                "TSA consolidates all government cash balances into one central bank account for visibility and control.",
                "Accountant-General prepares government financial statements; Auditor-General audits them."
            ),
            "Legislative Oversight",
            "Auditor-General submits audited reports to the National Assembly's Public Accounts Committee (PAC) for scrutiny.",
            "Who is responsible for auditing federal government accounts and reporting to the legislature?",
            listOf("Accountant-General", "Auditor-General", "Minister of Finance", "CBN Governor"),
            1,
            "The Auditor-General is constitutionally mandated to audit public accounts independently."
        ),
        topic(
            "ot_ais", SubjectCategory.OTHER_SUBJECTS, "Accounting Information Systems", "200L / 300L", 20,
            "Transaction cycles, ERP systems, general vs application controls, and audit trails.",
            listOf(
                "AIS integrates people, procedures, software, and internal controls to convert raw events into financial reports.",
                "Input validation checks (range, completeness, check digit) prevent garbage-in-garbage-out."
            ),
            "Audit Trail",
            "An unbroken digital log linking a summarised General Ledger balance back to individual source invoices and user timestamps.",
            "Validating that an invoice quantity entered is positive rather than negative is an example of:",
            listOf("General IT control", "Application input control", "Physical safeguard", "Disaster recovery"),
            1,
            "Validation rules embedded inside accounting software screens are application input controls."
        ),
        topic(
            "ot_biz_law", SubjectCategory.OTHER_SUBJECTS, "Business Law", "200L / ICAN", 20,
            "Contract essentials, Agency, Sale of Goods, and CAMA company formation & directors' duties.",
            listOf(
                "Valid contract requires Offer, Acceptance, Consideration, Intention to create legal relations, and Capacity.",
                "Under CAMA, an incorporated company has separate legal personality from its members."
            ),
            "Salomon v Salomon Principle",
            "Once incorporated, a company owns its own assets and is liable for its own debts—shareholders' liability is normally limited to unpaid shares.",
            "Which element is NOT essential to form a binding simple contract?",
            listOf("Offer and acceptance", "Valuable consideration", "Written notarized seal for every purchase", "Capacity to contract"),
            2,
            "Simple contracts may be oral or written unless a specific statute (like land transfer) requires writing or a deed."
        ),
        topic(
            "ot_economics", SubjectCategory.OTHER_SUBJECTS, "Economics for Accountants", "100L / ICAN", 20,
            "Elasticity of demand, market structures, GDP, inflation, monetary & fiscal policy.",
            listOf(
                "Price Elasticity of Demand (PED) = % Change in Quantity Demanded / % Change in Price.",
                "Monetary policy adjusts interest rates & money supply; Fiscal policy adjusts government spending & taxation."
            ),
            "Revenue & Elasticity",
            "When demand is price inelastic (|PED| < 1), raising price increases total revenue.",
            "Raising central bank policy interest rates to curb inflation is an example of:",
            listOf("Fiscal policy", "Monetary policy", "Trade protection", "Price ceiling"),
            1,
            "Managing money supply and interest rates through the central bank is monetary policy."
        ),
        topic(
            "ot_quant", SubjectCategory.OTHER_SUBJECTS, "Quantitative Techniques", "200L / ICAN", 25,
            "Linear programming, regression forecasting, probability, expected value, and learning curve.",
            listOf(
                "Linear regression: Y = a + bX forecasts total cost at different output levels.",
                "Expected Value (EV) = Σ(Outcome × Probability)."
            ),
            "Expected Value Example",
            "60% chance of ₦500k profit + 40% chance of ₦100k profit -> EV = 0.6(500k) + 0.4(100k) = ₦340k.",
            "Expected Value (EV) is most helpful for decision-makers who are:",
            listOf("Risk-neutral over repeated decisions", "Strictly risk-averse", "Ignoring probabilities", "Using sunk costs"),
            0,
            "EV represents the long-run weighted average outcome, assuming risk neutrality."
        ),
        topic(
            "ot_corp_reporting", SubjectCategory.OTHER_SUBJECTS, "Corporate Reporting", "400L / ICAN / ACCA", 30,
            "Consolidated Statement of Financial Position, goodwill, non-controlling interest, and intra-group eliminations.",
            listOf(
                "Goodwill = Consideration Transferred + NCI at Acquisition - Fair Value of Net Assets Acquired.",
                "Unrealized profit (PUP) on intra-group inventory must be eliminated from consolidated inventory and group profit."
            ),
            "Goodwill Calculation",
            "Parent pays ₦900m for 80% of Sub; Fair value of NCI = ₦200m; Sub Net Assets at acquisition = ₦950m.\nGoodwill = 900 + 200 - 950 = ₦150m.",
            "Intra-group sales and receivables between Parent and Subsidiary at year-end must be:",
            listOf("Doubled in consolidated statements", "Eliminated in full on consolidation", "Disclosed as goodwill", "Treated as other income"),
            1,
            "A group cannot owe money to itself or earn revenue from itself, so intra-group balances are cancelled in full."
        ),
        topic(
            "ot_ifrs", SubjectCategory.OTHER_SUBJECTS, "Financial Reporting Standards (IFRS)", "300L / 400L / ACCA", 30,
            "IFRS 15 Revenue (5-step model), IFRS 16 Leases (ROU asset & lease liability), IAS 36 Impairment, IAS 37 Provisions.",
            listOf(
                "IFRS 15: Identify contract -> performance obligations -> transaction price -> allocate -> recognize when satisfied.",
                "IAS 36: Recoverable Amount = Higher of Fair Value Less Costs of Disposal and Value in Use.",
                "IAS 37: Recognize a Provision when a present obligation is probable and reliably measurable."
            ),
            "IAS 36 Impairment Test",
            "Carrying Amount = ₦50m; Fair Value less costs = ₦42m; Value in Use = ₦45m.\nRecoverable Amount = ₦45m -> Impairment Loss = ₦5m (Dr P&L).",
            "Under IAS 36, an asset's Recoverable Amount is defined as:",
            listOf("Historical cost less depreciation", "Higher of Fair Value less costs of disposal and Value in Use", "Lower of Cost and NRV", "Replacement cost"),
            1,
            "IAS 36 defines Recoverable Amount as the higher of an asset's fair value less costs of disposal and its value in use."
        )
    )

    val baselineExamQuestions: List<ExamQuestion> = listOf(
        ExamQuestion(
            id = "curated_1",
            questionType = "MCQ",
            prompt = "A sole trader's capital at start of year was ₦420,000 and at year-end was ₦560,000. Drawings during the year were ₦85,000 and additional capital introduced was ₦50,000. What was the net profit for the year?",
            options = listOf("₦105,000", "₦175,000", "₦195,000", "₦275,000"),
            correctOptionIndex = 1,
            modelAnswer = "₦175,000",
            explanation = "Closing Capital (560k) = Opening Capital (420k) + Profit + Capital Introduced (50k) - Drawings (85k). Profit = 560k - 420k - 50k + 85k = ₦175,000.",
            isAiGenerated = false
        ),
        ExamQuestion(
            id = "curated_2",
            questionType = "MCQ",
            prompt = "Under IAS 2 Inventories, inventory should be measured at:",
            options = listOf("Selling price only", "Historical cost only", "Lower of cost and net realisable value (NRV)", "Higher of cost and replacement value"),
            correctOptionIndex = 2,
            modelAnswer = "Lower of cost and net realisable value (NRV)",
            explanation = "IAS 2 requires inventories to be valued at the lower of cost and NRV in line with prudence so assets are not carried above expected recoverable proceeds.",
            isAiGenerated = false
        ),
        ExamQuestion(
            id = "curated_3",
            questionType = "MCQ",
            prompt = "A machine costs ₦1,000,000 with estimated residual value ₦100,000 and useful life 5 years. What is the carrying amount at the end of Year 2 using straight-line depreciation?",
            options = listOf("₦640,000", "₦600,000", "₦820,000", "₦720,000"),
            correctOptionIndex = 0,
            modelAnswer = "₦640,000",
            explanation = "Annual depreciation = (1,000,000 - 100,000)/5 = ₦180,000/year. After 2 years, accumulated dep = ₦360,000 -> NBV = 1,000,000 - 360,000 = ₦640,000.",
            isAiGenerated = false
        ),
        ExamQuestion(
            id = "curated_4",
            questionType = "MCQ",
            prompt = "When production exceeds sales during an accounting period, absorption costing profit compared to marginal costing profit is:",
            options = listOf("Lower", "Higher", "Always zero", "Identical"),
            correctOptionIndex = 1,
            modelAnswer = "Higher",
            explanation = "Closing inventory rises, carrying forward part of fixed production overhead into the next period instead of expensing it immediately.",
            isAiGenerated = false
        ),
        ExamQuestion(
            id = "curated_5",
            questionType = "MCQ",
            prompt = "Which of the following causes an Adverse Labour Efficiency Variance?",
            options = listOf("Workers worked fewer hours than standard", "Wage rates increased unexpectedly", "Workers took more hours than standard for actual output", "Material prices fell"),
            correctOptionIndex = 2,
            modelAnswer = "Workers took more hours than standard for actual output",
            explanation = "Labour Efficiency Variance = (Standard Hours for actual output - Actual Hours Worked) × Standard Rate. Taking longer produces an adverse variance.",
            isAiGenerated = false
        )
    )
}

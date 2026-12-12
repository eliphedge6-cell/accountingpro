import type { ExamQuestion, LessonTopic } from "./types"

export const allLessons: LessonTopic[] = [
  {
    "id": "fa_intro",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Introduction to Accounting",
    "levelHint": "Foundation / SS1",
    "estimatedMinutes": 15,
    "summary": "Purpose of accounting, users of financial information, and the fundamental accounting equation.",
    "coreConcepts": [
      "Accounting is the systematic recording, classifying, summarizing, and interpreting of financial transactions.",
      "Accounting Equation: Assets = Liabilities + Owner's Equity.",
      "Internal users (management, employees) vs External users (investors, lenders, FIRS/tax authorities, suppliers)."
    ],
    "workedExampleTitle": "Accounting Equation Effect",
    "workedExampleBody": "Owner invests ₦500,000 cash into business and buys equipment for ₦150,000 cash.\n• Cash +₦500,000, Capital +₦500,000 -> Assets ₦500,000 = Equity ₦500,000.\n• Equipment +₦150,000, Cash -₦150,000 -> Total Assets remain ₦500,000.",
    "practiceQuestion": "Which equation correctly expresses the accounting equation?",
    "practiceOptions": [
      "Assets + Liabilities = Equity",
      "Assets = Liabilities + Equity",
      "Liabilities = Assets + Equity",
      "Equity = Assets + Liabilities"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Resources owned or controlled by the entity (Assets) are financed either by creditors (Liabilities) or by owners (Equity)."
  },
  {
    "id": "fa_concepts",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Accounting Concepts and Principles",
    "levelHint": "Foundation / 100L",
    "estimatedMinutes": 20,
    "summary": "Accrual, going concern, consistency, prudence, materiality, and business entity conventions.",
    "coreConcepts": [
      "Business Entity: Owner's personal finances are kept strictly separate from the business.",
      "Accrual Concept: Revenues and expenses are recognized when earned or incurred, not merely when cash moves.",
      "Prudence: Do not overstate assets/income or understate liabilities/expenses.",
      "Going Concern: Financial statements assume the entity continues operating for the foreseeable future."
    ],
    "workedExampleTitle": "Applying Accrual vs Cash",
    "workedExampleBody": "Rent of ₦120,000 is paid for 12 months on Oct 1 (year-end Dec 31).\nOnly 3 months (Oct–Dec = ₦30,000) is expensed this year; 9 months (₦90,000) is a Prepayment (Current Asset).",
    "practiceQuestion": "Keeping the owner's personal car repairs out of the company's ledger applies which concept?",
    "practiceOptions": [
      "Prudence",
      "Materiality",
      "Business Entity",
      "Consistency"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "The Business Entity concept treats the business as a distinct accounting unit separate from its proprietor."
  },
  {
    "id": "fa_double_entry",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Double Entry System",
    "levelHint": "SS1 / 100L",
    "estimatedMinutes": 25,
    "summary": "Debit and Credit rules (DEAD CLIC) for every transaction across real, personal, and nominal accounts.",
    "coreConcepts": [
      "Every transaction has two equal and opposite effects: at least one Debit (Dr) and one Credit (Cr).",
      "DEAD: Debit increases Expenses, Assets, and Drawings.",
      "CLIC: Credit increases Liabilities, Income, and Capital."
    ],
    "workedExampleTitle": "Recording Credit Sales & Cash Purchase",
    "workedExampleBody": "Sold goods on credit to Musa for ₦85,000:\n  Dr Trade Receivables (Musa) ₦85,000 | Cr Sales Revenue ₦85,000.\nPaid electricity bill ₦12,000 by bank transfer:\n  Dr Electricity Expense ₦12,000 | Cr Bank ₦12,000.",
    "practiceQuestion": "When a business buys inventory on credit from a supplier, which entry is correct?",
    "practiceOptions": [
      "Dr Payables, Cr Purchases",
      "Dr Purchases, Cr Trade Payables",
      "Dr Cash, Cr Purchases",
      "Dr Inventory, Cr Sales"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Purchases (expense/inventory inflow) are debited, and Trade Payables (liability increase) are credited."
  },
  {
    "id": "fa_books_original",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Books of Original Entry",
    "levelHint": "SS1 / ND1",
    "estimatedMinutes": 20,
    "summary": "Sales Day Book, Purchases Day Book, Returns Journals, Cash Book (2- and 3-column), and Petty Cash.",
    "coreConcepts": [
      "Credit sales go to the Sales Day Book; credit purchases go to the Purchases Day Book.",
      "Cash & bank receipts/payments and cash discounts are recorded in the 3-column Cash Book.",
      "Imprest system restores petty cash back to a fixed float at period-end."
    ],
    "workedExampleTitle": "3-Column Cash Book Discount Rule",
    "workedExampleBody": "Customer settles ₦50,000 invoice less 5% cash discount (₦2,500) by cheque.\nCash Book Debit side: Bank = ₦47,500 | Discount Allowed = ₦2,500.",
    "practiceQuestion": "Where are credit sales of inventory first recorded?",
    "practiceOptions": [
      "Cash Book",
      "General Journal",
      "Sales Day Book",
      "Purchases Ledger"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Routine credit sales of goods are first listed in the Sales Day Book (Sales Journal) before posting to ledgers."
  },
  {
    "id": "fa_trial_balance",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Trial Balance",
    "levelHint": "SS2 / 100L",
    "estimatedMinutes": 20,
    "summary": "Extracting ledger balances, checking Dr = Cr, and identifying errors disclosed or not disclosed.",
    "coreConcepts": [
      "Debit balances: Assets, Expenses, Drawings, Sales Returns.",
      "Credit balances: Liabilities, Capital, Revenue, Purchases Returns, Provisions.",
      "Errors NOT disclosed by Trial Balance: Omission, Commission, Principle, Original Entry, Reversal, Compensating."
    ],
    "workedExampleTitle": "Error of Principle Example",
    "workedExampleBody": "Repairs to motor van (₦40,000) debited to Motor Van Account instead of Repairs Expense.\nTrial Balance still agrees, but profit is overstated and non-current assets are overstated.",
    "practiceQuestion": "Which error will cause a Trial Balance to disagree?",
    "practiceOptions": [
      "Error of complete omission",
      "Error of principle",
      "Single-sided posting to Cash only",
      "Compensating error"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Posting only one side of a transaction breaks the equality of debits and credits, causing the Trial Balance to disagree."
  },
  {
    "id": "fa_bank_recon",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Bank Reconciliation",
    "levelHint": "SS2 / ICAN Foundation",
    "estimatedMinutes": 25,
    "summary": "Updating the Cash Book and reconciling timing differences (unpresented cheques & uncredited lodgements).",
    "coreConcepts": [
      "Step 1: Update Cash Book for items on Bank Statement not yet in Cash Book (bank charges, standing orders, direct credits, dishonoured cheques).",
      "Step 2: Reconcile Adjusted Cash Book balance to Bank Statement balance using Unpresented Cheques (+) and Uncredited Deposits (-)."
    ],
    "workedExampleTitle": "Reconciliation Working",
    "workedExampleBody": "Adjusted Cash Book (Dr) = ₦240,000.\nAdd Unpresented Cheques = +₦35,000.\nLess Uncredited Lodgements = -₦20,000.\nBalance per Bank Statement = ₦255,000.",
    "practiceQuestion": "Which item appears in the Bank Reconciliation Statement rather than an adjustment to the Cash Book?",
    "practiceOptions": [
      "Bank service charges",
      "Dishonoured customer cheque",
      "Unpresented cheques",
      "Direct credit from customer"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Unpresented cheques are already recorded in the Cash Book and represent a timing difference awaiting clearing by the bank."
  },
  {
    "id": "fa_control_accounts",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Control Accounts",
    "levelHint": "SS2 / 200L",
    "estimatedMinutes": 20,
    "summary": "Sales Ledger Control Account (Receivables) and Purchases Ledger Control Account (Payables) reconciliation.",
    "coreConcepts": [
      "Receivables Control: Opening Dr + Credit Sales + Dishonoured Cheques - Cash Received - Discount Allowed - Irrecoverable Debts - Contra = Closing Dr.",
      "Contra entries (set-offs) reduce both Receivables Control (Cr) and Payables Control (Dr)."
    ],
    "workedExampleTitle": "Receivables Control Balance",
    "workedExampleBody": "Opening ₦100k + Credit Sales ₦400k - Receipts ₦320k - Returns Inwards ₦15k - Contra ₦10k = Closing Receivables ₦155k.",
    "practiceQuestion": "On which side of the Sales Ledger Control Account does 'Discount Allowed' appear?",
    "practiceOptions": [
      "Debit side",
      "Credit side",
      "Not included",
      "Trial Balance only"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Discount Allowed reduces the amount owed by credit customers, so it is credited in the Sales Ledger Control Account."
  },
  {
    "id": "fa_depreciation",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Depreciation (IAS 16)",
    "levelHint": "SS2 / 200L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Systematic allocation of depreciable amount: Straight-line, Reducing balance, and asset disposal entries.",
    "coreConcepts": [
      "Depreciable Amount = Cost - Residual Value.",
      "Disposal Gain/Loss = Proceeds - Carrying Amount (Cost - Accumulated Depreciation).",
      "Land normally has an unlimited useful life and is not depreciated."
    ],
    "workedExampleTitle": "Asset Disposal Working",
    "workedExampleBody": "Machine cost ₦600,000, Accumulated Dep ₦380,000 -> Carrying Amount = ₦220,000.\nSold for ₦250,000 -> Gain on Disposal = ₦30,000 (Cr P&L).",
    "practiceQuestion": "A van costs ₦400,000 with ₦40,000 residual value and 4-year life. What is annual straight-line depreciation?",
    "practiceOptions": [
      "₦100,000",
      "₦90,000",
      "₦110,000",
      "₦80,000"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "(₦400,000 - ₦40,000) / 4 = ₦360,000 / 4 = ₦90,000 per year."
  },
  {
    "id": "fa_adjustments",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Adjusting Entries",
    "levelHint": "SS2 / 200L",
    "estimatedMinutes": 25,
    "summary": "Year-end accruals, prepayments, irrecoverable debts, and allowance for doubtful receivables.",
    "coreConcepts": [
      "Accrued Expense: Dr Expense, Cr Accrued Expense (Current Liability).",
      "Prepaid Expense: Dr Prepayment (Current Asset), Cr Expense.",
      "Increase in Allowance for Receivables: Dr Irrecoverable Debt Expense, Cr Allowance."
    ],
    "workedExampleTitle": "Allowance Adjustment",
    "workedExampleBody": "Trade Receivables = ₦200,000; required allowance 5% = ₦10,000.\nExisting allowance = ₦7,000 -> Charge ₦3,000 increase to Profit or Loss.",
    "practiceQuestion": "Wages owing at year-end of ₦25,000 are recorded as:",
    "practiceOptions": [
      "Dr Wages Expense, Cr Accrued Wages",
      "Dr Accrued Wages, Cr Wages Expense",
      "Dr Prepayment, Cr Bank",
      "No entry until paid"
    ],
    "correctOptionIndex": 0,
    "practiceExplanation": "Under the accrual concept, unpaid expenses incurred in the period must be expensed (Dr) and recognized as a liability (Cr)."
  },
  {
    "id": "fa_fin_statements",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Financial Statements (IAS 1)",
    "levelHint": "SS3 / 200L / ICAN",
    "estimatedMinutes": 30,
    "summary": "Preparing the Statement of Profit or Loss and Statement of Financial Position for sole traders and companies.",
    "coreConcepts": [
      "Statement of Profit or Loss reports performance over a period (Revenue - Cost of Sales = Gross Profit -> Net Profit).",
      "Statement of Financial Position reports financial position at a point in time (Non-Current + Current Assets = Equity + Liabilities)."
    ],
    "workedExampleTitle": "Cost of Sales & Gross Profit",
    "workedExampleBody": "Revenue ₦1,200k; Opening Inv ₦100k + Purchases ₦700k + Carriage Inwards ₦20k - Closing Inv ₦140k = Cost of Sales ₦680k -> Gross Profit = ₦520k.",
    "practiceQuestion": "Carriage inwards is included in:",
    "practiceOptions": [
      "Operating expenses",
      "Cost of sales",
      "Other income",
      "Current liabilities"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Carriage inwards is a cost directly incurred to bring inventory to its present location and condition, so it adds to Purchases in Cost of Sales."
  },
  {
    "id": "fa_partnership",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Partnership Accounts",
    "levelHint": "SS3 / 200L",
    "estimatedMinutes": 25,
    "summary": "Appropriation account, interest on capital/drawings, partner salaries, goodwill, and admission/retirement.",
    "coreConcepts": [
      "Appropriation: Net Profit + Interest on Drawings - Partner Salaries - Interest on Capital = Residual Profit shared in PSR.",
      "Fixed Capital vs Fluctuating Current Account keeps initial capital distinct from ongoing profit shares and drawings."
    ],
    "workedExampleTitle": "Profit Sharing Example",
    "workedExampleBody": "Net Profit ₦900k; Salary to Ada ₦180k; Interest on Capital ₦120k -> Residual = ₦600k.\nShared 2:1 -> Ada gets ₦400k + ₦180k + IoC; Bola gets ₦200k + IoC.",
    "practiceQuestion": "In a partnership Appropriation Account, Interest on Drawings is:",
    "practiceOptions": [
      "Deducted from Net Profit",
      "Added to Net Profit",
      "Shown in Trading Account",
      "Ignored in appropriation"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Interest charged on partners' drawings increases the total profit pool available for appropriation among partners."
  },
  {
    "id": "fa_company",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Company Accounts",
    "levelHint": "200L / ICAN Skills",
    "estimatedMinutes": 30,
    "summary": "Share capital, share premium, retained earnings, dividends, bonus & rights issues, and IAS 1 presentation.",
    "coreConcepts": [
      "Issuing shares above par creates Share Capital (nominal value) and Share Premium (excess).",
      "Dividends are distributions from Retained Earnings, shown in Statement of Changes in Equity—not an expense in P&L."
    ],
    "workedExampleTitle": "Share Issue Entry",
    "workedExampleBody": "Issued 100,000 ordinary shares of ₦1.00 par at ₦1.60 cash:\nDr Bank ₦160,000 | Cr Share Capital ₦100,000 | Cr Share Premium ₦60,000.",
    "practiceQuestion": "Where are ordinary dividends paid during the year presented under IAS 1?",
    "practiceOptions": [
      "As an operating expense in P&L",
      "In Statement of Changes in Equity",
      "Under Non-Current Assets",
      "In Cost of Sales"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Dividends are equity distributions to owners and appear in the Statement of Changes in Equity."
  },
  {
    "id": "fa_manufacturing",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Manufacturing Accounts",
    "levelHint": "SS3 / 200L",
    "estimatedMinutes": 25,
    "summary": "Direct materials consumed, prime cost, factory overheads, work-in-progress, and cost of production.",
    "coreConcepts": [
      "Raw Materials Consumed = Opening RM + Purchases RM + Carriage Inwards - Closing RM.",
      "Prime Cost = Direct Materials Consumed + Direct Labour + Direct Expenses.",
      "Production Cost = Prime Cost + Factory Overheads + Opening WIP - Closing WIP."
    ],
    "workedExampleTitle": "Prime Cost Calculation",
    "workedExampleBody": "RM Consumed ₦350k + Direct Wages ₦200k + Royalties (Direct) ₦30k = Prime Cost ₦580k.",
    "practiceQuestion": "Factory supervisor salary belongs to:",
    "practiceOptions": [
      "Prime cost",
      "Factory overheads",
      "Selling expenses",
      "Administration expenses"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Indirect factory labour such as supervision cannot be traced directly to units and is classified as a factory overhead."
  },
  {
    "id": "fa_incomplete",
    "category": "FINANCIAL_ACCOUNTING",
    "title": "Incomplete Records",
    "levelHint": "SS3 / 200L",
    "estimatedMinutes": 25,
    "summary": "Statement of Affairs (Net Worth method), reconstructing credit sales/purchases via control accounts, and mark-up vs margin.",
    "coreConcepts": [
      "Profit = Closing Capital - Opening Capital + Drawings - Capital Introduced.",
      "Mark-up = GP / Cost; Margin = GP / Sales. Convert: 25% mark-up = 20% margin."
    ],
    "workedExampleTitle": "Mark-Up to Margin",
    "workedExampleBody": "Sales = ₦500,000 with 25% mark-up on cost.\nMargin = 25 / (100 + 25) = 20% -> Gross Profit = ₦100,000; Cost of Sales = ₦400,000.",
    "practiceQuestion": "If goods are sold at a 25% mark-up on cost, what is the gross profit margin on sales?",
    "practiceOptions": [
      "25%",
      "20%",
      "33.3%",
      "15%"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "A 25% mark-up (1/4 of cost) equals 1/(4+1) = 1/5 = 20% margin on selling price."
  },
  {
    "id": "cm_classification",
    "category": "COST_MANAGEMENT",
    "title": "Cost Classification",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Direct vs indirect costs, fixed, variable, semi-variable (High-Low method), and functional classification.",
    "coreConcepts": [
      "High-Low Method: Variable Cost/unit = (High Cost - Low Cost) / (High Activity - Low Activity).",
      "Fixed Cost = Total Cost - (Variable Cost/unit × Activity)."
    ],
    "workedExampleTitle": "High-Low Separation",
    "workedExampleBody": "At 1,000 units cost = ₦50,000; at 1,800 units cost = ₦74,000.\nVC/unit = (74,000 - 50,000) / (1,800 - 1,000) = ₦30/unit. Fixed Cost = ₦50,000 - ₦30,000 = ₦20,000.",
    "practiceQuestion": "Using the High-Low method, if cost is ₦35,000 at 500 units and ₦55,000 at 1,000 units, what is fixed cost?",
    "practiceOptions": [
      "₦15,000",
      "₦20,000",
      "₦10,000",
      "₦25,000"
    ],
    "correctOptionIndex": 0,
    "practiceExplanation": "VC/unit = (55,000 - 35,000)/(1,000 - 500) = ₦40. Fixed cost = 35,000 - (40 × 500) = ₦15,000."
  },
  {
    "id": "cm_material",
    "category": "COST_MANAGEMENT",
    "title": "Material Costing",
    "levelHint": "200L / ACCA MA",
    "estimatedMinutes": 25,
    "summary": "EOQ (Economic Order Quantity), inventory control levels, and FIFO / LIFO / Weighted Average valuation.",
    "coreConcepts": [
      "EOQ = sqrt((2 × Demand × Ordering Cost) / Holding Cost per unit per year).",
      "Re-order Level = Maximum Usage × Maximum Lead Time."
    ],
    "workedExampleTitle": "EOQ Example",
    "workedExampleBody": "Annual Demand = 10,000 units, Ordering Cost = ₦500, Holding Cost = ₦10/unit.\nEOQ = sqrt((2 × 10,000 × 500) / 10) = sqrt(1,000,000) = 1,000 units.",
    "practiceQuestion": "In rising price inflation, which valuation method yields the highest closing inventory value?",
    "practiceOptions": [
      "LIFO",
      "FIFO",
      "Standard Cost",
      "Replacement Cost"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "FIFO issues oldest (cheapest) inventory first, leaving the most recent (highest-priced) units in closing inventory."
  },
  {
    "id": "cm_labour",
    "category": "COST_MANAGEMENT",
    "title": "Labour Costing",
    "levelHint": "200L / ND2",
    "estimatedMinutes": 20,
    "summary": "Time-rate, piece-rate, Halsey & Rowan bonus schemes, overtime premium, and labour turnover.",
    "coreConcepts": [
      "Halsey Bonus = 50% × Time Saved × Hourly Rate.",
      "Rowan Bonus = (Time Taken / Time Allowed) × Time Saved × Hourly Rate."
    ],
    "workedExampleTitle": "Halsey Bonus Calculation",
    "workedExampleBody": "Time Allowed = 10 hrs, Time Taken = 8 hrs, Rate = ₦1,000/hr.\nTime Saved = 2 hrs -> Bonus = 50% × 2 × ₦1,000 = ₦1,000. Total Pay = ₦8,000 + ₦1,000 = ₦9,000.",
    "practiceQuestion": "General overtime premium (not requested by a specific customer) is treated as:",
    "practiceOptions": [
      "Direct labour",
      "Production overhead",
      "Prime cost",
      "Selling cost"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "General overtime premium caused by overall capacity pressure is charged to production overheads."
  },
  {
    "id": "cm_overhead",
    "category": "COST_MANAGEMENT",
    "title": "Overhead Allocation",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Allocation, apportionment, reapportionment of service centres, and Overhead Absorption Rate (OAR).",
    "coreConcepts": [
      "OAR = Budgeted Production Overhead / Budgeted Activity Base (Machine hrs, Labour hrs, or Units).",
      "Over/Under-Absorption = Absorbed Overhead - Actual Overhead Incurred."
    ],
    "workedExampleTitle": "OAR & Under-Absorption",
    "workedExampleBody": "Budgeted OH = ₦400,000; Budgeted Machine Hrs = 20,000 -> OAR = ₦20/hr.\nActual hrs = 19,000 -> Absorbed = ₦380,000. If Actual OH = ₦395,000 -> Under-absorbed by ₦15,000.",
    "practiceQuestion": "If absorbed overheads are ₦180,000 and actual overheads are ₦168,000, overheads are:",
    "practiceOptions": [
      "Under-absorbed by ₦12,000",
      "Over-absorbed by ₦12,000",
      "Balanced",
      "Charged to prime cost"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "More overhead was charged to production (₦180k) than actually incurred (₦168k), creating ₦12,000 over-absorption."
  },
  {
    "id": "cm_job",
    "category": "COST_MANAGEMENT",
    "title": "Job Costing",
    "levelHint": "200L / HND",
    "estimatedMinutes": 20,
    "summary": "Specific order costing for unique jobs, job cost cards, and batch costing.",
    "coreConcepts": [
      "Each job is assigned a unique job number collecting direct materials, direct labour, and absorbed overheads.",
      "Batch Cost per Unit = Total Batch Cost / Number of Units in Batch."
    ],
    "workedExampleTitle": "Job Quotation Pricing",
    "workedExampleBody": "Direct Mat ₦40k + Direct Lab ₦25k + Absorbed OH ₦15k = Total Cost ₦80k.\nWith 20% mark-up -> Quote Price = ₦96,000.",
    "practiceQuestion": "Job costing is most suitable for:",
    "practiceOptions": [
      "Oil refining",
      "Custom printing or bespoke furniture",
      "Cement manufacturing",
      "Electricity generation"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Job costing applies where work is undertaken to specific customer orders with distinct specifications."
  },
  {
    "id": "cm_process",
    "category": "COST_MANAGEMENT",
    "title": "Process Costing",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 30,
    "summary": "Normal loss, abnormal loss/gain, scrap value, and equivalent units (FIFO & Weighted Average).",
    "coreConcepts": [
      "Cost per Unit = (Total Input Cost - Scrap Value of Normal Loss) / Expected Output Units.",
      "Abnormal Loss = Expected Output - Actual Output (valued at full cost per good unit)."
    ],
    "workedExampleTitle": "Process Cost per Unit",
    "workedExampleBody": "Input 1,000 kg costing ₦95,000; Normal loss 10% (100 kg) sold at ₦50/kg (₦5,000).\nCost/unit = (95,000 - 5,000) / 900 = ₦100/kg.",
    "practiceQuestion": "How is normal loss scrap value treated in a Process Account?",
    "practiceOptions": [
      "Debited as extra cost",
      "Credited to reduce process cost",
      "Ignored completely",
      "Written off to sales"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Expected scrap proceeds from normal loss reduce the net cost borne by good units produced."
  },
  {
    "id": "cm_marginal",
    "category": "COST_MANAGEMENT",
    "title": "Marginal Costing",
    "levelHint": "200L / ACCA",
    "estimatedMinutes": 20,
    "summary": "Contribution margin, period cost treatment of fixed production overheads, and CVP decision insights.",
    "coreConcepts": [
      "Contribution = Sales - Variable Costs.",
      "Inventory is valued strictly at variable production cost."
    ],
    "workedExampleTitle": "Contribution Statement",
    "workedExampleBody": "Sales ₦200k - Variable Cost ₦120k = Contribution ₦80k - Fixed Costs ₦50k = Profit ₦30k.",
    "practiceQuestion": "Under marginal costing, fixed production overheads are:",
    "practiceOptions": [
      "Included in closing inventory",
      "Written off in full as a period cost",
      "Excluded from P&L",
      "Capitalized as assets"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Marginal costing treats all fixed production overheads as period expenses in the period incurred."
  },
  {
    "id": "cm_absorption",
    "category": "COST_MANAGEMENT",
    "title": "Absorption Costing",
    "levelHint": "200L / ACCA",
    "estimatedMinutes": 25,
    "summary": "Full production cost valuation and profit reconciliation with marginal costing.",
    "coreConcepts": [
      "Inventory includes both variable production cost and absorbed fixed production overhead.",
      "Profit Diff = (Closing Inventory - Opening Inventory in units) × Fixed OAR."
    ],
    "workedExampleTitle": "Profit Reconciliation",
    "workedExampleBody": "Production 1,200 units, Sales 1,000 units, Fixed OAR ₦10/unit.\nInventory rose by 200 units -> Absorption Profit exceeds Marginal Profit by 200 × ₦10 = ₦2,000.",
    "practiceQuestion": "When sales exceed production in a period, which method reports higher profit?",
    "practiceOptions": [
      "Absorption costing",
      "Marginal costing",
      "Both identical",
      "Cannot be determined"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "When inventory falls (sales > production), absorption costing releases prior-period fixed overheads into cost of sales, making marginal profit higher."
  },
  {
    "id": "cm_budgeting",
    "category": "COST_MANAGEMENT",
    "title": "Budgeting",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Functional budgets, cash budgets, flexible budgets, and zero-based budgeting (ZBB).",
    "coreConcepts": [
      "Production Budget (units) = Budgeted Sales + Closing Inventory - Opening Inventory.",
      "Cash Budget includes only actual cash inflows/outflows (excludes depreciation)."
    ],
    "workedExampleTitle": "Production Units Budget",
    "workedExampleBody": "Sales 5,000 units, Opening Inv 600, Desired Closing Inv 800 -> Production = 5,000 + 800 - 600 = 5,200 units.",
    "practiceQuestion": "Which item is excluded when preparing a Cash Budget?",
    "practiceOptions": [
      "Cash sales receipts",
      "Supplier payments",
      "Depreciation charge",
      "Loan interest paid"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Depreciation is a non-cash accounting allocation and never involves a cash outflow."
  },
  {
    "id": "cm_standard",
    "category": "COST_MANAGEMENT",
    "title": "Standard Costing",
    "levelHint": "300L / ACCA",
    "estimatedMinutes": 20,
    "summary": "Ideal, attainable, current, and basic standards; building a standard cost card.",
    "coreConcepts": [
      "Attainable standards assume efficient operation with normal allowances for rest and waste, motivating staff.",
      "Flexed budget adjusts original standard cost to actual output volume for fair variance analysis."
    ],
    "workedExampleTitle": "Standard Cost Card",
    "workedExampleBody": "Material 2kg @ ₦500 = ₦1,000 + Labour 1.5 hrs @ ₦800 = ₦1,200 + Overhead 1.5 hrs @ ₦400 = ₦600 -> Total Standard Cost = ₦2,800/unit.",
    "practiceQuestion": "Which standard type is generally considered best for employee motivation?",
    "practiceOptions": [
      "Ideal standard",
      "Attainable standard",
      "Basic standard",
      "Historic standard"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Attainable standards are challenging yet realistic, avoiding the demotivation of impossible ideal targets."
  },
  {
    "id": "cm_variance",
    "category": "COST_MANAGEMENT",
    "title": "Variance Analysis",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 30,
    "summary": "Material price/usage, labour rate/efficiency, overhead expenditure/volume, and sales price/volume variances.",
    "coreConcepts": [
      "Material Price Variance = (SP - AP) × Actual Qty Purchased.",
      "Material Usage Variance = (Std Qty for Actual Output - Actual Qty Used) × SP."
    ],
    "workedExampleTitle": "Material Variance Example",
    "workedExampleBody": "Std 3kg/unit @ ₦100. Actual 100 units used 320kg costing ₦30,400 (AP = ₦95).\nPrice Var = (100 - 95) × 320 = ₦1,600 (F). Usage Var = (300 - 320) × 100 = ₦2,000 (A).",
    "practiceQuestion": "A favourable material price variance paired with an adverse usage variance often indicates:",
    "practiceOptions": [
      "Buying higher-grade material",
      "Buying cheaper lower-quality material causing higher waste",
      "Wage rate reduction",
      "Lower machine hours"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Purchasing cheaper, inferior materials creates a favourable price variance but leads to greater wastage during production."
  },
  {
    "id": "cm_decision",
    "category": "COST_MANAGEMENT",
    "title": "Decision Making",
    "levelHint": "300L / ACCA PM",
    "estimatedMinutes": 25,
    "summary": "Relevant costing (incremental future cash flows), limiting factor analysis, and make-or-buy decisions.",
    "coreConcepts": [
      "Sunk costs and committed fixed costs are irrelevant to short-term decisions.",
      "Limiting Factor ranking: Rank products by Contribution per Unit of Scarce Resource."
    ],
    "workedExampleTitle": "Limiting Factor Ranking",
    "workedExampleBody": "Product A: Contribution ₦400, takes 2 labour hrs -> ₦200/hr.\nProduct B: Contribution ₦450, takes 3 labour hrs -> ₦150/hr.\nPrioritize Product A first!",
    "practiceQuestion": "Which cost is relevant when evaluating a special one-off customer order?",
    "practiceOptions": [
      "Historical R&D spent last year",
      "Apportioned head office rent",
      "Incremental direct material needed for the order",
      "Book value of existing machine"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Only future, incremental cash flows caused directly by the decision are relevant."
  },
  {
    "id": "au_intro",
    "category": "AUDITING",
    "title": "Introduction to Auditing",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 20,
    "summary": "True and fair view, reasonable vs limited assurance, statutory vs internal audit, and stewardship.",
    "coreConcepts": [
      "External audit provides reasonable assurance (not absolute certainty) that financial statements are free from material misstatement.",
      "Internal audit is appointed by management to evaluate controls and governance; external audit is appointed by shareholders."
    ],
    "workedExampleTitle": "Expectation Gap",
    "workedExampleBody": "Many users wrongly believe auditors guarantee zero fraud exists. Auditors test samples on a risk basis to give reasonable assurance on material misstatements.",
    "practiceQuestion": "External auditors are primarily appointed by and report to:",
    "practiceOptions": [
      "The Managing Director",
      "The Shareholders",
      "The Chief Accountant",
      "The Tax Authority"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Under statutory company law, external auditors are appointed by shareholders to report independently on management's financial statements."
  },
  {
    "id": "au_control",
    "category": "AUDITING",
    "title": "Internal Control",
    "levelHint": "300L / ACCA AA",
    "estimatedMinutes": 25,
    "summary": "COSO components (CRIME), segregation of duties, authorization, physical safeguards, and control limitations.",
    "coreConcepts": [
      "Segregation of duties separates authorization, custody of assets, and recording.",
      "Inherent limitations: collusion, management override, human error, and cost-benefit constraints."
    ],
    "workedExampleTitle": "Payroll Control Weakness",
    "workedExampleBody": "If the same clerk creates employee records, approves overtime, and distributes cash wages, fictitious 'ghost workers' could go undetected.",
    "practiceQuestion": "Separating invoice approval from cheque signing is an example of:",
    "practiceOptions": [
      "Audit risk",
      "Segregation of duties",
      "Substantive testing",
      "Analytical procedure"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Segregation of duties ensures no single individual controls all phases of a transaction."
  },
  {
    "id": "au_planning",
    "category": "AUDITING",
    "title": "Audit Planning (ISA 300)",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Overall audit strategy, audit plan, materiality thresholds, and understanding the entity (ISA 315).",
    "coreConcepts": [
      "Materiality benchmarks typically use 5% of Profit Before Tax or 0.5–1% of Revenue/Total Assets.",
      "Performance materiality is set lower than overall materiality to reduce aggregation risk."
    ],
    "workedExampleTitle": "Setting Materiality",
    "workedExampleBody": "Company PBT = ₦40,000,000 -> Preliminary materiality ≈ 5% × ₦40m = ₦2,000,000.",
    "practiceQuestion": "Why do auditors set performance materiality below overall materiality?",
    "practiceOptions": [
      "To increase audit fees",
      "To reduce the risk that aggregate uncorrected misstatements exceed overall materiality",
      "To eliminate sampling",
      "To replace internal control"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Performance materiality provides a safety buffer for smaller uncorrected misstatements across balances."
  },
  {
    "id": "au_evidence",
    "category": "AUDITING",
    "title": "Audit Evidence (ISA 500)",
    "levelHint": "300L / ACCA AA",
    "estimatedMinutes": 25,
    "summary": "Sufficiency and appropriateness, financial statement assertions, and audit procedures (AEIOU).",
    "coreConcepts": [
      "External third-party evidence (e.g., bank confirmation) is more reliable than internal management representations.",
      "Procedures: Analytical procedures, Enquiry, Inspection, Observation, Recalculation/Reperformance."
    ],
    "workedExampleTitle": "Testing Receivables Existence",
    "workedExampleBody": "Select a sample from the Receivables Ledger and send direct external confirmation letters to customers (ISA 505).",
    "practiceQuestion": "Which audit evidence source is generally most reliable?",
    "practiceOptions": [
      "Oral assurance from the Finance Director",
      "Direct written confirmation from the bank",
      "Photocopy of an internal memo",
      "Unaudited draft schedule"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Evidence obtained directly by the auditor from an independent external source carries higher reliability."
  },
  {
    "id": "au_risk",
    "category": "AUDITING",
    "title": "Audit Risk",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Audit Risk = Inherent Risk × Control Risk × Detection Risk, and auditor responses.",
    "coreConcepts": [
      "Inherent & Control Risks belong to the client entity; Detection Risk is controlled by the auditor via sample sizes and procedure quality.",
      "When Inherent/Control Risk is high, Detection Risk must be set low (more substantive testing)."
    ],
    "workedExampleTitle": "Risk Response Example",
    "workedExampleBody": "Inventory contains perishable goods near expiry (high inherent valuation risk). Auditor lowers detection risk by attending stock count and testing post-year-end net realizable value.",
    "practiceQuestion": "If Inherent Risk and Control Risk are assessed as high, the auditor must:",
    "practiceOptions": [
      "Increase Detection Risk",
      "Reduce Detection Risk by performing more substantive tests",
      "Issue an unmodified report immediately",
      "Skip analytical procedures"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "To keep overall Audit Risk acceptably low when IR and CR are high, the auditor must lower Detection Risk."
  },
  {
    "id": "au_reports",
    "category": "AUDITING",
    "title": "Audit Reports (ISA 700/705)",
    "levelHint": "400L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Unmodified opinion vs Modified opinions: Qualified ('Except for'), Adverse, and Disclaimer of Opinion.",
    "coreConcepts": [
      "Material but NOT Pervasive -> Qualified ('Except for').",
      "Material AND Pervasive misstatement -> Adverse Opinion.",
      "Material AND Pervasive inability to obtain evidence -> Disclaimer of Opinion."
    ],
    "workedExampleTitle": "Opinion Matrix",
    "workedExampleBody": "Inventory worth 60% of total assets was completely destroyed in a fire with no records -> Material & Pervasive limitation on scope -> Disclaimer of Opinion.",
    "practiceQuestion": "A material misstatement that is also pervasive across the financial statements results in:",
    "practiceOptions": [
      "Qualified opinion",
      "Adverse opinion",
      "Disclaimer of opinion",
      "Emphasis of matter"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "When the auditor obtains evidence of a misstatement that is both material and pervasive, an Adverse opinion is issued."
  },
  {
    "id": "au_ethics",
    "category": "AUDITING",
    "title": "Professional Ethics",
    "levelHint": "300L / ICAN / ACCA",
    "estimatedMinutes": 20,
    "summary": "Five fundamental principles (Integrity, Objectivity, Competence, Confidentiality, Professional Behaviour) and threats.",
    "coreConcepts": [
      "Five Threats: Self-interest, Self-review, Advocacy, Familiarity, Intimidation.",
      "Safeguards include partner rotation, independent quality review, or declining the engagement."
    ],
    "workedExampleTitle": "Self-Review Threat",
    "workedExampleBody": "Preparing the client's financial statements and then auditing those same statements creates a severe self-review threat.",
    "practiceQuestion": "Holding shares in an audit client primarily creates which ethical threat?",
    "practiceOptions": [
      "Familiarity threat",
      "Self-interest threat",
      "Advocacy threat",
      "Intimidation threat"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "A direct financial interest in an audit client gives the auditor a personal financial stake in the outcome (Self-interest threat)."
  },
  {
    "id": "tx_principles",
    "category": "TAXATION",
    "title": "Principles of Taxation",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Adam Smith's canons of taxation, direct vs indirect taxes, and progressive, proportional, regressive systems.",
    "coreConcepts": [
      "Canons: Equity, Certainty, Convenience, Economy.",
      "Direct taxes (Income Tax, CIT) burden the payer directly; Indirect taxes (VAT, Customs) can be shifted to final consumers."
    ],
    "workedExampleTitle": "Progressive vs Regressive",
    "workedExampleBody": "PAYE personal income tax rates rise from 7% to 24% as income increases (Progressive). Flat VAT takes a higher share of a low earner's income (Regressive in incidence).",
    "practiceQuestion": "Which canon states that the time and manner of tax payment should be clear to the taxpayer?",
    "practiceOptions": [
      "Equity",
      "Certainty",
      "Economy",
      "Elasticity"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "The canon of Certainty requires tax amounts, timing, and payment procedures to be transparent and predictable."
  },
  {
    "id": "tx_pit",
    "category": "TAXATION",
    "title": "Personal Income Tax (PITA)",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Gross Income, Consolidated Relief Allowance (CRA), tax-exempt deductions (Pension, NHF, NHIS), and graduated tax bands.",
    "coreConcepts": [
      "CRA = Higher of ₦200,000 or 1% of Gross Income + 20% of Gross Income (per Nigerian PITA rules).",
      "Tax-exempt items: Pension (8%), NHF (2.5%), NHIS, Life Assurance."
    ],
    "workedExampleTitle": "Nigerian PITA Chargeable Income",
    "workedExampleBody": "Gross Income ₦3,000,000, Pension ₦240,000.\nCRA = ₦200,000 + 20%(₦3,000,000 - ₦240,000) = ₦752,000.\nChargeable Income = ₦3,000,000 - ₦240,000 - ₦752,000 = ₦2,008,000.",
    "practiceQuestion": "Under Nigerian PITA, the minimum fixed component of Consolidated Relief Allowance is the higher of 1% of Gross Income or:",
    "practiceOptions": [
      "₦100,000",
      "₦200,000",
      "₦250,000",
      "₦500,000"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "PITA sets the base CRA at the higher of ₦200,000 or 1% of Gross Income, plus 20% of Gross Income."
  },
  {
    "id": "tx_cit",
    "category": "TAXATION",
    "title": "Company Income Tax (CITA)",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Adjusted profit, disallowable expenses, capital allowances, Tertiary Education Tax, and Finance Act company size thresholds.",
    "coreConcepts": [
      "Small companies (Turnover <= ₦25m): 0% CIT rate.",
      "Medium companies (Turnover > ₦25m to < ₦100m): 20% CIT rate.",
      "Large companies (Turnover >= ₦100m): 30% CIT rate."
    ],
    "workedExampleTitle": "Adjusting Accounting Profit",
    "workedExampleBody": "Accounting Profit ₦12m + Depreciation (disallowed) ₦2m + Donations to unapproved club ₦0.5m = Adjusted Profit ₦14.5m -> Less Capital Allowances.",
    "practiceQuestion": "Under the Nigerian Finance Act, what CIT rate applies to a small company with annual turnover of ₦18 million?",
    "practiceOptions": [
      "30%",
      "20%",
      "10%",
      "0%"
    ],
    "correctOptionIndex": 3,
    "practiceExplanation": "Small companies with gross turnover of ₦25 million or less are exempt from Companies Income Tax (0%)."
  },
  {
    "id": "tx_vat",
    "category": "TAXATION",
    "title": "Value Added Tax (VAT)",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Output VAT vs Input VAT, 7.5% Nigerian VAT rate, exempt goods/services, and monthly remittance.",
    "coreConcepts": [
      "Net VAT Payable = Output VAT collected on sales - Recoverable Input VAT on goods for resale.",
      "Exempt items include basic food items, medical/pharmaceutical products, and educational books/materials."
    ],
    "workedExampleTitle": "Net VAT Payable",
    "workedExampleBody": "Taxable Sales = ₦2,000,000 -> Output VAT (7.5%) = ₦150,000.\nTaxable Resale Purchases = ₦1,200,000 -> Input VAT = ₦90,000.\nNet VAT Remittable to FIRS = ₦60,000.",
    "practiceQuestion": "What is the standard Value Added Tax (VAT) rate in Nigeria?",
    "practiceOptions": [
      "5.0%",
      "7.5%",
      "10.0%",
      "12.5%"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "The Finance Act increased Nigeria's standard VAT rate from 5% to 7.5%."
  },
  {
    "id": "tx_computation",
    "category": "TAXATION",
    "title": "Tax Computation & Capital Allowances",
    "levelHint": "400L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Initial and Annual Allowances on Qualifying Capital Expenditure (QCE) and balancing adjustments.",
    "coreConcepts": [
      "Depreciation is ALWAYS added back in tax computation and replaced by statutory Capital Allowances.",
      "Unabsorbed capital allowances can generally be carried forward against future assessable profits."
    ],
    "workedExampleTitle": "Capital Allowance Replacement",
    "workedExampleBody": "Plant purchased ₦10,000,000. Initial Allowance (50%) = ₦5,000,000; Annual Allowance (25% on ₦5m) = ₦1,250,000 -> Total CA = ₦6,250,000.",
    "practiceQuestion": "Why is accounting depreciation added back when computing taxable profit?",
    "practiceOptions": [
      "Depreciation is tax-exempt income",
      "Tax law uses statutory Capital Allowances instead of subjective accounting depreciation",
      "Depreciation is an indirect tax",
      "FIRS forbids owning machinery"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Tax statutes disallow accounting depreciation to prevent manipulation and substitute uniform Capital Allowance rates."
  },
  {
    "id": "tx_admin",
    "category": "TAXATION",
    "title": "Tax Administration",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 20,
    "summary": "FIRS, State IRS (SIRS), Joint Tax Board, filing deadlines, self-assessment, and penalties.",
    "coreConcepts": [
      "FIRS administers CIT, PPT, VAT, and Education Tax; SIRS administers PIT for individuals.",
      "CIT returns are due within 6 months of the accounting year-end."
    ],
    "workedExampleTitle": "Filing Timeline",
    "workedExampleBody": "Company with Dec 31 year-end must file audited accounts and CIT self-assessment with FIRS on or before June 30.",
    "practiceQuestion": "Which body administers Personal Income Tax for resident individuals in a Nigerian state?",
    "practiceOptions": [
      "FIRS",
      "State Internal Revenue Service (SIRS)",
      "Corporate Affairs Commission",
      "Central Bank"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "State Boards of Internal Revenue (SIRS) collect Personal Income Tax from resident individuals."
  },
  {
    "id": "tx_nigerian",
    "category": "TAXATION",
    "title": "Nigerian Taxation Highlights",
    "levelHint": "400L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Finance Act updates, Withholding Tax (WHT), Tertiary Education Tax (3%), and Stamp Duties.",
    "coreConcepts": [
      "Withholding Tax is an advance payment of income tax deducted at source (typically 5% or 10%).",
      "Tertiary Education Tax applies at 3% of Assessable Profit for medium/large Nigerian companies."
    ],
    "workedExampleTitle": "WHT Credit Note",
    "workedExampleBody": "Consultant bills ₦1,000,000; client deducts 10% WHT (₦100,000) and pays ₦900,000 net, remitting ₦100,000 to FIRS for a WHT Credit Note.",
    "practiceQuestion": "Withholding Tax (WHT) is best described as:",
    "practiceOptions": [
      "A completely separate extra tax with no offset",
      "An advance payment of income tax deducted at source",
      "A penalty for late filing",
      "An import duty"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "WHT deducted at source is an advance collection mechanism credited against the recipient's final tax liability."
  },
  {
    "id": "fm_tvm",
    "category": "FINANCIAL_MANAGEMENT",
    "title": "Time Value of Money",
    "levelHint": "200L / ICAN / ACCA",
    "estimatedMinutes": 25,
    "summary": "Compounding, discounting, annuities, perpetuities, and effective annual rate (EAR).",
    "coreConcepts": [
      "Future Value: FV = PV × (1 + r)^n; Present Value: PV = FV / (1 + r)^n.",
      "Perpetuity PV = Annual Cash Flow / r."
    ],
    "workedExampleTitle": "Discounting Future Sum",
    "workedExampleBody": "Receive ₦121,000 in 2 years at 10% discount rate:\nPV = ₦121,000 / (1.10)^2 = ₦121,000 / 1.21 = ₦100,000.",
    "practiceQuestion": "What is the Present Value of a perpetuity paying ₦50,000 annually at a 10% discount rate?",
    "practiceOptions": [
      "₦500,000",
      "₦50,000",
      "₦5,000",
      "₦450,000"
    ],
    "correctOptionIndex": 0,
    "practiceExplanation": "PV of Perpetuity = Cash Flow / r = ₦50,000 / 0.10 = ₦500,000."
  },
  {
    "id": "fm_appraisal",
    "category": "FINANCIAL_MANAGEMENT",
    "title": "Investment Appraisal",
    "levelHint": "300L / ACCA FM",
    "estimatedMinutes": 30,
    "summary": "Payback Period, Accounting Rate of Return (ARR), Net Present Value (NPV), and Internal Rate of Return (IRR).",
    "coreConcepts": [
      "Accept projects when NPV >= 0 or IRR > Cost of Capital.",
      "NPV directly measures the absolute wealth added to shareholders."
    ],
    "workedExampleTitle": "NPV Decision Rule",
    "workedExampleBody": "Outlay ₦1,000k; PV of future inflows at 12% = ₦1,140k -> NPV = +₦140k -> Accept project.",
    "practiceQuestion": "When mutually exclusive projects conflict between IRR and NPV rankings, which method should prevail?",
    "practiceOptions": [
      "Payback Period",
      "ARR",
      "NPV",
      "Accounting Profit"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "NPV measures absolute wealth maximization and assumes reinvestment at the realistic cost of capital."
  },
  {
    "id": "fm_working_cap",
    "category": "FINANCIAL_MANAGEMENT",
    "title": "Working Capital Management",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Cash operating cycle, receivables credit policy, Baumol/Miller-Orr cash models, and overtrading.",
    "coreConcepts": [
      "Cash Operating Cycle = Inventory Days + Receivable Days - Payable Days.",
      "Overtrading occurs when rapid sales growth outpaces long-term working capital finance."
    ],
    "workedExampleTitle": "Cash Cycle Calculation",
    "workedExampleBody": "Inventory Days = 45, Receivable Days = 50, Payable Days = 35 -> Cash Operating Cycle = 45 + 50 - 35 = 60 days.",
    "practiceQuestion": "Shortening the Cash Operating Cycle is achieved by:",
    "practiceOptions": [
      "Slowing down inventory turnover",
      "Extending customer credit terms",
      "Collecting receivables faster",
      "Paying suppliers earlier"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Faster receivable collection reduces Receivable Days and shortens the cash conversion cycle."
  },
  {
    "id": "fm_cap_struct",
    "category": "FINANCIAL_MANAGEMENT",
    "title": "Capital Structure",
    "levelHint": "400L / ACCA FM",
    "estimatedMinutes": 25,
    "summary": "Operating vs financial gearing, Traditional view, Modigliani-Miller (with/without tax), and Pecking Order theory.",
    "coreConcepts": [
      "Debt interest is tax-deductible, creating a valuable Tax Shield (MM with tax).",
      "Pecking Order: Internal Retained Earnings -> Debt -> New Equity."
    ],
    "workedExampleTitle": "Pecking Order Logic",
    "workedExampleBody": "Managers prefer internal funds first to avoid issue costs and negative signalling associated with issuing new shares.",
    "practiceQuestion": "According to Pecking Order Theory, which financing source is preferred first?",
    "practiceOptions": [
      "New ordinary shares",
      "Convertible bonds",
      "Retained earnings",
      "Bank overdraft"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Retained earnings avoid information asymmetry and flotation costs, placing them first in the pecking order."
  },
  {
    "id": "fm_wacc",
    "category": "FINANCIAL_MANAGEMENT",
    "title": "Cost of Capital (WACC)",
    "levelHint": "300L / ACCA FM",
    "estimatedMinutes": 25,
    "summary": "Cost of equity (CAPM & Dividend Growth Model), after-tax cost of debt, and Weighted Average Cost of Capital.",
    "coreConcepts": [
      "CAPM: Ke = Rf + β(Rm - Rf).",
      "After-tax Cost of Irredeemable Debt: Kd(1-T) = [Interest(1 - Tax)] / Market Price."
    ],
    "workedExampleTitle": "CAPM Calculation",
    "workedExampleBody": "Rf = 6%, Rm = 14%, Beta = 1.25 -> Ke = 6% + 1.25(14% - 6%) = 6% + 10% = 16%.",
    "practiceQuestion": "Why are market values preferred over book values when weighting WACC?",
    "practiceOptions": [
      "Book values are easier to calculate",
      "Market values reflect current opportunity costs of capital",
      "Tax authorities require book values",
      "Debt has no market value"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "WACC represents current marginal funding costs, which market capitalizations reflect accurately."
  },
  {
    "id": "fm_ratios",
    "category": "FINANCIAL_MANAGEMENT",
    "title": "Financial Ratios & Interpretation",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 25,
    "summary": "ROCE, EPS, P/E Ratio, Dividend Yield, Interest Cover, and Asset Turnover.",
    "coreConcepts": [
      "ROCE = PBIT / Capital Employed × 100.",
      "Interest Cover = PBIT / Finance Costs (measures safety of debt servicing)."
    ],
    "workedExampleTitle": "DuPont ROCE Decomposition",
    "workedExampleBody": "Operating Margin 12% × Asset Turnover 1.5x = ROCE 18%.",
    "practiceQuestion": "Which ratio best indicates a company's ability to pay annual loan interest from operating profits?",
    "practiceOptions": [
      "Quick ratio",
      "Interest cover",
      "Dividend yield",
      "Inventory days"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Interest Cover (PBIT / Interest Expense) shows how many times operating profit covers interest obligations."
  },
  {
    "id": "ot_public_sector",
    "category": "OTHER_SUBJECTS",
    "title": "Public Sector Accounting",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 25,
    "summary": "IPSAS accrual vs cash basis, Consolidated Revenue Fund (CRF), Votes, and Virement.",
    "coreConcepts": [
      "IPSAS (International Public Sector Accounting Standards) govern public sector reporting.",
      "Virement is the authorized transfer of funds between sub-heads within the same budget head."
    ],
    "workedExampleTitle": "CRF vs Development Fund",
    "workedExampleBody": "Recurrent revenues (taxes, statutory allocations) flow into the Consolidated Revenue Fund; capital project grants flow into the Capital Development Fund.",
    "practiceQuestion": "Which international standards govern accrual accounting for governments and public entities?",
    "practiceOptions": [
      "IFRS",
      "IPSAS",
      "ISA",
      "GAAP"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "IPSAS (International Public Sector Accounting Standards) are issued specifically for public sector entities."
  },
  {
    "id": "ot_govt_acc",
    "category": "OTHER_SUBJECTS",
    "title": "Government Accounting & Treasury",
    "levelHint": "300L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Treasury Single Account (TSA), Accountant-General vs Auditor-General, and Public Accounts Committee.",
    "coreConcepts": [
      "TSA consolidates all government cash balances into one central bank account for visibility and control.",
      "Accountant-General prepares government financial statements; Auditor-General audits them."
    ],
    "workedExampleTitle": "Legislative Oversight",
    "workedExampleBody": "Auditor-General submits audited reports to the National Assembly's Public Accounts Committee (PAC) for scrutiny.",
    "practiceQuestion": "Who is responsible for auditing federal government accounts and reporting to the legislature?",
    "practiceOptions": [
      "Accountant-General",
      "Auditor-General",
      "Minister of Finance",
      "CBN Governor"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "The Auditor-General is constitutionally mandated to audit public accounts independently."
  },
  {
    "id": "ot_ais",
    "category": "OTHER_SUBJECTS",
    "title": "Accounting Information Systems",
    "levelHint": "200L / 300L",
    "estimatedMinutes": 20,
    "summary": "Transaction cycles, ERP systems, general vs application controls, and audit trails.",
    "coreConcepts": [
      "AIS integrates people, procedures, software, and internal controls to convert raw events into financial reports.",
      "Input validation checks (range, completeness, check digit) prevent garbage-in-garbage-out."
    ],
    "workedExampleTitle": "Audit Trail",
    "workedExampleBody": "An unbroken digital log linking a summarised General Ledger balance back to individual source invoices and user timestamps.",
    "practiceQuestion": "Validating that an invoice quantity entered is positive rather than negative is an example of:",
    "practiceOptions": [
      "General IT control",
      "Application input control",
      "Physical safeguard",
      "Disaster recovery"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Validation rules embedded inside accounting software screens are application input controls."
  },
  {
    "id": "ot_biz_law",
    "category": "OTHER_SUBJECTS",
    "title": "Business Law",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Contract essentials, Agency, Sale of Goods, and CAMA company formation & directors' duties.",
    "coreConcepts": [
      "Valid contract requires Offer, Acceptance, Consideration, Intention to create legal relations, and Capacity.",
      "Under CAMA, an incorporated company has separate legal personality from its members."
    ],
    "workedExampleTitle": "Salomon v Salomon Principle",
    "workedExampleBody": "Once incorporated, a company owns its own assets and is liable for its own debts—shareholders' liability is normally limited to unpaid shares.",
    "practiceQuestion": "Which element is NOT essential to form a binding simple contract?",
    "practiceOptions": [
      "Offer and acceptance",
      "Valuable consideration",
      "Written notarized seal for every purchase",
      "Capacity to contract"
    ],
    "correctOptionIndex": 2,
    "practiceExplanation": "Simple contracts may be oral or written unless a specific statute (like land transfer) requires writing or a deed."
  },
  {
    "id": "ot_economics",
    "category": "OTHER_SUBJECTS",
    "title": "Economics for Accountants",
    "levelHint": "100L / ICAN",
    "estimatedMinutes": 20,
    "summary": "Elasticity of demand, market structures, GDP, inflation, monetary & fiscal policy.",
    "coreConcepts": [
      "Price Elasticity of Demand (PED) = % Change in Quantity Demanded / % Change in Price.",
      "Monetary policy adjusts interest rates & money supply; Fiscal policy adjusts government spending & taxation."
    ],
    "workedExampleTitle": "Revenue & Elasticity",
    "workedExampleBody": "When demand is price inelastic (|PED| < 1), raising price increases total revenue.",
    "practiceQuestion": "Raising central bank policy interest rates to curb inflation is an example of:",
    "practiceOptions": [
      "Fiscal policy",
      "Monetary policy",
      "Trade protection",
      "Price ceiling"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "Managing money supply and interest rates through the central bank is monetary policy."
  },
  {
    "id": "ot_quant",
    "category": "OTHER_SUBJECTS",
    "title": "Quantitative Techniques",
    "levelHint": "200L / ICAN",
    "estimatedMinutes": 25,
    "summary": "Linear programming, regression forecasting, probability, expected value, and learning curve.",
    "coreConcepts": [
      "Linear regression: Y = a + bX forecasts total cost at different output levels.",
      "Expected Value (EV) = Σ(Outcome × Probability)."
    ],
    "workedExampleTitle": "Expected Value Example",
    "workedExampleBody": "60% chance of ₦500k profit + 40% chance of ₦100k profit -> EV = 0.6(500k) + 0.4(100k) = ₦340k.",
    "practiceQuestion": "Expected Value (EV) is most helpful for decision-makers who are:",
    "practiceOptions": [
      "Risk-neutral over repeated decisions",
      "Strictly risk-averse",
      "Ignoring probabilities",
      "Using sunk costs"
    ],
    "correctOptionIndex": 0,
    "practiceExplanation": "EV represents the long-run weighted average outcome, assuming risk neutrality."
  },
  {
    "id": "ot_corp_reporting",
    "category": "OTHER_SUBJECTS",
    "title": "Corporate Reporting",
    "levelHint": "400L / ICAN / ACCA",
    "estimatedMinutes": 30,
    "summary": "Consolidated Statement of Financial Position, goodwill, non-controlling interest, and intra-group eliminations.",
    "coreConcepts": [
      "Goodwill = Consideration Transferred + NCI at Acquisition - Fair Value of Net Assets Acquired.",
      "Unrealized profit (PUP) on intra-group inventory must be eliminated from consolidated inventory and group profit."
    ],
    "workedExampleTitle": "Goodwill Calculation",
    "workedExampleBody": "Parent pays ₦900m for 80% of Sub; Fair value of NCI = ₦200m; Sub Net Assets at acquisition = ₦950m.\nGoodwill = 900 + 200 - 950 = ₦150m.",
    "practiceQuestion": "Intra-group sales and receivables between Parent and Subsidiary at year-end must be:",
    "practiceOptions": [
      "Doubled in consolidated statements",
      "Eliminated in full on consolidation",
      "Disclosed as goodwill",
      "Treated as other income"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "A group cannot owe money to itself or earn revenue from itself, so intra-group balances are cancelled in full."
  },
  {
    "id": "ot_ifrs",
    "category": "OTHER_SUBJECTS",
    "title": "Financial Reporting Standards (IFRS)",
    "levelHint": "300L / 400L / ACCA",
    "estimatedMinutes": 30,
    "summary": "IFRS 15 Revenue (5-step model), IFRS 16 Leases (ROU asset & lease liability), IAS 36 Impairment, IAS 37 Provisions.",
    "coreConcepts": [
      "IFRS 15: Identify contract -> performance obligations -> transaction price -> allocate -> recognize when satisfied.",
      "IAS 36: Recoverable Amount = Higher of Fair Value Less Costs of Disposal and Value in Use.",
      "IAS 37: Recognize a Provision when a present obligation is probable and reliably measurable."
    ],
    "workedExampleTitle": "IAS 36 Impairment Test",
    "workedExampleBody": "Carrying Amount = ₦50m; Fair Value less costs = ₦42m; Value in Use = ₦45m.\nRecoverable Amount = ₦45m -> Impairment Loss = ₦5m (Dr P&L).",
    "practiceQuestion": "Under IAS 36, an asset's Recoverable Amount is defined as:",
    "practiceOptions": [
      "Historical cost less depreciation",
      "Higher of Fair Value less costs of disposal and Value in Use",
      "Lower of Cost and NRV",
      "Replacement cost"
    ],
    "correctOptionIndex": 1,
    "practiceExplanation": "IAS 36 defines Recoverable Amount as the higher of an asset's fair value less costs of disposal and its value in use."
  }
]

export const baselineExamQuestions: ExamQuestion[] = [
  {
    "id": "curated_1",
    "questionType": "MCQ",
    "prompt": "A sole trader's capital at start of year was ₦420,000 and at year-end was ₦560,000. Drawings during the year were ₦85,000 and additional capital introduced was ₦50,000. What was the net profit for the year?",
    "options": [
      "₦105,000",
      "₦175,000",
      "₦195,000",
      "₦275,000"
    ],
    "correctOptionIndex": 1,
    "modelAnswer": "₦175,000",
    "explanation": "Closing Capital (560k) = Opening Capital (420k) + Profit + Capital Introduced (50k) - Drawings (85k). Profit = 560k - 420k - 50k + 85k = ₦175,000.",
    "isAiGenerated": false
  },
  {
    "id": "curated_2",
    "questionType": "MCQ",
    "prompt": "Under IAS 2 Inventories, inventory should be measured at:",
    "options": [
      "Selling price only",
      "Historical cost only",
      "Lower of cost and net realisable value (NRV)",
      "Higher of cost and replacement value"
    ],
    "correctOptionIndex": 2,
    "modelAnswer": "Lower of cost and net realisable value (NRV)",
    "explanation": "IAS 2 requires inventories to be valued at the lower of cost and NRV in line with prudence so assets are not carried above expected recoverable proceeds.",
    "isAiGenerated": false
  },
  {
    "id": "curated_3",
    "questionType": "MCQ",
    "prompt": "A machine costs ₦1,000,000 with estimated residual value ₦100,000 and useful life 5 years. What is the carrying amount at the end of Year 2 using straight-line depreciation?",
    "options": [
      "₦640,000",
      "₦600,000",
      "₦820,000",
      "₦720,000"
    ],
    "correctOptionIndex": 0,
    "modelAnswer": "₦640,000",
    "explanation": "Annual depreciation = (1,000,000 - 100,000)/5 = ₦180,000/year. After 2 years, accumulated dep = ₦360,000 -> NBV = 1,000,000 - 360,000 = ₦640,000.",
    "isAiGenerated": false
  },
  {
    "id": "curated_4",
    "questionType": "MCQ",
    "prompt": "When production exceeds sales during an accounting period, absorption costing profit compared to marginal costing profit is:",
    "options": [
      "Lower",
      "Higher",
      "Always zero",
      "Identical"
    ],
    "correctOptionIndex": 1,
    "modelAnswer": "Higher",
    "explanation": "Closing inventory rises, carrying forward part of fixed production overhead into the next period instead of expensing it immediately.",
    "isAiGenerated": false
  },
  {
    "id": "curated_5",
    "questionType": "MCQ",
    "prompt": "Which of the following causes an Adverse Labour Efficiency Variance?",
    "options": [
      "Workers worked fewer hours than standard",
      "Wage rates increased unexpectedly",
      "Workers took more hours than standard for actual output",
      "Material prices fell"
    ],
    "correctOptionIndex": 2,
    "modelAnswer": "Workers took more hours than standard for actual output",
    "explanation": "Labour Efficiency Variance = (Standard Hours for actual output - Actual Hours Worked) × Standard Rate. Taking longer produces an adverse variance.",
    "isAiGenerated": false
  }
]

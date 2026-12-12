export type SubjectCategory =
  | "FINANCIAL_ACCOUNTING"
  | "COST_MANAGEMENT"
  | "AUDITING"
  | "TAXATION"
  | "FINANCIAL_MANAGEMENT"
  | "OTHER_SUBJECTS"

export interface LessonTopic {
  id: string
  category: SubjectCategory
  title: string
  levelHint: string
  estimatedMinutes: number
  summary: string
  coreConcepts: string[]
  workedExampleTitle: string
  workedExampleBody: string
  practiceQuestion: string
  practiceOptions: string[]
  correctOptionIndex: number
  practiceExplanation: string
}

export interface ExamQuestion {
  id: string
  questionType: "MCQ" | "THEORY" | "CALCULATION" | string
  prompt: string
  options: string[]
  correctOptionIndex: number
  modelAnswer: string
  explanation: string
  isAiGenerated: boolean
}

export const SUBJECT_CATEGORIES: Record<SubjectCategory, { title: string; subtitle: string }> = {
  FINANCIAL_ACCOUNTING: { title: "Financial Accounting", subtitle: "Double entry, IFRS statements & adjustments" },
  COST_MANAGEMENT: { title: "Cost & Management Accounting", subtitle: "Costing, budgeting, variances & decisions" },
  AUDITING: { title: "Auditing & Assurance", subtitle: "Controls, risk, evidence & audit reports" },
  TAXATION: { title: "Taxation", subtitle: "Personal, corporate, VAT & Nigerian tax law" },
  FINANCIAL_MANAGEMENT: { title: "Financial Management", subtitle: "TVM, NPV, WACC, capital & ratios" },
  OTHER_SUBJECTS: { title: "Other Subjects", subtitle: "Public sector, AIS, business law & IFRS" },
}

export const ACADEMIC_LEVELS = [
  "Secondary School / WAEC",
  "University Undergraduate",
  "Polytechnic (ND / HND)",
  "College of Education",
  "Professional (ICAN / ACCA)",
] as const

export type AcademicLevel = (typeof ACADEMIC_LEVELS)[number]

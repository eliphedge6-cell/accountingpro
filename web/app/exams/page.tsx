import type { Metadata } from "next"
import { PageHeader } from "@/components/ui"
import { baselineExamQuestions } from "@/lib/curriculum"
import { ExamCentre } from "./exam-centre"

export const metadata: Metadata = { title: "Exam Centre" }

export default function ExamsPage() {
  return (
    <>
      <PageHeader
        eyebrow="Exam Centre"
        title="Practise like it's exam day"
        description="Generate practice papers modelled on WAEC, University, Polytechnic, ICAN and ACCA exams. Multiple-choice questions are marked instantly; written answers are marked by the AI examiner."
      />
      <ExamCentre initialQuestions={baselineExamQuestions} />
    </>
  )
}

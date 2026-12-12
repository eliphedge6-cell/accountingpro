import type { Metadata } from "next"
import { Suspense } from "react"
import { TutorChat } from "./tutor-chat"
import { PageHeader } from "@/components/ui"

export const metadata: Metadata = { title: "AI Tutor" }

export default function TutorPage() {
  return (
    <>
      <PageHeader
        eyebrow="AI Tutor"
        title="Ask your accounting lecturer"
        description="Get step-by-step explanations with the double-entry logic, the relevant IFRS/IAS or tax rule, and a worked example."
      />
      <Suspense>
        <TutorChat />
      </Suspense>
    </>
  )
}

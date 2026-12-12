import type { Metadata } from "next"
import { ChatPanel } from "@/components/chat-panel"
import { PageHeader } from "@/components/ui"

export const metadata: Metadata = { title: "Document Solver" }

export default function SolverPage() {
  return (
    <>
      <PageHeader
        eyebrow="Toolkit"
        title="Document solver"
        description="Upload a photo of an assignment, past question or financial statement. The tutor transcribes the figures and solves it step by step."
      />
      <ChatPanel
        mode="solver"
        suggestions={[
          "A trial balance doesn't agree by ₦4,500. List the errors that would cause this and how a suspense account clears them.",
          "Prepare a sales ledger control account from: opening debtors ₦250,000, credit sales ₦1,200,000, receipts ₦980,000, discounts allowed ₦15,000, bad debts ₦8,000.",
        ]}
        placeholder="Attach images, add any instructions, then send…"
        emptyTitle="Upload your question"
        emptyDescription="Use the image button to attach PNG or JPEG photos, or paste the question as text."
      />
    </>
  )
}

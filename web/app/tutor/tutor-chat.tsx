"use client"

import { useSearchParams } from "next/navigation"
import { ChatPanel } from "@/components/chat-panel"

const SUGGESTIONS = [
  "Explain the difference between capital and revenue expenditure with examples.",
  "How do I treat accrued expenses and prepayments in the final accounts?",
  "Walk me through preparing a bank reconciliation statement.",
  "What is deferred tax under IAS 12, in simple terms?",
]

export function TutorChat() {
  const searchParams = useSearchParams()
  const q = searchParams.get("q")?.slice(0, 500) ?? undefined
  return (
    <ChatPanel
      mode="tutor"
      initialPrompt={q}
      suggestions={SUGGESTIONS}
      placeholder="Ask any accounting question…"
      emptyTitle="Hello, I'm your AccountPro tutor."
      emptyDescription="Pick a question below or type your own."
    />
  )
}

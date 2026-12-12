"use client"

import { useState } from "react"
import { useCompletion } from "@ai-sdk/react"
import { Sparkles } from "lucide-react"
import { ErrorNote, Markdown, buttonPrimary, inputBase, labelBase } from "../ui"

export function JournalGenerator({ currency }: { currency: string }) {
  const [transaction, setTransaction] = useState(
    "Bought office furniture worth 450,000 on credit from Adeyemi Furnitures Ltd.",
  )
  const { completion, complete, isLoading, error } = useCompletion({ api: "/api/generate" })

  return (
    <form
      className="flex flex-col gap-4"
      onSubmit={(e) => {
        e.preventDefault()
        if (transaction.trim()) complete(transaction.trim(), { body: { task: "journal", currency } })
      }}
    >
      <div className="flex flex-col gap-1.5">
        <label htmlFor="journal-tx" className={labelBase}>
          Describe the transaction
        </label>
        <textarea
          id="journal-tx"
          rows={3}
          maxLength={2000}
          className={`${inputBase} resize-y`}
          value={transaction}
          onChange={(e) => setTransaction(e.target.value)}
        />
      </div>
      <button type="submit" className={`${buttonPrimary} self-start`} disabled={isLoading || !transaction.trim()}>
        <Sparkles className="size-4" aria-hidden="true" />
        {isLoading ? "Preparing entry…" : "Prepare journal entry"}
      </button>
      {error ? <ErrorNote>Could not prepare the entry. Please try again.</ErrorNote> : null}
      {completion ? (
        <div aria-live="polite" className="rounded-xl border border-border bg-background p-4">
          <Markdown>{completion}</Markdown>
        </div>
      ) : null}
    </form>
  )
}

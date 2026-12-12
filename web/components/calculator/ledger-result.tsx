"use client"

import { useState } from "react"
import { useCompletion } from "@ai-sdk/react"
import { Sparkles } from "lucide-react"
import type { CalculatorResult } from "@/lib/calculator"
import { ErrorNote, Markdown, buttonGold, inputBase } from "../ui"

export function LedgerResult({ result }: { result: CalculatorResult }) {
  const [question, setQuestion] = useState("")
  const { completion, complete, isLoading, error } = useCompletion({ api: "/api/generate" })

  return (
    <section aria-labelledby="result-title" className="overflow-hidden rounded-2xl border border-border bg-card">
      <header className="flex flex-col gap-1 border-b-2 border-primary bg-muted px-5 py-4">
        <p className="text-xs font-semibold uppercase tracking-widest text-accent">Verified working</p>
        <h3 id="result-title" className="font-serif text-xl font-bold text-primary">
          {result.title}
        </h3>
      </header>

      <div className="flex flex-col gap-6 p-5 md:p-6">
        <div className="flex flex-col gap-2">
          <h4 className="text-sm font-bold uppercase tracking-wide text-muted-foreground">Given</h4>
          <ul className="flex flex-col gap-1 text-sm leading-relaxed tabular-nums">
            {result.givenInformation.map((g) => (
              <li key={g}>{g}</li>
            ))}
          </ul>
        </div>

        <div className="flex flex-col gap-2">
          <h4 className="text-sm font-bold uppercase tracking-wide text-muted-foreground">Formula</h4>
          <p className="rounded-lg bg-muted px-3 py-2 text-sm font-medium leading-relaxed text-primary">{result.formula}</p>
        </div>

        <div className="flex flex-col gap-2">
          <h4 className="text-sm font-bold uppercase tracking-wide text-muted-foreground">Step by step</h4>
          <ol className="ledger-paper flex flex-col text-sm tabular-nums">
            {result.stepByStep.map((s, i) => (
              <li key={s} className="flex min-h-10 items-center gap-3 py-1 leading-snug">
                <span className="w-6 shrink-0 text-right font-semibold text-accent">{i + 1}.</span>
                <span>{s}</span>
              </li>
            ))}
          </ol>
        </div>

        <div className="flex flex-col gap-1 rounded-xl border-2 border-primary px-4 py-3">
          <span className="text-xs font-bold uppercase tracking-widest text-muted-foreground">Answer</span>
          <span className="text-pretty font-serif text-xl font-bold tabular-nums text-primary">{result.finalAnswer}</span>
        </div>

        {result.journalRows?.length ? (
          <div className="flex flex-col gap-2 overflow-x-auto">
            <h4 className="text-sm font-bold uppercase tracking-wide text-muted-foreground">Ledger entries</h4>
            <table className="w-full min-w-96 text-sm tabular-nums">
              <thead>
                <tr className="border-b-2 border-primary text-left text-primary">
                  <th className="py-2 pr-3 font-bold">Account</th>
                  <th className="py-2 pr-3 text-right font-bold">Dr</th>
                  <th className="py-2 text-right font-bold">Cr</th>
                </tr>
              </thead>
              <tbody>
                {result.journalRows.map((r) => (
                  <tr key={r.account} className="border-b border-border">
                    <td className="py-2 pr-3">{r.account}</td>
                    <td className="py-2 pr-3 text-right">{r.debit}</td>
                    <td className="py-2 text-right">{r.credit}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : null}

        <p className="text-sm leading-relaxed text-muted-foreground">{result.explanation}</p>

        <form
          className="flex flex-col gap-3 border-t border-border pt-5"
          onSubmit={(e) => {
            e.preventDefault()
            const q = question.trim() || "Explain this calculation as if I am seeing it for the first time."
            complete(q, {
              body: {
                task: "explain",
                calculation: {
                  title: result.title,
                  givenInformation: result.givenInformation,
                  formula: result.formula,
                  stepByStep: result.stepByStep,
                  finalAnswer: result.finalAnswer,
                },
              },
            })
          }}
        >
          <label htmlFor="explain-q" className="text-sm font-semibold text-foreground">
            Ask the tutor about this result
          </label>
          <div className="flex flex-col gap-2 sm:flex-row">
            <input
              id="explain-q"
              className={inputBase}
              maxLength={1000}
              value={question}
              placeholder="e.g. Why is closing inventory deducted?"
              onChange={(e) => setQuestion(e.target.value)}
            />
            <button type="submit" className={`${buttonGold} shrink-0`} disabled={isLoading}>
              <Sparkles className="size-4" aria-hidden="true" />
              {isLoading ? "Explaining…" : "Explain"}
            </button>
          </div>
          {error ? <ErrorNote>Could not get an explanation. Please try again.</ErrorNote> : null}
          {completion ? (
            <div aria-live="polite" className="rounded-xl bg-muted p-4">
              <Markdown>{completion}</Markdown>
            </div>
          ) : null}
        </form>
      </div>
    </section>
  )
}

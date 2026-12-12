"use client"

import { useState } from "react"
import { useCompletion } from "@ai-sdk/react"
import { Sparkles } from "lucide-react"
import { LevelSelect } from "@/components/level-select"
import { ErrorNote, Markdown, buttonPrimary, inputBase, labelBase } from "@/components/ui"
import { SUBJECT_CATEGORIES, type AcademicLevel } from "@/lib/types"

const MODES = ["Lecture Notes", "Summary", "Revision Sheet", "Exam Tips"] as const

export function NotesGenerator() {
  const [level, setLevel] = useState<AcademicLevel>("University Undergraduate")
  const [subject, setSubject] = useState(SUBJECT_CATEGORIES.FINANCIAL_ACCOUNTING.title)
  const [topic, setTopic] = useState("")
  const [mode, setMode] = useState<(typeof MODES)[number]>("Lecture Notes")
  const { completion, complete, isLoading, error, stop } = useCompletion({ api: "/api/generate" })

  return (
    <div className="flex flex-col gap-6">
      <form
        className="flex flex-col gap-5 rounded-2xl border border-border bg-card p-5 md:p-6"
        onSubmit={(e) => {
          e.preventDefault()
          if (topic.trim()) complete(topic.trim(), { body: { task: "notes", subject, mode, level } })
        }}
      >
        <LevelSelect value={level} onChange={setLevel} />
        <div className="grid gap-4 sm:grid-cols-2">
          <div className="flex flex-col gap-1.5">
            <label htmlFor="notes-subject" className={labelBase}>
              Subject
            </label>
            <select id="notes-subject" className={inputBase} value={subject} onChange={(e) => setSubject(e.target.value)}>
              {Object.values(SUBJECT_CATEGORIES).map((s) => (
                <option key={s.title}>{s.title}</option>
              ))}
            </select>
          </div>
          <div className="flex flex-col gap-1.5">
            <label htmlFor="notes-topic" className={labelBase}>
              Topic
            </label>
            <input
              id="notes-topic"
              required
              maxLength={300}
              className={inputBase}
              placeholder="e.g. Partnership admission and goodwill"
              value={topic}
              onChange={(e) => setTopic(e.target.value)}
            />
          </div>
        </div>
        <fieldset className="flex flex-col gap-2">
          <legend className={`${labelBase} pb-2`}>Format</legend>
          <div className="flex flex-wrap gap-2">
            {MODES.map((m) => (
              <button
                key={m}
                type="button"
                aria-pressed={mode === m}
                onClick={() => setMode(m)}
                className={`rounded-full border px-3 py-1.5 text-sm font-medium ${
                  mode === m ? "border-primary bg-primary text-primary-foreground" : "border-border bg-background"
                }`}
              >
                {m}
              </button>
            ))}
          </div>
        </fieldset>
        <div className="flex gap-2">
          <button type="submit" className={buttonPrimary} disabled={isLoading || !topic.trim()}>
            <Sparkles className="size-4" aria-hidden="true" />
            {isLoading ? "Writing notes…" : `Generate ${mode.toLowerCase()}`}
          </button>
          {isLoading ? (
            <button type="button" onClick={stop} className="text-sm font-semibold text-muted-foreground underline underline-offset-4">
              Stop
            </button>
          ) : null}
        </div>
      </form>

      {error ? <ErrorNote>Could not generate notes. Please try again.</ErrorNote> : null}
      {completion ? (
        <article aria-live="polite" className="rounded-2xl border border-border bg-card p-5 md:p-8">
          <Markdown>{completion}</Markdown>
        </article>
      ) : null}
    </div>
  )
}

"use client"

import { useState } from "react"
import Image from "next/image"
import { useCompletion } from "@ai-sdk/react"
import { Sparkles } from "lucide-react"
import { PracticeQuestion } from "@/components/practice-question"
import { ErrorNote, Markdown, buttonGold, buttonOutline, buttonPrimary, inputBase, labelBase } from "@/components/ui"
import type { ExamQuestion } from "@/lib/types"

const EXAM_BODIES = ["WAEC / NECO", "University", "Polytechnic", "College of Education", "ICAN", "ACCA"] as const
const MODES = ["Mixed", "Multiple Choice", "Theory", "Calculation"] as const

function WrittenQuestion({ q }: { q: ExamQuestion }) {
  const [answer, setAnswer] = useState("")
  const [showModel, setShowModel] = useState(false)
  const { completion, complete, isLoading, error } = useCompletion({ api: "/api/generate" })
  const id = `answer-${q.id}`

  return (
    <div className="flex flex-col gap-4">
      <p className="whitespace-pre-line text-pretty font-medium leading-relaxed tabular-nums text-foreground">{q.prompt}</p>
      <label htmlFor={id} className="sr-only">
        Your answer
      </label>
      <textarea
        id={id}
        rows={5}
        maxLength={6000}
        className={`${inputBase} resize-y`}
        placeholder="Write your answer and working here…"
        value={answer}
        onChange={(e) => setAnswer(e.target.value)}
      />
      <div className="flex flex-wrap gap-2">
        <button
          type="button"
          className={buttonPrimary}
          disabled={isLoading || !answer.trim()}
          onClick={() => complete(answer.trim(), { body: { task: "grade", question: q.prompt, modelAnswer: q.modelAnswer } })}
        >
          <Sparkles className="size-4" aria-hidden="true" />
          {isLoading ? "Marking…" : "Mark my answer"}
        </button>
        <button type="button" className={buttonOutline} aria-expanded={showModel} onClick={() => setShowModel((s) => !s)}>
          {showModel ? "Hide model answer" : "Show model answer"}
        </button>
      </div>
      {error ? <ErrorNote>Could not mark your answer. Please try again.</ErrorNote> : null}
      {completion ? (
        <div aria-live="polite" className="rounded-xl border border-accent/40 bg-background p-4">
          <Markdown>{completion}</Markdown>
        </div>
      ) : null}
      {showModel ? (
        <div className="flex flex-col gap-2 rounded-xl bg-muted p-4 text-sm leading-relaxed">
          <p className="font-semibold text-primary">Model answer</p>
          <p className="whitespace-pre-line tabular-nums">{q.modelAnswer}</p>
          {q.explanation ? <p className="whitespace-pre-line text-muted-foreground">{q.explanation}</p> : null}
        </div>
      ) : null}
    </div>
  )
}

export function ExamCentre({ initialQuestions }: { initialQuestions: ExamQuestion[] }) {
  const [examBody, setExamBody] = useState<(typeof EXAM_BODIES)[number]>("University")
  const [course, setCourse] = useState("Financial Accounting")
  const [topic, setTopic] = useState("")
  const [mode, setMode] = useState<(typeof MODES)[number]>("Mixed")
  const [count, setCount] = useState(5)
  const [questions, setQuestions] = useState(initialQuestions)
  const [paperLabel, setPaperLabel] = useState("Curated practice set")
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function generate() {
    setLoading(true)
    setError(null)
    try {
      const res = await fetch("/api/exam", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ examBody, course, topic, mode, count }),
      })
      const data = (await res.json()) as { questions?: ExamQuestion[]; error?: string }
      if (!res.ok || !data.questions) throw new Error(data.error ?? "Generation failed")
      setQuestions(data.questions)
      setPaperLabel(`${examBody} · ${course}${topic ? ` · ${topic}` : ""}`)
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not generate questions. Please try again.")
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex flex-col gap-8">
      <form
        className="grid overflow-hidden rounded-2xl border border-border bg-card md:grid-cols-[1fr_16rem]"
        onSubmit={(e) => {
          e.preventDefault()
          generate()
        }}
      >
        <div className="flex flex-col gap-4 p-5 md:p-6">
          <h2 className="font-serif text-xl font-bold text-primary">Set a practice paper</h2>
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="flex flex-col gap-1.5">
              <label htmlFor="exam-body" className={labelBase}>
                Exam body
              </label>
              <select id="exam-body" className={inputBase} value={examBody} onChange={(e) => setExamBody(e.target.value as typeof examBody)}>
                {EXAM_BODIES.map((b) => (
                  <option key={b}>{b}</option>
                ))}
              </select>
            </div>
            <div className="flex flex-col gap-1.5">
              <label htmlFor="exam-course" className={labelBase}>
                Course
              </label>
              <input id="exam-course" required maxLength={120} className={inputBase} value={course} onChange={(e) => setCourse(e.target.value)} />
            </div>
            <div className="flex flex-col gap-1.5">
              <label htmlFor="exam-topic" className={labelBase}>
                Topic focus <span className="text-muted-foreground">(optional)</span>
              </label>
              <input
                id="exam-topic"
                maxLength={200}
                className={inputBase}
                placeholder="e.g. Depreciation"
                value={topic}
                onChange={(e) => setTopic(e.target.value)}
              />
            </div>
            <div className="flex flex-col gap-1.5">
              <label htmlFor="exam-count" className={labelBase}>
                Questions
              </label>
              <select id="exam-count" className={inputBase} value={count} onChange={(e) => setCount(Number(e.target.value))}>
                {[3, 5, 8, 10].map((n) => (
                  <option key={n} value={n}>
                    {n}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="flex flex-wrap gap-2" role="group" aria-label="Question type">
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
          <button type="submit" className={`${buttonGold} self-start`} disabled={loading}>
            <Sparkles className="size-4" aria-hidden="true" />
            {loading ? "Setting your paper…" : "Generate AI paper"}
          </button>
          {error ? <ErrorNote>{error}</ErrorNote> : null}
        </div>
        <div className="relative hidden md:block">
          <Image src="/images/img_exam_banner.jpg" alt="" fill sizes="16rem" className="object-cover" />
        </div>
      </form>

      <section aria-labelledby="paper-h" className="flex flex-col gap-4">
        <div className="flex flex-col gap-1 border-b-2 border-primary pb-3">
          <h2 id="paper-h" className="font-serif text-2xl font-bold text-primary">
            {paperLabel}
          </h2>
          <p className="text-sm text-muted-foreground">
            {questions.some((q) => q.isAiGenerated)
              ? "Original AI-generated practice questions — not official past papers."
              : "Hand-picked questions to warm up with."}
          </p>
        </div>
        <ol className="flex flex-col gap-4">
          {questions.map((q, i) => (
            <li key={`${paperLabel}-${q.id}`} className="flex flex-col gap-3 rounded-2xl border border-border bg-card p-5 md:p-6">
              <div className="flex items-center justify-between gap-2">
                <span className="font-serif text-lg font-bold text-primary">Question {i + 1}</span>
                <span className="rounded-full bg-muted px-3 py-1 text-xs font-semibold text-muted-foreground">{q.questionType}</span>
              </div>
              {q.questionType === "MCQ" && q.options.length > 1 ? (
                <PracticeQuestion question={q.prompt} options={q.options} correctIndex={q.correctOptionIndex} explanation={q.explanation} />
              ) : (
                <WrittenQuestion q={q} />
              )}
            </li>
          ))}
        </ol>
      </section>
    </div>
  )
}

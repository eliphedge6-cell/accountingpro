import Image from "next/image"
import Link from "next/link"
import { ArrowRight, Calculator, FileScan, GraduationCap, MessageSquareText, NotebookPen } from "lucide-react"
import { PracticeQuestion } from "@/components/practice-question"
import { buttonGold } from "@/components/ui"
import { allLessons, baselineExamQuestions } from "@/lib/curriculum"
import { SUBJECT_CATEGORIES, type SubjectCategory } from "@/lib/types"

const TOOLS = [
  { href: "/tutor", label: "Ask the AI Tutor", description: "Step-by-step answers with double-entry logic", icon: MessageSquareText },
  { href: "/calculator", label: "Accounting Calculator", description: "Depreciation, ratios, NPV and more", icon: Calculator },
  { href: "/exams", label: "Exam Centre", description: "AI practice papers with marking guides", icon: GraduationCap },
  { href: "/notes", label: "AI Lecture Notes", description: "Notes, summaries and revision sheets", icon: NotebookPen },
  { href: "/solver", label: "Document Solver", description: "Upload a question, get the full working", icon: FileScan },
]

export default function DashboardPage() {
  const nextLesson = allLessons[0]
  const daily = baselineExamQuestions[0]
  const counts = allLessons.reduce<Record<string, number>>((acc, l) => {
    acc[l.category] = (acc[l.category] ?? 0) + 1
    return acc
  }, {})

  return (
    <div className="flex flex-col gap-10">
      <section className="overflow-hidden rounded-2xl border border-accent/40 bg-primary text-primary-foreground">
        <div className="grid md:grid-cols-2">
          <div className="flex flex-col gap-4 p-6 md:p-8">
            <span className="self-start rounded-full bg-accent px-3 py-1 text-xs font-bold uppercase tracking-wider text-accent-foreground">
              Start here
            </span>
            <h1 className="text-balance font-serif text-3xl font-bold leading-tight md:text-4xl">
              Master accounting, one ledger at a time.
            </h1>
            <p className="text-pretty leading-relaxed text-primary-foreground/80">
              Next up: <strong className="text-primary-foreground">{nextLesson.title}</strong> — {nextLesson.summary}
            </p>
            <div className="flex flex-wrap gap-3 pt-2">
              <Link href={`/courses/${nextLesson.id}`} className={buttonGold}>
                Continue learning
                <ArrowRight className="size-4" aria-hidden="true" />
              </Link>
              <Link
                href="/tutor"
                className="inline-flex items-center justify-center rounded-lg border border-primary-foreground/30 px-4 py-2.5 text-sm font-semibold transition-colors hover:bg-primary-foreground/10"
              >
                Ask the tutor
              </Link>
            </div>
          </div>
          <div className="relative min-h-48 md:min-h-full">
            <Image
              src="/images/img_hero_ledger.jpg"
              alt="Open accounting ledger with a rising chart, gold coins and a fountain pen"
              fill
              priority
              sizes="(min-width: 768px) 40vw, 100vw"
              className="object-cover"
            />
          </div>
        </div>
      </section>

      <section aria-labelledby="tools-heading" className="flex flex-col gap-4">
        <h2 id="tools-heading" className="font-serif text-2xl font-bold text-primary">
          Your toolkit
        </h2>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {TOOLS.map((tool) => {
            const Icon = tool.icon
            return (
              <Link
                key={tool.href}
                href={tool.href}
                className="group flex items-start gap-4 rounded-xl border border-border bg-card p-4 transition-colors hover:border-primary"
              >
                <span className="flex size-11 shrink-0 items-center justify-center rounded-lg bg-muted text-primary">
                  <Icon className="size-5" aria-hidden="true" />
                </span>
                <span className="flex flex-col gap-1">
                  <span className="font-semibold text-foreground group-hover:text-primary">{tool.label}</span>
                  <span className="text-sm leading-relaxed text-muted-foreground">{tool.description}</span>
                </span>
              </Link>
            )
          })}
        </div>
      </section>

      <div className="grid gap-6 lg:grid-cols-5">
        <section aria-labelledby="daily-heading" className="flex flex-col gap-4 rounded-2xl border border-border bg-card p-6 lg:col-span-3">
          <div className="flex items-center justify-between gap-2">
            <h2 id="daily-heading" className="font-serif text-xl font-bold text-primary">
              Daily practice
            </h2>
            <span className="rounded-full bg-muted px-3 py-1 text-xs font-semibold text-muted-foreground">MCQ</span>
          </div>
          <PracticeQuestion
            question={daily.prompt}
            options={daily.options}
            correctIndex={daily.correctOptionIndex}
            explanation={daily.explanation}
          />
        </section>

        <section aria-labelledby="subjects-heading" className="flex flex-col gap-4 lg:col-span-2">
          <h2 id="subjects-heading" className="font-serif text-xl font-bold text-primary">
            Subjects
          </h2>
          <ul className="flex flex-col divide-y divide-border rounded-2xl border border-border bg-card">
            {(Object.keys(SUBJECT_CATEGORIES) as SubjectCategory[]).map((key) => (
              <li key={key}>
                <Link href={`/courses#${key}`} className="flex items-center justify-between gap-3 px-4 py-3 hover:bg-muted">
                  <span className="flex flex-col">
                    <span className="text-sm font-semibold text-foreground">{SUBJECT_CATEGORIES[key].title}</span>
                    <span className="text-xs text-muted-foreground">{SUBJECT_CATEGORIES[key].subtitle}</span>
                  </span>
                  <span className="text-sm font-semibold tabular-nums text-primary">{counts[key] ?? 0}</span>
                </Link>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </div>
  )
}

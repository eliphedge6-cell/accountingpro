import type { Metadata } from "next"
import Link from "next/link"
import { notFound } from "next/navigation"
import { Suspense } from "react"
import { ArrowLeft, ArrowRight, Clock, MessageSquareText } from "lucide-react"
import { PracticeQuestion } from "@/components/practice-question"
import { buttonOutline, buttonPrimary } from "@/components/ui"
import { allLessons } from "@/lib/curriculum"
import { SUBJECT_CATEGORIES } from "@/lib/types"

export function generateStaticParams() {
  return allLessons.map((l) => ({ id: l.id }))
}

export async function generateMetadata({ params }: PageProps<"/courses/[id]">): Promise<Metadata> {
  const { id } = await params
  const lesson = allLessons.find((l) => l.id === id)
  return lesson ? { title: lesson.title, description: lesson.summary } : {}
}

export default function LessonPage({ params }: PageProps<"/courses/[id]">) {
  return (
    <Suspense fallback={<p className="text-sm text-muted-foreground">Opening lesson…</p>}>
      <Lesson params={params} />
    </Suspense>
  )
}

async function Lesson({ params }: { params: PageProps<"/courses/[id]">["params"] }) {
  const { id } = await params
  const index = allLessons.findIndex((l) => l.id === id)
  if (index === -1) notFound()
  const lesson = allLessons[index]
  const next = allLessons[index + 1]
  const tutorPrompt = encodeURIComponent(`Teach me "${lesson.title}" with a fresh worked example.`)

  return (
    <article className="flex flex-col gap-8">
      <Link href="/courses" className="inline-flex items-center gap-1.5 self-start text-sm font-medium text-muted-foreground hover:text-primary">
        <ArrowLeft className="size-4" aria-hidden="true" />
        All courses
      </Link>

      <header className="flex flex-col gap-3">
        <p className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs font-semibold uppercase tracking-widest text-accent">
          <span>{SUBJECT_CATEGORIES[lesson.category].title}</span>
          <span aria-hidden="true">·</span>
          <span>{lesson.levelHint}</span>
          <span aria-hidden="true">·</span>
          <span className="flex items-center gap-1">
            <Clock className="size-3.5" aria-hidden="true" />
            {lesson.estimatedMinutes} min
          </span>
        </p>
        <h1 className="text-balance font-serif text-3xl font-bold text-primary md:text-4xl">{lesson.title}</h1>
        <p className="max-w-2xl text-pretty text-lg leading-relaxed text-muted-foreground">{lesson.summary}</p>
      </header>

      <section aria-labelledby="concepts-h" className="flex flex-col gap-3">
        <h2 id="concepts-h" className="font-serif text-xl font-bold text-primary">
          Core concepts
        </h2>
        <ul className="flex flex-col gap-2">
          {lesson.coreConcepts.map((c) => (
            <li key={c} className="flex gap-3 rounded-lg border border-border bg-card p-3 text-sm leading-relaxed">
              <span className="mt-2 size-1.5 shrink-0 rounded-full bg-accent" aria-hidden="true" />
              {c}
            </li>
          ))}
        </ul>
      </section>

      <section aria-labelledby="example-h" className="flex flex-col gap-3 rounded-2xl border border-accent/40 bg-muted p-6">
        <h2 id="example-h" className="font-serif text-xl font-bold text-primary">
          Worked example: {lesson.workedExampleTitle}
        </h2>
        <p className="whitespace-pre-line text-sm leading-relaxed tabular-nums text-foreground">{lesson.workedExampleBody}</p>
      </section>

      <section aria-labelledby="practice-h" className="flex flex-col gap-4 rounded-2xl border border-border bg-card p-6">
        <h2 id="practice-h" className="font-serif text-xl font-bold text-primary">
          Check your understanding
        </h2>
        <PracticeQuestion
          question={lesson.practiceQuestion}
          options={lesson.practiceOptions}
          correctIndex={lesson.correctOptionIndex}
          explanation={lesson.practiceExplanation}
        />
      </section>

      <div className="flex flex-wrap gap-3">
        <Link href={`/tutor?q=${tutorPrompt}`} className={buttonOutline}>
          <MessageSquareText className="size-4" aria-hidden="true" />
          Ask the tutor about this
        </Link>
        {next ? (
          <Link href={`/courses/${next.id}`} className={buttonPrimary}>
            Next: {next.title}
            <ArrowRight className="size-4" aria-hidden="true" />
          </Link>
        ) : null}
      </div>
    </article>
  )
}

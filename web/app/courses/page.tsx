import type { Metadata } from "next"
import Link from "next/link"
import { Clock } from "lucide-react"
import { PageHeader } from "@/components/ui"
import { allLessons } from "@/lib/curriculum"
import { SUBJECT_CATEGORIES, type SubjectCategory } from "@/lib/types"

export const metadata: Metadata = { title: "Courses" }

export default function CoursesPage() {
  const categories = Object.keys(SUBJECT_CATEGORIES) as SubjectCategory[]
  return (
    <>
      <PageHeader
        eyebrow="Curriculum"
        title="Courses"
        description={`${allLessons.length} lessons across six subjects, from foundation double entry to professional-level financial management.`}
      />
      <nav aria-label="Subjects" className="-mx-4 mb-8 flex gap-2 overflow-x-auto px-4 pb-1 md:mx-0 md:flex-wrap md:px-0">
        {categories.map((key) => (
          <a
            key={key}
            href={`#${key}`}
            className="shrink-0 rounded-full border border-border bg-card px-3 py-1.5 text-sm font-medium text-primary hover:bg-muted"
          >
            {SUBJECT_CATEGORIES[key].title}
          </a>
        ))}
      </nav>
      <div className="flex flex-col gap-12">
        {categories.map((key) => {
          const lessons = allLessons.filter((l) => l.category === key)
          return (
            <section key={key} id={key} aria-labelledby={`${key}-h`} className="flex scroll-mt-24 flex-col gap-4">
              <div className="flex flex-col gap-1 border-b-2 border-primary pb-3">
                <h2 id={`${key}-h`} className="font-serif text-2xl font-bold text-primary">
                  {SUBJECT_CATEGORIES[key].title}
                </h2>
                <p className="text-sm text-muted-foreground">{SUBJECT_CATEGORIES[key].subtitle}</p>
              </div>
              <ol className="grid gap-3 md:grid-cols-2">
                {lessons.map((lesson) => (
                  <li key={lesson.id}>
                    <Link
                      href={`/courses/${lesson.id}`}
                      className="flex h-full flex-col gap-2 rounded-xl border border-border bg-card p-4 transition-colors hover:border-primary"
                    >
                      <span className="flex items-center justify-between gap-2 text-xs text-muted-foreground">
                        <span className="font-semibold uppercase tracking-wide text-accent">{lesson.levelHint}</span>
                        <span className="flex items-center gap-1">
                          <Clock className="size-3.5" aria-hidden="true" />
                          {lesson.estimatedMinutes} min
                        </span>
                      </span>
                      <span className="font-semibold text-foreground">{lesson.title}</span>
                      <span className="text-sm leading-relaxed text-muted-foreground">{lesson.summary}</span>
                    </Link>
                  </li>
                ))}
              </ol>
            </section>
          )
        })}
      </div>
    </>
  )
}

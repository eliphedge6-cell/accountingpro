import type { Metadata } from "next"
import Link from "next/link"
import { Calculator, FileScan, NotebookPen } from "lucide-react"
import { PageHeader } from "@/components/ui"

export const metadata: Metadata = { title: "Toolkit" }

const ITEMS = [
  { href: "/calculator", label: "Accounting Calculator", description: "Verified step-by-step workings for 10 calculation types.", icon: Calculator },
  { href: "/notes", label: "AI Lecture Notes", description: "Generate notes, summaries and revision sheets on any topic.", icon: NotebookPen },
  { href: "/solver", label: "Document Solver", description: "Upload a photo of a question and get the full solution.", icon: FileScan },
]

export default function ToolkitPage() {
  return (
    <>
      <PageHeader eyebrow="Toolkit" title="Study tools" description="Everything you need to work through accounting problems." />
      <div className="flex flex-col gap-3">
        {ITEMS.map((item) => {
          const Icon = item.icon
          return (
            <Link key={item.href} href={item.href} className="flex items-start gap-4 rounded-xl border border-border bg-card p-4 hover:border-primary">
              <span className="flex size-11 shrink-0 items-center justify-center rounded-lg bg-muted text-primary">
                <Icon className="size-5" aria-hidden="true" />
              </span>
              <span className="flex flex-col gap-1">
                <span className="font-semibold text-foreground">{item.label}</span>
                <span className="text-sm leading-relaxed text-muted-foreground">{item.description}</span>
              </span>
            </Link>
          )
        })}
      </div>
    </>
  )
}

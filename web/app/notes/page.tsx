import type { Metadata } from "next"
import { PageHeader } from "@/components/ui"
import { NotesGenerator } from "./notes-generator"

export const metadata: Metadata = { title: "AI Lecture Notes" }

export default function NotesPage() {
  return (
    <>
      <PageHeader
        eyebrow="Toolkit"
        title="AI lecture notes"
        description="Structured notes with definitions, the relevant standards, a real-life analogy, a worked example and common exam traps."
      />
      <NotesGenerator />
    </>
  )
}

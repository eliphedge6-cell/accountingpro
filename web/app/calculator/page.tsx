import type { Metadata } from "next"
import { AccountingCalculator } from "@/components/calculator/calculator"
import { PageHeader } from "@/components/ui"

export const metadata: Metadata = { title: "Accounting Calculator" }

export default function CalculatorPage() {
  return (
    <>
      <PageHeader
        eyebrow="Toolkit"
        title="Accounting calculator"
        description="Every figure is computed exactly in your browser, with the formula, substitution and step-by-step working shown — then ask the tutor to explain it."
      />
      <AccountingCalculator />
    </>
  )
}

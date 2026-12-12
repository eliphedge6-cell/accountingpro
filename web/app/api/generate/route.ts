import { createUIMessageStreamResponse, streamText, toUIMessageStream } from "ai"
import { z } from "zod"
import { LECTURER_SYSTEM_PROMPT, TUTOR_MODEL } from "@/lib/ai"
import { ACADEMIC_LEVELS } from "@/lib/types"

export const maxDuration = 60

const text = (max: number) => z.string().trim().min(1).max(max)

const requestSchema = z.discriminatedUnion("task", [
  z.object({
    task: z.literal("notes"),
    prompt: text(300),
    subject: text(120),
    mode: z.enum(["Lecture Notes", "Summary", "Revision Sheet", "Exam Tips"]),
    level: z.enum(ACADEMIC_LEVELS),
  }),
  z.object({
    task: z.literal("journal"),
    prompt: text(2000),
    currency: z.enum(["₦", "$", "£", "€"]),
  }),
  z.object({
    task: z.literal("grade"),
    prompt: text(6000),
    question: text(3000),
    modelAnswer: z.string().max(4000),
  }),
  z.object({
    task: z.literal("explain"),
    prompt: text(1000),
    calculation: z.object({
      title: z.string().max(200),
      givenInformation: z.array(z.string().max(300)).max(40),
      formula: z.string().max(600),
      stepByStep: z.array(z.string().max(400)).max(40),
      finalAnswer: z.string().max(400),
    }),
  }),
])

function buildPrompt(input: z.infer<typeof requestSchema>): string {
  switch (input.task) {
    case "notes":
      return [
        `Generate ${input.mode} for an accounting student at level: ${input.level}.`,
        `Subject: ${input.subject}`,
        `Topic: ${input.prompt}`,
        "Structure clearly with:",
        "1. Core Definition & Purpose",
        "2. Key Principles / Relevant IFRS or Tax Rules",
        "3. Everyday Real-Life Analogy",
        "4. Worked Accounting Example (showing Debit/Credit or step-by-step numbers)",
        "5. Common Exam Traps & Quick Revision Checklist",
      ].join("\n")
    case "journal":
      return [
        `Prepare the exact accounting journal entry for this transaction using currency ${input.currency}.`,
        `Transaction: ${input.prompt}`,
        "Strictly follow this structure:",
        "1. Given Information (extracted strictly from the transaction—do not invent amounts; if an amount is missing, state what is needed)",
        "2. Double-Entry Rule (which account increases/decreases and why: Asset/Liability/Equity/Income/Expense)",
        "3. Journal Entry Table (Account Name | Dr | Cr)",
        "4. Narration",
        "5. Step-by-Step Lecturer Explanation.",
      ].join("\n")
    case "grade":
      return [
        "Act as an accounting examiner grading a student's written answer.",
        `Question: ${input.question}`,
        `Reference Marking Guide: ${input.modelAnswer || "Not provided"}`,
        `Student Answer: ${input.prompt}`,
        "Provide:",
        "1. Estimated Score out of 10 with justification",
        "2. What the student got right",
        "3. Missing points or accounting misconceptions corrected clearly",
        "4. How to phrase the answer for full exam marks.",
      ].join("\n")
    case "explain":
      return [
        "Explain this verified accounting calculation clearly to a student. Do NOT change or invent any numbers—use ONLY the verified values below:",
        `Calculation: ${input.calculation.title}`,
        `Given: ${input.calculation.givenInformation.join("; ")}`,
        `Formula: ${input.calculation.formula}`,
        `Step-by-step: ${input.calculation.stepByStep.join(" | ")}`,
        `Final Answer: ${input.calculation.finalAnswer}`,
        `Student Question: ${input.prompt}`,
      ].join("\n")
  }
}

export async function POST(req: Request) {
  const parsed = requestSchema.safeParse(await req.json().catch(() => null))
  if (!parsed.success) {
    return Response.json({ error: "Invalid request" }, { status: 400 })
  }

  const result = streamText({
    model: TUTOR_MODEL,
    system: LECTURER_SYSTEM_PROMPT,
    prompt: buildPrompt(parsed.data),
  })

  return createUIMessageStreamResponse({
    stream: toUIMessageStream({ stream: result.stream }),
  })
}

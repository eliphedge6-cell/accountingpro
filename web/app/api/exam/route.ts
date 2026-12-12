import { generateText, Output } from "ai"
import { z } from "zod"
import { LECTURER_SYSTEM_PROMPT, TUTOR_MODEL } from "@/lib/ai"

export const maxDuration = 60

const EXAM_BODIES = ["WAEC / NECO", "University", "Polytechnic", "College of Education", "ICAN", "ACCA"] as const
const MODES = ["Mixed", "Multiple Choice", "Theory", "Calculation"] as const

const requestSchema = z.object({
  examBody: z.enum(EXAM_BODIES),
  course: z.string().trim().min(1).max(120),
  topic: z.string().trim().max(200),
  mode: z.enum(MODES),
  count: z.number().int().min(1).max(10),
})

const examSchema = z.object({
  questions: z.array(
    z.object({
      questionType: z.enum(["MCQ", "THEORY", "CALCULATION"]),
      prompt: z.string().describe("Full question stem with exact given data"),
      options: z.array(z.string()).describe("Four answer options for MCQ, or empty array for THEORY/CALCULATION"),
      correctOptionIndex: z.number().int().describe("0-based index of the correct MCQ option (0 for non-MCQ)"),
      modelAnswer: z.string().describe("Concise authoritative answer or marking scheme"),
      explanation: z.string().describe("Step-by-step lecturer explanation and standard reference"),
    }),
  ),
})

export async function POST(req: Request) {
  const parsed = requestSchema.safeParse(await req.json().catch(() => null))
  if (!parsed.success) {
    return Response.json({ error: "Invalid request" }, { status: 400 })
  }
  const { examBody, course, topic, mode, count } = parsed.data

  const modeInstruction =
    mode === "Multiple Choice"
      ? `All ${count} questions MUST be questionType='MCQ' with 4 distinct options.`
      : mode === "Theory"
        ? `All ${count} questions MUST be questionType='THEORY' with an empty options array and a detailed marking scheme in modelAnswer.`
        : mode === "Calculation"
          ? `All ${count} questions MUST be questionType='CALCULATION' with realistic exact figures, an empty options array, and step-by-step working in modelAnswer and explanation.`
          : `Include a balanced mix of MCQ, THEORY, and CALCULATION questions totaling ${count} questions.`

  try {
    const { output } = await generateText({
      model: TUTOR_MODEL,
      system: LECTURER_SYSTEM_PROMPT,
      output: Output.object({ schema: examSchema }),
      prompt: [
        `Generate ${count} original AI practice questions (NEVER claim they are official past exam papers) modeled after:`,
        `Exam Body / Institution: ${examBody}`,
        `Course: ${course}`,
        `Topic Focus: ${topic || "General syllabus coverage"}`,
        modeInstruction,
        "Ensure every calculation is mathematically verified and every MCQ has exactly 4 options and a valid correctOptionIndex (0..3). Use ₦ for currency unless the exam body is ACCA.",
      ].join("\n"),
    })

    const questions = output.questions.slice(0, count).map((q, i) => ({
      id: `ai_q_${i + 1}`,
      ...q,
      correctOptionIndex: Math.min(Math.max(q.correctOptionIndex, 0), Math.max(q.options.length - 1, 0)),
      isAiGenerated: true,
    }))
    return Response.json({ questions })
  } catch (error) {
    console.error("[exam] generation failed", error)
    return Response.json({ error: "Could not generate questions. Please try again." }, { status: 502 })
  }
}

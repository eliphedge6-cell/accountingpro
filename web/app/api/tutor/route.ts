import {
  convertToModelMessages,
  createUIMessageStreamResponse,
  streamText,
  toUIMessageStream,
  type UIMessage,
} from "ai"
import { LECTURER_SYSTEM_PROMPT, TUTOR_MODEL, parseLevel } from "@/lib/ai"

export const maxDuration = 60

const MAX_MESSAGES = 24
const MAX_TEXT_LENGTH = 8000
const MAX_FILE_DATA_URL_LENGTH = 5_600_000

export async function POST(req: Request) {
  const body = (await req.json().catch(() => null)) as { messages?: UIMessage[]; level?: unknown; mode?: unknown } | null
  if (!body || !Array.isArray(body.messages) || body.messages.length === 0) {
    return Response.json({ error: "messages are required" }, { status: 400 })
  }

  const level = parseLevel(body.level)
  const solverMode = body.mode === "solver"
  const messages = body.messages.slice(-MAX_MESSAGES)

  for (const message of messages) {
    if (!Array.isArray(message?.parts)) {
      return Response.json({ error: "Invalid message" }, { status: 400 })
    }
    for (const part of message.parts) {
      if (part.type === "text" && part.text.length > MAX_TEXT_LENGTH) {
        return Response.json({ error: "Message is too long" }, { status: 400 })
      }
      if (part.type === "file") {
        const isInlineImage = typeof part.url === "string" && /^data:image\/(png|jpe?g|webp|gif);base64,/.test(part.url)
        if (!isInlineImage || part.url.length > MAX_FILE_DATA_URL_LENGTH) {
          return Response.json({ error: "Only PNG, JPEG, WebP or GIF images up to 4 MB are supported" }, { status: 400 })
        }
      }
    }
  }

  const system = solverMode
    ? `${LECTURER_SYSTEM_PROMPT}\n\nStudent Level: ${level}. The student is uploading accounting documents or problem images. Structure every answer as:\n1. Problem Identified (transcribe key figures faithfully without inventing numbers)\n2. Relevant Accounting Concept / Standard / Tax Rule\n3. Step-by-Step Working (with T-accounts, journal entries, or schedules as needed)\n4. Final Answer & Clear Lecturer Explanation.`
    : `${LECTURER_SYSTEM_PROMPT}\n\nStudent Level: ${level}. Pitch explanations to this level.`

  const result = streamText({
    model: TUTOR_MODEL,
    system,
    messages: await convertToModelMessages(messages),
  })

  return createUIMessageStreamResponse({
    stream: toUIMessageStream({ stream: result.stream }),
  })
}

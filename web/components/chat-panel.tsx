"use client"

import Image from "next/image"
import { useEffect, useRef, useState } from "react"
import { useChat } from "@ai-sdk/react"
import { DefaultChatTransport } from "ai"
import { ImagePlus, Send, Square, X } from "lucide-react"
import { ErrorNote, Markdown, buttonPrimary, inputBase } from "./ui"
import { LevelSelect } from "./level-select"
import type { AcademicLevel } from "@/lib/types"

const MAX_FILE_BYTES = 4 * 1024 * 1024

export function ChatPanel({
  mode,
  suggestions,
  placeholder,
  initialPrompt,
  emptyTitle,
  emptyDescription,
}: {
  mode: "tutor" | "solver"
  suggestions: string[]
  placeholder: string
  initialPrompt?: string
  emptyTitle: string
  emptyDescription: string
}) {
  const [level, setLevel] = useState<AcademicLevel>("University Undergraduate")
  const [input, setInput] = useState(initialPrompt ?? "")
  const [files, setFiles] = useState<FileList | undefined>(undefined)
  const [fileError, setFileError] = useState<string | null>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)
  const bottomRef = useRef<HTMLDivElement>(null)

  const { messages, sendMessage, status, stop, error } = useChat({
    transport: new DefaultChatTransport({ api: "/api/tutor" }),
  })
  const busy = status === "submitted" || status === "streaming"
  const allowFiles = mode === "solver"

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth", block: "end" })
  }, [messages])

  function submit(text: string) {
    const trimmed = text.trim()
    if (busy || (!trimmed && !files?.length)) return
    sendMessage(
      {
        text: trimmed || "Identify every accounting problem shown and solve it step-by-step.",
        files,
      },
      { body: { level, mode } },
    )
    setInput("")
    setFiles(undefined)
    if (fileInputRef.current) fileInputRef.current.value = ""
  }

  function onFilesChange(list: FileList | null) {
    setFileError(null)
    if (!list?.length) return setFiles(undefined)
    const tooBig = Array.from(list).some((f) => f.size > MAX_FILE_BYTES)
    const wrongType = Array.from(list).some((f) => !/^image\/(png|jpe?g|webp|gif)$/.test(f.type))
    if (tooBig || wrongType) {
      setFileError("Upload PNG, JPEG, WebP or GIF images up to 4 MB each.")
      if (fileInputRef.current) fileInputRef.current.value = ""
      return setFiles(undefined)
    }
    setFiles(list)
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <LevelSelect value={level} onChange={setLevel} />
      </div>

      <div className="flex min-h-80 flex-col gap-4 rounded-2xl border border-border bg-card p-4 md:p-6" aria-live="polite">
        {messages.length === 0 ? (
          <div className="flex flex-col gap-4 py-6">
            <div className="flex items-center gap-4">
              <Image
                src="/images/img_tutor_avatar.jpg"
                alt=""
                width={56}
                height={56}
                className="size-14 rounded-full border-2 border-accent object-cover"
              />
              <div className="flex flex-col gap-1">
                <p className="font-serif text-xl font-bold text-primary">{emptyTitle}</p>
                <p className="text-sm leading-relaxed text-muted-foreground">{emptyDescription}</p>
              </div>
            </div>
            <div className="flex flex-col gap-2 pt-2">
              {suggestions.map((s) => (
                <button
                  key={s}
                  type="button"
                  onClick={() => submit(s)}
                  className="rounded-lg border border-border bg-background px-3 py-2.5 text-left text-sm leading-relaxed text-foreground hover:border-primary"
                >
                  {s}
                </button>
              ))}
            </div>
          </div>
        ) : (
          messages.map((message) => (
            <div key={message.id} className={`flex ${message.role === "user" ? "justify-end" : "justify-start"}`}>
              <div
                className={`flex max-w-full flex-col gap-2 rounded-2xl px-4 py-3 md:max-w-[85%] ${
                  message.role === "user" ? "bg-primary text-primary-foreground" : "bg-muted"
                }`}
              >
                <span className="sr-only">{message.role === "user" ? "You said:" : "AccountPro AI said:"}</span>
                {message.parts.map((part, i) => {
                  if (part.type === "text") {
                    return message.role === "user" ? (
                      <p key={i} className="whitespace-pre-wrap text-sm leading-relaxed">
                        {part.text}
                      </p>
                    ) : (
                      <Markdown key={i}>{part.text}</Markdown>
                    )
                  }
                  if (part.type === "file" && part.mediaType.startsWith("image/")) {
                    return (
                      // eslint-disable-next-line @next/next/no-img-element -- data URLs from user uploads
                      <img key={i} src={part.url} alt={part.filename ?? "Uploaded document"} className="max-h-64 rounded-lg object-contain" />
                    )
                  }
                  return null
                })}
              </div>
            </div>
          ))
        )}
        {status === "submitted" ? <p className="text-sm text-muted-foreground">Working through the ledger…</p> : null}
        {error ? <ErrorNote>Something went wrong reaching the tutor. Please try again.</ErrorNote> : null}
        <div ref={bottomRef} />
      </div>

      <form
        onSubmit={(e) => {
          e.preventDefault()
          submit(input)
        }}
        className="flex flex-col gap-2"
      >
        {fileError ? <ErrorNote>{fileError}</ErrorNote> : null}
        {files?.length ? (
          <div className="flex flex-wrap gap-2">
            {Array.from(files).map((f) => (
              <span key={f.name} className="flex items-center gap-2 rounded-full bg-muted px-3 py-1 text-xs font-medium text-foreground">
                {f.name}
              </span>
            ))}
            <button
              type="button"
              onClick={() => {
                setFiles(undefined)
                if (fileInputRef.current) fileInputRef.current.value = ""
              }}
              className="flex items-center gap-1 text-xs font-semibold text-destructive"
            >
              <X className="size-3.5" aria-hidden="true" />
              Remove
            </button>
          </div>
        ) : null}
        <div className="flex items-end gap-2">
          {allowFiles ? (
            <>
              <input
                ref={fileInputRef}
                id="doc-upload"
                type="file"
                accept="image/png,image/jpeg,image/webp,image/gif"
                multiple
                className="sr-only"
                onChange={(e) => onFilesChange(e.target.files)}
              />
              <label
                htmlFor="doc-upload"
                className="flex size-11 shrink-0 cursor-pointer items-center justify-center rounded-lg border border-border bg-card text-primary hover:bg-muted"
              >
                <ImagePlus className="size-5" aria-hidden="true" />
                <span className="sr-only">Attach images</span>
              </label>
            </>
          ) : null}
          <label htmlFor={`${mode}-input`} className="sr-only">
            Message
          </label>
          <textarea
            id={`${mode}-input`}
            value={input}
            rows={2}
            maxLength={8000}
            placeholder={placeholder}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === "Enter" && !e.shiftKey && !e.nativeEvent.isComposing && e.keyCode !== 229) {
                e.preventDefault()
                submit(input)
              }
            }}
            className={`${inputBase} min-h-11 resize-none`}
          />
          {busy ? (
            <button type="button" onClick={stop} className={`${buttonPrimary} size-11 shrink-0 px-0`}>
              <Square className="size-4" aria-hidden="true" />
              <span className="sr-only">Stop</span>
            </button>
          ) : (
            <button type="submit" className={`${buttonPrimary} size-11 shrink-0 px-0`} disabled={!input.trim() && !files?.length}>
              <Send className="size-4" aria-hidden="true" />
              <span className="sr-only">Send</span>
            </button>
          )}
        </div>
      </form>
    </div>
  )
}

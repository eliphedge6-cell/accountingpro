"use client"

import { useState } from "react"
import { CheckCircle2, XCircle } from "lucide-react"
import { buttonPrimary } from "./ui"

export function PracticeQuestion({
  question,
  options,
  correctIndex,
  explanation,
}: {
  question: string
  options: string[]
  correctIndex: number
  explanation: string
}) {
  const [selected, setSelected] = useState<number | null>(null)
  const [checked, setChecked] = useState(false)
  const correct = selected === correctIndex

  return (
    <div className="flex flex-col gap-4">
      <p className="text-pretty font-medium leading-relaxed text-foreground">{question}</p>
      <fieldset className="flex flex-col gap-2">
        <legend className="sr-only">Choose an answer</legend>
        {options.map((option, i) => {
          const isSelected = selected === i
          const showCorrect = checked && i === correctIndex
          const showWrong = checked && isSelected && !correct
          return (
            <label
              key={option}
              className={`flex cursor-pointer items-start gap-3 rounded-lg border px-3 py-2.5 text-sm leading-relaxed transition-colors ${
                showCorrect
                  ? "border-success bg-success/10"
                  : showWrong
                    ? "border-destructive bg-destructive/5"
                    : isSelected
                      ? "border-primary bg-muted"
                      : "border-border bg-card hover:bg-muted"
              }`}
            >
              <input
                type="radio"
                name={question}
                className="mt-1 accent-primary"
                checked={isSelected}
                disabled={checked}
                onChange={() => setSelected(i)}
              />
              <span className="flex-1">{option}</span>
              {showCorrect ? <CheckCircle2 className="size-5 text-success" aria-label="Correct answer" /> : null}
              {showWrong ? <XCircle className="size-5 text-destructive" aria-label="Incorrect" /> : null}
            </label>
          )
        })}
      </fieldset>
      {checked ? (
        <div aria-live="polite" className="flex flex-col gap-2 rounded-lg bg-muted p-4 text-sm leading-relaxed">
          <p className={`font-semibold ${correct ? "text-success" : "text-destructive"}`}>
            {correct ? "Correct — well done." : "Not quite."}
          </p>
          <p className="text-foreground">{explanation}</p>
          <button
            type="button"
            onClick={() => {
              setChecked(false)
              setSelected(null)
            }}
            className="self-start text-sm font-semibold text-primary underline underline-offset-4"
          >
            Try again
          </button>
        </div>
      ) : (
        <button type="button" className={`${buttonPrimary} self-start`} disabled={selected === null} onClick={() => setChecked(true)}>
          Check answer
        </button>
      )}
    </div>
  )
}

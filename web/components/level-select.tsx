"use client"

import { useId } from "react"
import { ACADEMIC_LEVELS, type AcademicLevel } from "@/lib/types"
import { inputBase, labelBase } from "./ui"

export function LevelSelect({ value, onChange }: { value: AcademicLevel; onChange: (v: AcademicLevel) => void }) {
  const id = useId()
  return (
    <div className="flex items-center gap-2">
      <label htmlFor={id} className={`${labelBase} shrink-0`}>
        Your level
      </label>
      <select id={id} value={value} onChange={(e) => onChange(e.target.value as AcademicLevel)} className={`${inputBase} w-auto py-2`}>
        {ACADEMIC_LEVELS.map((l) => (
          <option key={l} value={l}>
            {l}
          </option>
        ))}
      </select>
    </div>
  )
}

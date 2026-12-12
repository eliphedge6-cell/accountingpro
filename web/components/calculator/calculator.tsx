"use client"

import { useState } from "react"
import { Plus, Trash2 } from "lucide-react"
import { CALC_MODES, trialBalance, type CalcOutcome } from "@/lib/calculator"
import { ErrorNote, buttonOutline, buttonPrimary, inputBase, labelBase } from "../ui"
import { LedgerResult } from "./ledger-result"
import { JournalGenerator } from "./journal-generator"

const CURRENCIES = ["₦", "$", "£", "€"] as const
type Currency = (typeof CURRENCIES)[number]

const TABS = [
  ...CALC_MODES.map((m) => ({ id: m.id, title: m.title, subtitle: m.subtitle })),
  { id: "trial-balance", title: "Trial Balance", subtitle: "Verify Dr = Cr & suspense" },
  { id: "journal", title: "AI Journal Entry", subtitle: "Double-entry Dr/Cr generator" },
]

interface TbRow {
  id: number
  name: string
  amount: string
  isDebit: boolean
}

const DEFAULT_TB: TbRow[] = [
  { id: 1, name: "Cash at bank", amount: "350000", isDebit: true },
  { id: 2, name: "Equipment", amount: "800000", isDebit: true },
  { id: 3, name: "Purchases", amount: "450000", isDebit: true },
  { id: 4, name: "Capital", amount: "1000000", isDebit: false },
  { id: 5, name: "Sales", amount: "600000", isDebit: false },
]

export function AccountingCalculator() {
  const [modeId, setModeId] = useState(TABS[0].id)
  const [currency, setCurrency] = useState<Currency>("₦")
  const [values, setValues] = useState<Record<string, Record<string, string>>>({})
  const [toggles, setToggles] = useState<Record<string, number>>({})
  const [tbRows, setTbRows] = useState<TbRow[]>(DEFAULT_TB)
  const [outcome, setOutcome] = useState<CalcOutcome | null>(null)

  const mode = CALC_MODES.find((m) => m.id === modeId)
  const tab = TABS.find((t) => t.id === modeId)!

  function fieldValue(key: string, fallback: number) {
    return values[modeId]?.[key] ?? String(fallback)
  }

  function calculate() {
    if (modeId === "trial-balance") {
      setOutcome(
        trialBalance(
          tbRows.map((r) => ({ name: r.name, amount: Number(r.amount), isDebit: r.isDebit })),
          currency,
        ),
      )
      return
    }
    if (!mode) return
    const parsed: Record<string, number> = {}
    for (const f of mode.fields) {
      const n = Number(fieldValue(f.key, f.defaultValue))
      if (!Number.isFinite(n)) {
        setOutcome({ ok: false, error: `${f.label} must be a number.` })
        return
      }
      parsed[f.key] = n
    }
    setOutcome(mode.compute(parsed, currency, toggles[modeId] ?? 0))
  }

  return (
    <div className="grid gap-6 lg:grid-cols-[16rem_1fr]">
      <nav aria-label="Calculation type" className="-mx-4 flex gap-2 overflow-x-auto px-4 pb-1 lg:mx-0 lg:flex-col lg:overflow-visible lg:px-0">
        {TABS.map((t) => {
          const active = t.id === modeId
          return (
            <button
              key={t.id}
              type="button"
              aria-pressed={active}
              onClick={() => {
                setModeId(t.id)
                setOutcome(null)
              }}
              className={`flex shrink-0 flex-col rounded-lg border px-3 py-2 text-left transition-colors ${
                active ? "border-primary bg-primary text-primary-foreground" : "border-border bg-card text-foreground hover:bg-muted"
              }`}
            >
              <span className="text-sm font-semibold">{t.title}</span>
              <span className={`hidden text-xs lg:block ${active ? "text-primary-foreground/75" : "text-muted-foreground"}`}>
                {t.subtitle}
              </span>
            </button>
          )
        })}
      </nav>

      <div className="flex min-w-0 flex-col gap-6">
        <section aria-labelledby="calc-inputs" className="flex flex-col gap-5 rounded-2xl border border-border bg-card p-5 md:p-6">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex flex-col gap-1">
              <h2 id="calc-inputs" className="font-serif text-2xl font-bold text-primary">
                {tab.title}
              </h2>
              <p className="text-sm text-muted-foreground">{tab.subtitle}</p>
            </div>
            <div className="flex items-center gap-2" role="group" aria-label="Currency">
              {CURRENCIES.map((c) => (
                <button
                  key={c}
                  type="button"
                  aria-pressed={currency === c}
                  onClick={() => setCurrency(c)}
                  className={`size-9 rounded-lg border text-sm font-semibold ${
                    currency === c ? "border-accent bg-accent text-accent-foreground" : "border-border bg-background text-foreground"
                  }`}
                >
                  {c}
                </button>
              ))}
            </div>
          </div>

          {modeId === "journal" ? (
            <JournalGenerator currency={currency} />
          ) : modeId === "trial-balance" ? (
            <div className="flex flex-col gap-3">
              {tbRows.map((row, i) => (
                <div key={row.id} className="grid grid-cols-[1fr_8rem] gap-2 sm:grid-cols-[1fr_9rem_6rem_auto]">
                  <label className="sr-only" htmlFor={`tb-name-${row.id}`}>
                    Account {i + 1} name
                  </label>
                  <input
                    id={`tb-name-${row.id}`}
                    className={inputBase}
                    value={row.name}
                    placeholder="Account name"
                    onChange={(e) => setTbRows((rows) => rows.map((r) => (r.id === row.id ? { ...r, name: e.target.value } : r)))}
                  />
                  <label className="sr-only" htmlFor={`tb-amt-${row.id}`}>
                    Account {i + 1} amount
                  </label>
                  <input
                    id={`tb-amt-${row.id}`}
                    className={`${inputBase} tabular-nums`}
                    inputMode="decimal"
                    value={row.amount}
                    onChange={(e) => setTbRows((rows) => rows.map((r) => (r.id === row.id ? { ...r, amount: e.target.value } : r)))}
                  />
                  <select
                    aria-label={`Account ${i + 1} side`}
                    className={inputBase}
                    value={row.isDebit ? "dr" : "cr"}
                    onChange={(e) =>
                      setTbRows((rows) => rows.map((r) => (r.id === row.id ? { ...r, isDebit: e.target.value === "dr" } : r)))
                    }
                  >
                    <option value="dr">Dr</option>
                    <option value="cr">Cr</option>
                  </select>
                  <button
                    type="button"
                    onClick={() => setTbRows((rows) => rows.filter((r) => r.id !== row.id))}
                    className="flex size-10 items-center justify-center rounded-lg text-muted-foreground hover:bg-muted hover:text-destructive"
                  >
                    <Trash2 className="size-4" aria-hidden="true" />
                    <span className="sr-only">Remove account {i + 1}</span>
                  </button>
                </div>
              ))}
              <button
                type="button"
                className={`${buttonOutline} self-start`}
                onClick={() => setTbRows((rows) => [...rows, { id: Date.now(), name: "", amount: "0", isDebit: true }])}
              >
                <Plus className="size-4" aria-hidden="true" />
                Add account
              </button>
            </div>
          ) : mode ? (
            <div className="flex flex-col gap-4">
              {mode.toggle ? (
                <div className="flex flex-wrap gap-2" role="group" aria-label={mode.toggle.label}>
                  {mode.toggle.options.map((opt, i) => (
                    <button
                      key={opt}
                      type="button"
                      aria-pressed={(toggles[modeId] ?? 0) === i}
                      onClick={() => setToggles((t) => ({ ...t, [modeId]: i }))}
                      className={`rounded-full border px-3 py-1.5 text-sm font-medium ${
                        (toggles[modeId] ?? 0) === i ? "border-primary bg-primary text-primary-foreground" : "border-border bg-background"
                      }`}
                    >
                      {opt}
                    </button>
                  ))}
                </div>
              ) : null}
              <div className="grid gap-4 sm:grid-cols-2">
                {mode.fields.map((f) => (
                  <div key={f.key} className="flex flex-col gap-1.5">
                    <label htmlFor={`${modeId}-${f.key}`} className={labelBase}>
                      {f.label}
                      {f.isMoney ? <span className="text-muted-foreground"> ({currency})</span> : null}
                    </label>
                    <input
                      id={`${modeId}-${f.key}`}
                      inputMode="decimal"
                      className={`${inputBase} tabular-nums`}
                      value={fieldValue(f.key, f.defaultValue)}
                      onChange={(e) =>
                        setValues((v) => ({ ...v, [modeId]: { ...v[modeId], [f.key]: e.target.value } }))
                      }
                    />
                  </div>
                ))}
              </div>
            </div>
          ) : null}

          {modeId !== "journal" ? (
            <button type="button" onClick={calculate} className={`${buttonPrimary} self-start`}>
              Calculate
            </button>
          ) : null}
        </section>

        {outcome && !outcome.ok ? <ErrorNote>{outcome.error}</ErrorNote> : null}
        {outcome && outcome.ok ? <LedgerResult result={outcome.result} /> : null}
      </div>
    </div>
  )
}

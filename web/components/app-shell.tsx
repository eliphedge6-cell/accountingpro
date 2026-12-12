"use client"

import Image from "next/image"
import Link from "next/link"
import { usePathname } from "next/navigation"
import {
  BookOpen,
  Calculator,
  FileScan,
  GraduationCap,
  House,
  LayoutGrid,
  MessageSquareText,
  NotebookPen,
  type LucideIcon,
} from "lucide-react"

interface NavItem {
  href: string
  label: string
  icon: LucideIcon
}

const PRIMARY: NavItem[] = [
  { href: "/", label: "Home", icon: House },
  { href: "/tutor", label: "AI Tutor", icon: MessageSquareText },
  { href: "/courses", label: "Courses", icon: BookOpen },
  { href: "/exams", label: "Exams", icon: GraduationCap },
]

const TOOLKIT: NavItem[] = [
  { href: "/calculator", label: "Calculator", icon: Calculator },
  { href: "/notes", label: "AI Notes", icon: NotebookPen },
  { href: "/solver", label: "Doc Solver", icon: FileScan },
]

function isActive(pathname: string, href: string) {
  return href === "/" ? pathname === "/" : pathname === href || pathname.startsWith(`${href}/`)
}

function SidebarLink({ item, pathname }: { item: NavItem; pathname: string }) {
  const active = isActive(pathname, item.href)
  const Icon = item.icon
  return (
    <Link
      href={item.href}
      aria-current={active ? "page" : undefined}
      className={`flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors ${
        active
          ? "bg-primary-foreground/10 text-primary-foreground"
          : "text-primary-foreground/70 hover:bg-primary-foreground/5 hover:text-primary-foreground"
      }`}
    >
      <Icon className={`size-5 ${active ? "text-accent" : ""}`} aria-hidden="true" />
      {item.label}
    </Link>
  )
}

function Brand() {
  return (
    <Link href="/" className="flex items-center gap-3">
      <Image
        src="/images/app_icon_fg.jpg"
        alt=""
        width={40}
        height={40}
        className="size-10 rounded-lg border border-accent/40 object-cover"
      />
      <span className="flex flex-col leading-tight">
        <span className="font-serif text-lg font-bold">AccountPro AI</span>
        <span className="text-xs opacity-70">Personal accounting tutor</span>
      </span>
    </Link>
  )
}

export function AppShell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname()
  const toolkitActive = TOOLKIT.some((t) => isActive(pathname, t.href)) || pathname === "/toolkit"

  return (
    <div className="flex min-h-dvh">
      <aside className="sticky top-0 hidden h-dvh w-64 shrink-0 flex-col gap-8 bg-primary p-5 text-primary-foreground lg:flex">
        <Brand />
        <nav aria-label="Main" className="flex flex-col gap-6">
          <div className="flex flex-col gap-1">
            {PRIMARY.map((item) => (
              <SidebarLink key={item.href} item={item} pathname={pathname} />
            ))}
          </div>
          <div className="flex flex-col gap-1">
            <p className="px-3 text-xs font-semibold uppercase tracking-widest text-accent">Toolkit</p>
            {TOOLKIT.map((item) => (
              <SidebarLink key={item.href} item={item} pathname={pathname} />
            ))}
          </div>
        </nav>
        <p className="mt-auto text-xs leading-relaxed text-primary-foreground/60">
          WAEC · University · Polytechnic · ICAN · ACCA
        </p>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-20 flex items-center justify-between bg-primary px-4 py-3 text-primary-foreground lg:hidden">
          <Brand />
        </header>

        <main className="flex-1 px-4 pb-28 pt-6 md:px-8 lg:pb-12 lg:pt-10">
          <div className="mx-auto w-full max-w-5xl">{children}</div>
        </main>

        <nav
          aria-label="Main"
          className="fixed inset-x-0 bottom-0 z-20 grid grid-cols-5 border-t border-border bg-card lg:hidden"
        >
          {[...PRIMARY, { href: "/toolkit", label: "Toolkit", icon: LayoutGrid }].map((item) => {
            const active = item.href === "/toolkit" ? toolkitActive : isActive(pathname, item.href)
            const Icon = item.icon
            return (
              <Link
                key={item.href}
                href={item.href}
                aria-current={active ? "page" : undefined}
                className={`flex flex-col items-center gap-1 py-2.5 text-xs font-medium ${
                  active ? "text-primary" : "text-muted-foreground"
                }`}
              >
                <span className={`rounded-full px-4 py-1 ${active ? "bg-accent/20" : ""}`}>
                  <Icon className="size-5" aria-hidden="true" />
                </span>
                {item.label}
              </Link>
            )
          })}
        </nav>
      </div>
    </div>
  )
}

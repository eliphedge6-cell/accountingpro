import type { Metadata, Viewport } from "next"
import { Playfair_Display, Plus_Jakarta_Sans } from "next/font/google"
import { AppShell } from "@/components/app-shell"
import "./globals.css"

const playfair = Playfair_Display({
  subsets: ["latin"],
  variable: "--font-playfair",
  weight: ["600", "700"],
})

const jakarta = Plus_Jakarta_Sans({
  subsets: ["latin"],
  variable: "--font-jakarta",
})

export const metadata: Metadata = {
  title: {
    default: "AccountPro AI — Your Personal AI Accounting Tutor",
    template: "%s · AccountPro AI",
  },
  description:
    "AI accounting tutor, step-by-step accounting calculator, exam practice centre, lecture notes generator and document solver for WAEC, University, Polytechnic, ICAN and ACCA students.",
}

export const viewport: Viewport = {
  themeColor: "#133a29",
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="en" className={`${playfair.variable} ${jakarta.variable} bg-background`}>
      <body className="font-sans antialiased">
        <AppShell>{children}</AppShell>
      </body>
    </html>
  )
}

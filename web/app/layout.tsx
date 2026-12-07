import { cn } from "@/lib/utils";
import type { Metadata } from "next";
import { Manrope, Space_Grotesk } from "next/font/google";
import "./globals.css";

const spaceGroteskHeading = Space_Grotesk({
  subsets: ["latin"],
  variable: "--font-heading",
});

const manrope = Manrope({ subsets: ["latin"], variable: "--font-sans" });

export const metadata: Metadata = {
  title: {
    default: "Sordian",
    template: "%s | Sordian",
  },
  description: "Sordian checks pushes and pull request merges on private GitHub organization repositories against your rules. GitHub stays the canonical repository.",
  alternates: { canonical: "/" },
  openGraph: {
    title: "Sordian",
    description: "Block protected-branch pushes, history rewrites and unapproved merges.",
    url: "/",
    type: "website",
  },
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      className={cn(
        "h-full",
        "antialiased",
        "font-sans",
        manrope.variable,
        spaceGroteskHeading.variable,
      )}
    >
      <body className="min-h-full flex flex-col">{children}</body>
    </html>
  );
}

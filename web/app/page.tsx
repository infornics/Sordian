"use client";

import { useRouter } from "next/navigation";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";

const CAPABILITIES = [
  {
    badge: "Transport",
    title: "Git Smart HTTP Quarantine",
    description:
      "Intercepts git-receive-pack traffic and isolates incoming packfiles in a per-transaction quarantine workspace before anything touches GitHub.",
  },
  {
    badge: "Policy",
    title: "Deterministic Branch & Glob Rules",
    description:
      "Enforce protected branch globs, block branch deletions, and require linear history with atomic multi-ref transaction evaluation.",
  },
  {
    badge: "Pull Requests",
    title: "Anti-TOCTOU Controlled Merge",
    description:
      "Excludes author self-approvals, invalidates stale reviews, and re-verifies the PR head SHA immediately before merging.",
  },
  {
    badge: "Recovery",
    title: "Durable Push State Machine",
    description:
      "Persists every push lifecycle in PostgreSQL and automatically reconciles ambiguous network timeouts against GitHub's Git Ref API.",
  },
  {
    badge: "Security",
    title: "Permission Drift Detection",
    description:
      "Continuously audits GitHub repository collaborators to alert you if anyone is granted direct write or admin access.",
  },
  {
    badge: "Compliance",
    title: "Secret-Scrubbed Audit Bus",
    description:
      "Records immutable audit events with automatic redaction of Bearer tokens, GitHub PATs, and private keys.",
  },
];

export default function LandingPage() {
  const router = useRouter();

  return (
    <div className="min-h-screen bg-background text-foreground">
      {/* Top Navigation */}
      <div className="sticky top-0 z-50 border-b bg-background/80 backdrop-blur-md">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <span className="text-xl font-bold tracking-tight">Sordian</span>
            <Badge variant="secondary">Git Governance Gateway</Badge>
          </div>
          <div className="flex items-center gap-3">
            <Button variant="ghost" onClick={() => router.push("/login")}>
              Sign In
            </Button>
            <Button onClick={() => router.push("/dashboard")}>Open Console</Button>
          </div>
        </div>
      </div>

      <div className="mx-auto max-w-6xl space-y-24 px-6 py-16">
        {/* Hero Section */}
        <div className="grid grid-cols-1 items-center gap-12 lg:grid-cols-2">
          <div className="space-y-6">
            <Badge variant="secondary" className="px-3 py-1">
              Zero-Bypass Git Smart HTTP Quarantine
            </Badge>
            <h1 className="text-4xl font-extrabold tracking-tight sm:text-5xl">
              Enforce branch protection before code ever reaches GitHub.
            </h1>
            <p className="text-lg text-muted-foreground">
              Sordian sits in front of your GitHub repositories—quarantining incoming{" "}
              <code className="rounded bg-muted px-1.5 py-0.5 text-sm">git push</code> traffic,
              enforcing branch and PR governance, and blocking force-pushes without requiring
              expensive GitHub Enterprise plans.
            </p>
            <div className="flex flex-wrap gap-3 pt-2">
              <Button size="lg" onClick={() => router.push("/login")}>
                Get Started with GitHub or Google
              </Button>
              <Button size="lg" variant="outline" onClick={() => router.push("/dashboard")}>
                Open Governance Console
              </Button>
            </div>
          </div>

          {/* Live Terminal Preview Card */}
          <Card className="border-2 shadow-xl">
            <CardHeader className="border-b bg-muted/40 py-3">
              <div className="flex items-center justify-between">
                <CardTitle className="font-mono text-xs text-muted-foreground">
                  zsh — git push origin main --force
                </CardTitle>
                <Badge variant="destructive">BLOCKED BY SORDIAN</Badge>
              </div>
            </CardHeader>
            <CardContent className="space-y-2 bg-zinc-950 p-5 font-mono text-xs text-zinc-200 rounded-b-lg">
              <div className="text-zinc-400">$ git push http://sordian.internal/infornics/core-api.git main --force</div>
              <div>Enumerating objects: 5, done.</div>
              <div>Writing objects: 100% (3/3), 338 bytes | 338 KiB/s, done.</div>
              <div className="text-red-400">
                To http://sordian.internal/infornics/core-api.git
              </div>
              <div className="text-red-400 font-semibold">
                ! [remote rejected] main ([SORDIAN REJECTED] Direct pushes to protected branches are forbidden. Please submit a Pull Request.)
              </div>
              <div className="text-zinc-400 pt-1">
                error: failed to push some refs to &apos;http://sordian.internal/infornics/core-api.git&apos;
              </div>
            </CardContent>
          </Card>
        </div>

        <Separator />

        {/* Capabilities Grid */}
        <div className="space-y-8">
          <div className="space-y-2 text-center">
            <Badge variant="secondary">Architecture</Badge>
            <h2 className="text-3xl font-bold tracking-tight">
              Built for deterministic Git governance
            </h2>
            <p className="mx-auto max-w-2xl text-muted-foreground">
              Every push and pull request merge is evaluated against immutable policies, persisted
              in PostgreSQL, and audited end-to-end.
            </p>
          </div>

          <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
            {CAPABILITIES.map((cap) => (
              <Card key={cap.title} className="flex flex-col justify-between">
                <CardHeader className="space-y-2">
                  <Badge variant="outline" className="w-fit">
                    {cap.badge}
                  </Badge>
                  <CardTitle className="text-lg">{cap.title}</CardTitle>
                  <CardDescription>{cap.description}</CardDescription>
                </CardHeader>
              </Card>
            ))}
          </div>
        </div>

        <Separator />

        {/* Pricing Section */}
        <div className="space-y-8">
          <div className="space-y-2 text-center">
            <Badge variant="secondary">Pricing</Badge>
            <h2 className="text-3xl font-bold tracking-tight">Simple, predictable plans</h2>
            <p className="text-muted-foreground">
              Start free for your team, or scale across your entire organization.
            </p>
          </div>

          <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
            <Card className="flex flex-col justify-between">
              <CardHeader>
                <CardTitle>Free</CardTitle>
                <CardDescription>For individual developers &amp; small teams</CardDescription>
                <div className="pt-4 text-3xl font-bold">$0<span className="text-sm font-normal text-muted-foreground">/mo</span></div>
              </CardHeader>
              <CardContent className="space-y-2 text-sm text-muted-foreground">
                <div>1 Organization</div>
                <div>Up to 3 enrolled repositories</div>
                <div>Protected branch globs &amp; linear history</div>
              </CardContent>
              <CardFooter>
                <Button variant="outline" className="w-full" onClick={() => router.push("/login")}>
                  Start Free
                </Button>
              </CardFooter>
            </Card>

            <Card className="flex flex-col justify-between border-primary shadow-lg">
              <CardHeader>
                <div className="flex items-center justify-between">
                  <CardTitle>Pro</CardTitle>
                  <Badge>Most Popular</Badge>
                </div>
                <CardDescription>For growing engineering organizations</CardDescription>
                <div className="pt-4 text-3xl font-bold">$29<span className="text-sm font-normal text-muted-foreground">/mo</span></div>
              </CardHeader>
              <CardContent className="space-y-2 text-sm text-muted-foreground">
                <div>Unlimited repositories</div>
                <div>90-day immutable audit log retention</div>
                <div>Permission drift detection alerts</div>
              </CardContent>
              <CardFooter>
                <Button className="w-full" onClick={() => router.push("/login")}>
                  Get Started with Pro
                </Button>
              </CardFooter>
            </Card>

            <Card className="flex flex-col justify-between">
              <CardHeader>
                <CardTitle>Enterprise</CardTitle>
                <CardDescription>For regulated &amp; high-scale teams</CardDescription>
                <div className="pt-4 text-3xl font-bold">Custom</div>
              </CardHeader>
              <CardContent className="space-y-2 text-sm text-muted-foreground">
                <div>Dedicated quarantine runners</div>
                <div>Custom SLA &amp; Prometheus metrics</div>
                <div>Self-hosted VPC / EC2 / Render support</div>
              </CardContent>
              <CardFooter>
                <Button variant="outline" className="w-full" onClick={() => router.push("/login")}>
                  Contact Sales
                </Button>
              </CardFooter>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
}

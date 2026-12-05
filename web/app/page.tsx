"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";

type DemoScenarioKey = "protected" | "delete" | "feature";

const SCENARIOS: Record<
  DemoScenarioKey,
  {
    label: string;
    command: string;
    verdict: string;
    variant: "destructive" | "secondary";
    output: string[];
    rule: string;
  }
> = {
  protected: {
    label: "Push to main",
    command: "git push http://localhost:8080/infornics/test-repo.git main",
    verdict: "REJECTED",
    variant: "destructive",
    output: [
      "To http://localhost:8080/infornics/test-repo.git",
      " ! [remote rejected] main ([SORDIAN REJECTED] Direct pushes to protected branches are forbidden. Please submit a Pull Request.)",
      "error: failed to push some refs to 'http://localhost:8080/infornics/test-repo.git'",
    ],
    rule: "PolicyEngine · protectedBranchPatterns",
  },
  delete: {
    label: "Delete branch",
    command: "git push http://localhost:8080/infornics/test-repo.git :test-sordian-push",
    verdict: "REJECTED",
    variant: "destructive",
    output: [
      "To http://localhost:8080/infornics/test-repo.git",
      " ! [remote rejected] test-sordian-push ([SORDIAN REJECTED] Branch deletion is denied by default to prevent history reset.)",
      "error: failed to push some refs to 'http://localhost:8080/infornics/test-repo.git'",
    ],
    rule: "GitInspectionService · allowBranchDeletion=false",
  },
  feature: {
    label: "Feature branch",
    command: "git push http://localhost:8080/infornics/test-repo.git feature/ui-test",
    verdict: "CONFIRMED",
    variant: "secondary",
    output: [
      "To http://localhost:8080/infornics/test-repo.git",
      " * [new branch]      feature/ui-test -> feature/ui-test",
      "unpack ok · ok refs/heads/feature/ui-test",
    ],
    rule: "PushStateMachineService · RECEIVED -> VALIDATING -> FORWARDING -> CONFIRMED",
  },
};

const VERIFIED_MODULES = [
  {
    title: "Git Smart HTTP Quarantine",
    detail:
      "GitSmartHttpController intercepts git-receive-pack traffic and isolates packfiles in /tmp/sordian-quarantine before forwarding.",
  },
  {
    title: "Deterministic Policy Engine",
    detail:
      "PolicyEngine evaluates protected branch globs, branch deletion bans, linear history, and atomic multi-ref batches.",
  },
  {
    title: "Durable State Machine & Reconciler",
    detail:
      "PushStateMachineService persists push_attempts in PostgreSQL; PushOutcomeReconciler resolves timeouts via GitHub's Git Ref API.",
  },
  {
    title: "Anti-TOCTOU PR Merge Gate",
    detail:
      "PrEligibilityService excludes author self-approvals and stale reviews; PrPreMergeCheckService re-verifies head SHA before merging.",
  },
  {
    title: "Secret-Scrubbed Audit Bus",
    detail:
      "AuditEventService redacts Bearer tokens, GitHub tokens, and private keys before persisting events to audit_events.",
  },
  {
    title: "Drift & Quarantine Sweepers",
    detail:
      "PermissionDriftDetectorService flags direct GitHub write/admin collaborators; QuarantineGcSweeperService sweeps expired temp dirs.",
  },
];

export default function LandingPage() {
  const router = useRouter();
  const [activeKey, setActiveKey] = useState<DemoScenarioKey>("protected");
  const active = SCENARIOS[activeKey];

  return (
    <div className="min-h-screen bg-background text-foreground antialiased">
      {/* Translucent Navigation */}
      <div className="sticky top-0 z-50 border-b bg-background/75 backdrop-blur-xl">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-6 py-3.5">
          <div className="flex items-center gap-2.5">
            <span className="text-base font-semibold tracking-tight">Sordian</span>
            <Badge variant="secondary" className="text-xs font-normal">
              Git Governance Gateway
            </Badge>
          </div>
          <div className="flex items-center gap-2">
            <Button
              variant="ghost"
              size="sm"
              className="active:scale-[0.97] transition-transform duration-100"
              onClick={() => router.push("/login")}
            >
              Sign In
            </Button>
            <Button
              size="sm"
              className="active:scale-[0.97] transition-transform duration-100"
              onClick={() => router.push("/dashboard")}
            >
              Open Console
            </Button>
          </div>
        </div>
      </div>

      <div className="mx-auto max-w-5xl space-y-24 px-6 py-20">
        {/* Hero */}
        <div className="mx-auto max-w-3xl space-y-6 text-center">
          <h1 className="font-heading text-4xl font-semibold tracking-tight sm:text-6xl sm:leading-[1.08]">
            Control every push before it reaches GitHub.
          </h1>
          <p className="mx-auto max-w-2xl text-base leading-relaxed text-muted-foreground sm:text-lg">
            Sordian is a Git Smart HTTP quarantine gateway. It isolates incoming packfiles,
            evaluates branch and history rules deterministically, and records every decision in
            PostgreSQL.
          </p>
          <div className="flex flex-wrap justify-center gap-3 pt-2">
            <Button
              size="lg"
              className="active:scale-[0.97] transition-transform duration-100"
              onClick={() => router.push("/login")}
            >
              Sign In with GitHub or Google
            </Button>
            <Button
              size="lg"
              variant="outline"
              className="active:scale-[0.97] transition-transform duration-100"
              onClick={() => router.push("/dashboard")}
            >
              Open Governance Console
            </Button>
          </div>
        </div>

        {/* Interactive Gate Preview */}
        <Card className="overflow-hidden border shadow-sm">
          <CardHeader className="flex flex-col gap-4 border-b bg-muted/30 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex flex-wrap gap-2">
              {(Object.keys(SCENARIOS) as DemoScenarioKey[]).map((key) => (
                <Button
                  key={key}
                  size="sm"
                  variant={activeKey === key ? "default" : "outline"}
                  className="active:scale-[0.97] transition-transform duration-100"
                  onClick={() => setActiveKey(key)}
                >
                  {SCENARIOS[key].label}
                </Button>
              ))}
            </div>
            <Badge variant={active.variant}>{active.verdict}</Badge>
          </CardHeader>
          <CardContent className="space-y-3 bg-zinc-950 p-6 font-mono text-xs leading-relaxed text-zinc-200">
            <div className="text-zinc-400">$ {active.command}</div>
            {active.output.map((line) => (
              <div
                key={line}
                className={
                  active.variant === "destructive" && line.includes("REJECTED")
                    ? "text-red-400 font-medium"
                    : "text-zinc-200"
                }
              >
                {line}
              </div>
            ))}
            <div className="pt-2 text-zinc-500">{active.rule}</div>
          </CardContent>
        </Card>

        <Separator />

        {/* Verified Capabilities */}
        <div className="space-y-10">
          <div className="space-y-2">
            <h2 className="font-heading text-2xl font-semibold tracking-tight sm:text-3xl">
              Implemented &amp; verified capabilities
            </h2>
            <p className="text-muted-foreground">
              Every component below is implemented in the repository and backed by automated tests.
            </p>
          </div>

          <div className="grid grid-cols-1 gap-5 md:grid-cols-2 lg:grid-cols-3">
            {VERIFIED_MODULES.map((mod) => (
              <Card key={mod.title} className="border bg-card/50">
                <CardHeader className="space-y-2">
                  <CardTitle className="text-base font-semibold tracking-tight">
                    {mod.title}
                  </CardTitle>
                  <CardDescription className="text-sm leading-relaxed">
                    {mod.detail}
                  </CardDescription>
                </CardHeader>
              </Card>
            ))}
          </div>
        </div>

        <Separator />

        {/* Plans */}
        <div id="pricing" className="space-y-10">
          <div className="space-y-2">
            <h2 className="font-heading text-2xl font-semibold tracking-tight sm:text-3xl">Plans</h2>
            <p className="text-muted-foreground">
              Self-host for free or run on Sordian Cloud.
            </p>
          </div>
          <div className="grid grid-cols-1 gap-5 md:grid-cols-3">
            <Card className="flex flex-col justify-between border">
              <CardHeader className="space-y-2">
                <CardTitle className="text-base font-semibold">Free</CardTitle>
                <CardDescription>For individual developers &amp; small teams</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="space-y-2 text-sm text-muted-foreground">
                  <div>Up to 3 enrolled repositories</div>
                  <div>Protected branch glob rules</div>
                  <div>Branch deletion &amp; force-push blocking</div>
                  <div>GitHub &amp; Google OAuth sign-in</div>
                </div>
                <Button
                  variant="outline"
                  className="w-full active:scale-[0.97] transition-transform duration-100"
                  onClick={() => router.push("/login")}
                >
                  Get Started
                </Button>
              </CardContent>
            </Card>

            <Card className="flex flex-col justify-between border-primary">
              <CardHeader className="space-y-2">
                <div className="flex items-center justify-between">
                  <CardTitle className="text-base font-semibold">Pro</CardTitle>
                  <Badge variant="secondary">Team</Badge>
                </div>
                <CardDescription>For growing engineering organizations</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="space-y-2 text-sm text-muted-foreground">
                  <div>Unlimited enrolled repositories</div>
                  <div>Anti-TOCTOU PR merge governance</div>
                  <div>Scheduled permission drift detection</div>
                  <div>Secret-scrubbed audit event log</div>
                </div>
                <Button
                  className="w-full active:scale-[0.97] transition-transform duration-100"
                  onClick={() => router.push("/billing")}
                >
                  View Billing
                </Button>
              </CardContent>
            </Card>

            <Card className="flex flex-col justify-between border">
              <CardHeader className="space-y-2">
                <CardTitle className="text-base font-semibold">Self-Hosted</CardTitle>
                <CardDescription>Full control on your own infrastructure</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="space-y-2 text-sm text-muted-foreground">
                  <div>Deploy on Render, Netlify, EC2, or VPS</div>
                  <div>Bring your own PostgreSQL / Supabase</div>
                  <div>Docker &amp; Docker Compose ready</div>
                  <div>Full source &amp; Flyway migrations</div>
                </div>
                <Button
                  variant="outline"
                  className="w-full active:scale-[0.97] transition-transform duration-100"
                  onClick={() => router.push("/dashboard")}
                >
                  Open Console
                </Button>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>

      {/* Footer */}
      <footer className="border-t bg-muted/20">
        <div className="mx-auto flex max-w-5xl flex-col items-center justify-between gap-4 px-6 py-8 text-sm text-muted-foreground sm:flex-row">
          <div className="font-medium text-foreground">Sordian · Git Governance Gateway</div>
          <div className="flex flex-wrap items-center gap-4">
            <Button variant="link" size="sm" onClick={() => router.push("/dashboard")}>
              Setup Wizard
            </Button>
            <Button variant="link" size="sm" onClick={() => router.push("/policies")}>
              Policies
            </Button>
            <Button variant="link" size="sm" onClick={() => router.push("/audit")}>
              Audit Log
            </Button>
            <Button variant="link" size="sm" onClick={() => router.push("/login")}>
              Sign In
            </Button>
          </div>
        </div>
      </footer>
    </div>
  );
}

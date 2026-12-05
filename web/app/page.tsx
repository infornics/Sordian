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
          <h1 className="text-4xl font-semibold tracking-tight sm:text-6xl sm:leading-[1.08]">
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
            <h2 className="text-2xl font-semibold tracking-tight sm:text-3xl">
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
      </div>
    </div>
  );
}

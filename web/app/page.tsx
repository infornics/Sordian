"use client";

import { useRouter } from "next/navigation";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";

export default function LandingPage() {
  const router = useRouter();

  return (
    <div className="min-h-screen bg-background text-foreground p-8">
      <div className="mx-auto max-w-5xl space-y-12">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <span className="text-xl font-bold tracking-tight">Sordian</span>
            <Badge variant="secondary">Git Governance Gateway</Badge>
          </div>
          <div className="flex items-center gap-3">
            <Button variant="outline" onClick={() => router.push("/login")}>
              Sign In
            </Button>
            <Button onClick={() => router.push("/dashboard")}>Open Console</Button>
          </div>
        </div>

        <Card>
          <CardHeader className="space-y-4">
            <Badge variant="secondary" className="w-fit">
              Zero-Bypass Git Smart HTTP Quarantine
            </Badge>
            <CardTitle className="text-4xl font-bold">
              Enforce branch protection and PR governance before code reaches GitHub.
            </CardTitle>
            <CardDescription className="text-base">
              Sordian intercepts git push traffic, isolates packfiles in a quarantine workspace,
              enforces deterministic branch and linear-history rules, and verifies PR approvals
              with anti-TOCTOU protection.
            </CardDescription>
            <div className="flex gap-3 pt-2">
              <Button onClick={() => router.push("/login")}>Get Started with GitHub or Google</Button>
              <Button variant="outline" onClick={() => router.push("/dashboard")}>
                View Workspace
              </Button>
            </div>
          </CardHeader>
        </Card>

        <Separator />

        <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
          <Card>
            <CardHeader>
              <CardTitle>Free</CardTitle>
              <CardDescription>For individual developers &amp; small teams</CardDescription>
            </CardHeader>
            <CardContent className="space-y-2 text-sm">
              <div>1 Organization</div>
              <div>Up to 3 enrolled repositories</div>
              <div>Protected branch globs &amp; linear history</div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Pro</CardTitle>
              <CardDescription>For growing engineering organizations</CardDescription>
            </CardHeader>
            <CardContent className="space-y-2 text-sm">
              <div>Unlimited repositories</div>
              <div>90-day immutable audit log retention</div>
              <div>Permission drift detection alerts</div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Enterprise</CardTitle>
              <CardDescription>For regulated &amp; high-scale teams</CardDescription>
            </CardHeader>
            <CardContent className="space-y-2 text-sm">
              <div>Dedicated quarantine runners</div>
              <div>Custom SLA &amp; Prometheus metrics</div>
              <div>Self-hosted VPC / EC2 / Render support</div>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}

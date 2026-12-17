"use client";

import { useEffect, useState } from "react";
import { Icon, PageHeader } from "@/components/common";
import { Button } from "@/components/ui/button";
import { apiClient } from "@/lib/api/client";

interface PlanInfo {
  plan: string;
  enrolledRepos: number;
  maxRepos: number;
}

const PRO_FEATURES = [
  "Unlimited enrolled repositories",
  "Pull request merge governance, rechecked just before merging",
  "Scheduled GitHub permission drift detection",
  "Audit event log with secrets scrubbed",
];

export default function BillingPage() {
  const [planInfo, setPlanInfo] = useState<PlanInfo | null>(null);
  const [status, setStatus] = useState<"loading" | "ready" | "error">("loading");

  useEffect(() => {
    apiClient
      .get<PlanInfo>("/api/v1/billing/plan")
      .then((res) => {
        if (typeof res.data?.maxRepos !== "number" || typeof res.data?.enrolledRepos !== "number") {
          throw new Error("Unexpected billing response");
        }
        setPlanInfo(res.data);
        setStatus("ready");
      })
      .catch(() => {
        setPlanInfo(null);
        setStatus("error");
      });
  }, []);

  const pct = planInfo && planInfo.maxRepos > 0 ? Math.min(100, (planInfo.enrolledRepos / planInfo.maxRepos) * 100) : 0;
  const tone = pct >= 100 ? "bad" : pct >= 80 ? "warn" : undefined;
  const remaining = planInfo ? Math.max(0, planInfo.maxRepos - planInfo.enrolledRepos) : 0;

  return (
    <>
      <PageHeader title="Billing" description="Your plan and how much of its repository quota you’re using." />

      <div className="grid items-start gap-4 lg:grid-cols-2">
        <section className="sd-card sd-card-pad sd-rise" style={{ ["--i" as string]: 1 }} aria-labelledby="plan-h">
          <div className="sd-card-head">
            <div>
              <h2 id="plan-h">Current plan</h2>
              <p>Your subscription tier.</p>
            </div>
            <span className="sd-chip" data-tone="accent" data-plain="true">
              {planInfo?.plan ?? "FREE"}
            </span>
          </div>

          {status === "loading" && (
            <div style={{ display: "grid", gap: 12 }} aria-busy="true" aria-label="Loading quota">
              <span className="sd-skel" style={{ height: 36, width: 120 }} />
              <span className="sd-skel" style={{ height: 10 }} />
            </div>
          )}

          {status === "ready" && planInfo && (
            <div style={{ display: "grid", gap: 14 }}>
              <div style={{ display: "flex", alignItems: "baseline", gap: 8 }}>
                <span className="sd-stat-value">{planInfo.enrolledRepos}</span>
                <span className="sd-muted" style={{ fontSize: "1.0625rem" }}>
                  of {planInfo.maxRepos} repositories
                </span>
              </div>
              <div
                className="sd-meter"
                data-tone={tone}
                role="progressbar"
                aria-valuemin={0}
                aria-valuemax={planInfo.maxRepos}
                aria-valuenow={planInfo.enrolledRepos}
                aria-label="Repository quota used"
              >
                <i style={{ width: `${pct}%` }} />
              </div>
              <p style={{ fontSize: "0.875rem" }}>
                {remaining === 0
                  ? "You’ve used every repository in this plan. Upgrade to enroll more."
                  : `${remaining} ${remaining === 1 ? "repository" : "repositories"} left on this plan.`}
              </p>
            </div>
          )}

          {status === "error" && (
            <div className="sd-callout" data-tone="warn" role="status">
              <Icon name="info" />
              <div className="sd-callout-body">
                Couldn’t load live quota usage. Check that the backend is running, then refresh.
              </div>
            </div>
          )}
        </section>

        <section
          className="sd-card sd-card-pad sd-rise"
          style={{ ["--i" as string]: 2, display: "grid", gap: 20 }}
          aria-labelledby="pro-h"
        >
          <div>
            <h2 id="pro-h">Pro (Team)</h2>
            <p style={{ fontSize: "0.875rem", marginTop: 2 }}>Price to be announced.</p>
          </div>
          <ul style={{ display: "grid", gap: 12, listStyle: "none" }}>
            {PRO_FEATURES.map((f) => (
              <li key={f} style={{ display: "flex", gap: 10, fontSize: "0.9375rem", lineHeight: 1.5 }}>
                <Icon name="check" size={18} style={{ flex: "none", marginTop: 2, color: "var(--ink)" }} />
                {f}
              </li>
            ))}
          </ul>
          <div>
            <Button variant="outline">Upgrade to Pro</Button>
          </div>
        </section>
      </div>
    </>
  );
}

"use client";

import Link from "next/link";
import { useState } from "react";
import { CopyButton, EmptyState, ErrorBanner, Icon, PageHeader, Spinner } from "@/components/common";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { env } from "@/lib/env";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export function RepositorySetupWizard() {
  const {
    repositories,
    auditLogs,
    selectedRepoId,
    setSelectedRepoId,
    enrollRepository,
    fetchDashboardData,
    loading,
    error,
  } = useGovernanceStore();
  const [open, setOpen] = useState(false);
  const [org, setOrg] = useState("");
  const [name, setName] = useState("");
  const [installationId, setInstallationId] = useState("");
  const [enrolling, setEnrolling] = useState(false);
  const [enrollError, setEnrollError] = useState<string | null>(null);
  const [repoSearch, setRepoSearch] = useState("");

  const selectedRepo = repositories.find((r) => r.id === selectedRepoId) ?? repositories[0];

  const installationInvalid =
    installationId.trim().length > 0 && !/^\d+$/.test(installationId.trim());
  const canSubmit = !!org.trim() && !!name.trim() && !installationInvalid && !enrolling;

  const handleEnroll = async () => {
    if (!org.trim() || !name.trim() || installationInvalid) return;
    setEnrolling(true);
    setEnrollError(null);
    try {
      await enrollRepository({
        org: org.trim(),
        name: name.trim(),
        githubInstallationId: installationId.trim() ? Number(installationId.trim()) : undefined,
      });
      setOrg("");
      setName("");
      setInstallationId("");
      setOpen(false);
    } catch (err: unknown) {
      setEnrollError(
        (err as { response?: { data?: { error?: string } } })?.response?.data?.error ??
          "Couldn’t enroll this repository. Check the details and try again.",
      );
    } finally {
      setEnrolling(false);
    }
  };

  const pushCommand = selectedRepo
    ? `git remote set-url --push origin ${env.sordianGitHost}/${selectedRepo.org}/${selectedRepo.name}.git`
    : "";

  const driftCount = repositories.filter((r) => r.driftDetected).length;
  const rejected = auditLogs.filter((l) => l.decision === "REJECTED").length;
  const initialLoad = loading && repositories.length === 0;

  const stats = [
    { label: "Enrolled repositories", value: repositories.length, hint: "Governed by Sordian" },
    {
      label: "Protected",
      value: repositories.length - driftCount,
      hint: "No drift detected",
    },
    {
      label: "Needs attention",
      value: driftCount,
      hint: driftCount ? "Permission drift detected" : "Nothing to review",
      tone: driftCount ? "bad" : undefined,
    },
    {
      label: "Rejected pushes",
      value: rejected,
      hint: "In recent activity",
    },
  ];

  return (
    <>
      <PageHeader
        title="Repositories"
        description="Repositories synced from your Sordian GitHub App installation."
      />

      {error && <ErrorBanner message={error} onRetry={() => void fetchDashboardData()} />}

      <div className="sd-stats">
        {stats.map((s, i) => (
          <div
            key={s.label}
            className="sd-card sd-stat sd-rise"
            style={{ ["--i" as string]: i + 1 }}
            data-tone={s.tone}
          >
            <span className="sd-stat-label">{s.label}</span>
            {initialLoad ? (
              <span className="sd-skel" style={{ height: 36, width: 56, marginBlock: 2 }} />
            ) : (
              <span className="sd-stat-value">{s.value}</span>
            )}
            <span className="sd-stat-hint">{s.hint}</span>
          </div>
        ))}
      </div>

      {initialLoad ? (
        <div className="sd-card sd-card-pad" aria-busy="true" aria-label="Loading repositories">
          <div style={{ display: "grid", gap: 12 }}>
            <span className="sd-skel" style={{ height: 20, width: 180 }} />
            <span className="sd-skel" style={{ height: 56 }} />
            <span className="sd-skel" style={{ height: 56 }} />
          </div>
        </div>
      ) : !selectedRepo ? (
        <div className="sd-card sd-rise" style={{ ["--i" as string]: 5 }}>
          <EmptyState
            icon="repos"
            title="Enroll your first repository"
            description="Sordian checks every push and merge against your rules. Enrolling takes under a minute: add the repository, then point its push remote at Sordian."
            action={
              <Button size="lg" onClick={() => setOpen(true)}>
                <Icon name="plus" /> Enroll repository
              </Button>
            }
          />
        </div>
      ) : (
        <div className="grid items-start gap-4 lg:grid-cols-[minmax(0,5fr)_minmax(0,7fr)]">
          <section className="sd-card sd-rise" style={{ ["--i" as string]: 5 }} aria-labelledby="repo-list">
            <div className="sd-card-pad space-y-3" style={{ paddingBottom: 12 }}>
              <h2 id="repo-list">Connected repositories</h2>
              <Input
                placeholder="Search repositories..."
                value={repoSearch}
                onChange={(e) => setRepoSearch(e.target.value)}
              />
            </div>
            <div className="sd-list">
              {repositories
                .filter((repo) =>
                  `${repo.org}/${repo.name}`.toLowerCase().includes(repoSearch.toLowerCase())
                )
                .map((repo) => (
                <button
                  key={repo.id}
                  type="button"
                  className="sd-row"
                  aria-pressed={repo.id === selectedRepo.id}
                  onClick={() => setSelectedRepoId(repo.id)}
                >
                  <div className="sd-row-main">
                    <span className="sd-row-title">
                      {repo.org}/{repo.name}
                    </span>
                    <span className="sd-row-sub sd-mono">{repo.defaultBranch}</span>
                  </div>
                  {repo.driftDetected ? (
                    <span className="sd-chip" data-tone="bad">
                      Drift
                    </span>
                  ) : (
                    <span className="sd-chip" data-tone="ok">
                      Protected
                    </span>
                  )}
                </button>
              ))}
            </div>
          </section>

          <section
            className="sd-card sd-card-pad sd-rise"
            style={{ ["--i" as string]: 6, display: "grid", gap: 20 }}
            aria-labelledby="repo-setup"
          >
            <div className="sd-card-head" style={{ marginBottom: 0 }}>
              <div>
                <h2 id="repo-setup">
                  {selectedRepo.org}/{selectedRepo.name}
                </h2>
                <p>Route pushes for this repository through Sordian.</p>
              </div>
              <span className="sd-chip" data-tone={selectedRepo.isActive ? "ok" : undefined}>
                {selectedRepo.isActive ? "Active" : "Inactive"}
              </span>
            </div>

            {selectedRepo.driftDetected && (
              <div className="sd-callout" data-tone="bad" role="alert">
                <Icon name="alert" />
                <div className="sd-callout-body">
                  Sordian detected a permission drift on this repository. Review recent activity in the{" "}
                  <Link href="/audit" style={{ textDecoration: "underline", textUnderlineOffset: 3 }}>
                    audit log
                  </Link>
                  .
                </div>
              </div>
            )}

            <ol className="sd-steps">
              <li>
                <span className="sd-step-n">1</span>
                <div style={{ display: "grid", gap: 10 }}>
                  <div>
                    <h3>Point your push remote at Sordian</h3>
                    <p>Run this once inside a local clone. Fetching still comes from GitHub.</p>
                  </div>
                  <div className="sd-code">
                    <code className="sd-mono">{pushCommand}</code>
                    <CopyButton text={pushCommand} variant="ghost" size="default" className="sd-copy" />
                  </div>
                </div>
              </li>
              <li>
                <span className="sd-step-n">2</span>
                <div>
                  <h3>Set your rules</h3>
                  <p>Choose protected branches, approvals and history rules.</p>
                  <Link
                    href="/policies"
                    className="sd-linkbtn"
                    style={{ width: "auto", minHeight: 36, padding: 0, color: "var(--ink)", fontWeight: 600 }}
                  >
                    Open policies <Icon name="arrow" size={16} />
                  </Link>
                </div>
              </li>
              <li>
                <span className="sd-step-n">3</span>
                <div>
                  <h3>Push as usual</h3>
                  <p>Each accepted or rejected push shows up in the audit log.</p>
                  <Link
                    href="/audit"
                    className="sd-linkbtn"
                    style={{ width: "auto", minHeight: 36, padding: 0, color: "var(--ink)", fontWeight: 600 }}
                  >
                    View audit log <Icon name="arrow" size={16} />
                  </Link>
                </div>
              </li>
            </ol>
          </section>
        </div>
      )}

      <Dialog
        open={open}
        onOpenChange={(next) => {
          setOpen(next);
          if (!next) setEnrollError(null);
        }}
      >
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Enroll a repository</DialogTitle>
            <DialogDescription>
              Add a private repository from your GitHub organization. You can set its rules right after.
            </DialogDescription>
          </DialogHeader>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              void handleEnroll();
            }}
            style={{ display: "grid", gap: 16 }}
          >
            <div className="grid gap-4 sm:grid-cols-2">
              <div className="grid gap-2">
                <Label htmlFor="enroll-org">Organization</Label>
                <Input
                  id="enroll-org"
                  placeholder="infornics"
                  value={org}
                  autoFocus
                  autoComplete="off"
                  autoCapitalize="none"
                  spellCheck={false}
                  onChange={(e) => setOrg(e.target.value)}
                />
              </div>
              <div className="grid gap-2">
                <Label htmlFor="enroll-repo">Repository</Label>
                <Input
                  id="enroll-repo"
                  placeholder="test-repo"
                  value={name}
                  autoComplete="off"
                  autoCapitalize="none"
                  spellCheck={false}
                  onChange={(e) => setName(e.target.value)}
                />
              </div>
            </div>
            <div className="grid gap-2">
              <Label htmlFor="enroll-inst">
                Installation ID <span className="sd-faint" style={{ fontWeight: 400 }}>(optional)</span>
              </Label>
              <Input
                id="enroll-inst"
                placeholder="189258025"
                inputMode="numeric"
                value={installationId}
                aria-invalid={installationInvalid}
                aria-describedby="enroll-inst-help"
                onChange={(e) => setInstallationId(e.target.value)}
              />
              <p
                id="enroll-inst-help"
                style={{ fontSize: "0.8125rem", color: installationInvalid ? "var(--bad)" : undefined }}
              >
                {installationInvalid
                  ? "Use digits only."
                  : "The number at the end of your GitHub App installation URL."}
              </p>
            </div>

            {enrollError && (
              <div className="sd-callout" data-tone="bad" role="alert">
                <Icon name="alert" />
                <div className="sd-callout-body">{enrollError}</div>
              </div>
            )}

            <DialogFooter>
              <Button type="button" variant="ghost" onClick={() => setOpen(false)}>
                Cancel
              </Button>
              <Button type="submit" disabled={!canSubmit}>
                {enrolling ? (
                  <>
                    <Spinner /> Enrolling…
                  </>
                ) : (
                  "Enroll repository"
                )}
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
    </>
  );
}

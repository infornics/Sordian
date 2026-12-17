"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { Icon } from "@/components/common";
import { EmptyState, PageHeader, Spinner } from "@/components/common";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Slider } from "@/components/ui/slider";
import { Switch } from "@/components/ui/switch";
import { PolicyConfig, useGovernanceStore } from "@/store/useGovernanceStore";

const EMPTY_POLICY: PolicyConfig = {
  protectedBranchPatterns: "",
  minApprovals: 1,
  allowAuthorApproval: false,
  enforceLinearHistory: true,
  allowBranchDeletion: false,
};

const SUGGESTIONS = ["main", "release/*", "hotfix/*"];

function parsePatterns(value: string) {
  return value
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
}

function samePolicy(a: PolicyConfig, b: PolicyConfig) {
  return (
    parsePatterns(a.protectedBranchPatterns).join(",") ===
      parsePatterns(b.protectedBranchPatterns).join(",") &&
    a.minApprovals === b.minApprovals &&
    a.allowAuthorApproval === b.allowAuthorApproval &&
    a.enforceLinearHistory === b.enforceLinearHistory &&
    a.allowBranchDeletion === b.allowBranchDeletion
  );
}

function ToggleRow({
  id,
  title,
  description,
  checked,
  onChange,
}: {
  id: string;
  title: string;
  description: string;
  checked: boolean;
  onChange: (v: boolean) => void;
}) {
  return (
    <div className="sd-setting">
      <div style={{ minWidth: 0 }}>
        <Label htmlFor={id} style={{ display: "block" }}>
          {title}
        </Label>
        <p id={`${id}-desc`}>{description}</p>
      </div>
      <Switch id={id} checked={checked} onCheckedChange={onChange} aria-describedby={`${id}-desc`} />
    </div>
  );
}

export function VisualPolicyEditor() {
  const { selectedRepoId, setSelectedRepoId, repositories, policies, savePolicy, loading } =
    useGovernanceStore();
  const current = selectedRepoId ? policies[selectedRepoId] : undefined;
  const [draft, setDraft] = useState<PolicyConfig>(current ?? EMPTY_POLICY);
  const [saved, setSaved] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);

  useEffect(() => {
    setDraft(current ?? EMPTY_POLICY);
  }, [current, selectedRepoId]);

  const repoItems = repositories.map((r) => ({ value: r.id, label: `${r.org}/${r.name}` }));

  const picker = repositories.length > 0 && (
    <Select
      value={selectedRepoId ?? undefined}
      onValueChange={(v) => v && setSelectedRepoId(v)}
      items={repoItems}
    >
      <SelectTrigger className="w-[260px] max-w-full" aria-label="Repository">
        <SelectValue placeholder="Choose a repository" />
      </SelectTrigger>
      <SelectContent>
        {repoItems.map((r) => (
          <SelectItem key={r.value} value={r.value}>
            {r.label}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  );

  if (!selectedRepoId) {
    return (
      <>
        <PageHeader title="Policies" description="Rules Sordian enforces on pushes and merges." />
        <div className="sd-card">
          {loading ? (
            <div className="sd-empty">
              <Spinner />
            </div>
          ) : (
            <EmptyState
              icon="shield"
              title="No repository selected"
              description="Enroll a repository first. Its rules will appear here."
              action={
                <Link href="/dashboard">
                  <Button>
                    Go to repositories <Icon name="arrow" />
                  </Button>
                </Link>
              }
            />
          )}
        </div>
      </>
    );
  }

  const patterns = parsePatterns(draft.protectedBranchPatterns);
  const isValidGlob = draft.protectedBranchPatterns
    .split(",")
    .map((s) => s.trim())
    .every((p) => p.length === 0 || !p.includes(" "));
  const dirty = !samePolicy(draft, current ?? EMPTY_POLICY);

  const handleSave = async () => {
    setSaving(true);
    setSaveError(null);
    try {
      await savePolicy(selectedRepoId, draft);
      setSaved(true);
      setTimeout(() => setSaved(false), 2000);
    } catch (err: unknown) {
      setSaveError(
        (err as { response?: { data?: { error?: string } } })?.response?.data?.error ??
          "Couldn’t save the policy. Try again.",
      );
    } finally {
      setSaving(false);
    }
  };

  const addPattern = (p: string) => {
    if (patterns.includes(p)) return;
    setDraft({ ...draft, protectedBranchPatterns: [...patterns, p].join(", ") });
  };

  const approvalsText =
    draft.minApprovals === 0
      ? "Pull requests can merge without approvals."
      : `Pull requests need ${draft.minApprovals} approval${draft.minApprovals > 1 ? "s" : ""}${
          draft.allowAuthorApproval ? ", and authors may approve their own." : " from someone other than the author."
        }`;

  const summary = [
    patterns.length
      ? `Direct pushes to ${patterns.join(", ")} are blocked.`
      : "No branches are protected yet.",
    approvalsText,
    draft.enforceLinearHistory ? "Force-pushes are blocked." : "Force-pushes are allowed.",
    draft.allowBranchDeletion ? "Branches can be deleted." : "Branch deletion is blocked.",
  ];

  return (
    <>
      <PageHeader
        title="Policies"
        description="Rules Sordian enforces on pushes and pull request merges for this repository."
        actions={picker}
      />

      <div className="grid items-start gap-4 lg:grid-cols-[minmax(0,7fr)_minmax(0,4fr)]">
        <div style={{ display: "grid", gap: 16 }}>
          <section className="sd-card sd-card-pad sd-rise" style={{ ["--i" as string]: 1 }}>
            <div className="sd-card-head">
              <div>
                <h2>Protected branches</h2>
                <p>Developers can’t push directly to branches that match these patterns.</p>
              </div>
              <span className="sd-chip" data-tone={isValidGlob ? "ok" : "bad"}>
                {isValidGlob ? "Valid" : "Invalid"}
              </span>
            </div>
            <div style={{ display: "grid", gap: 12 }}>
              <Label htmlFor="protected-globs">Branch patterns, separated by commas</Label>
              <Input
                id="protected-globs"
                className="sd-mono"
                placeholder="main, release/*"
                value={draft.protectedBranchPatterns}
                aria-invalid={!isValidGlob}
                aria-describedby="glob-help"
                autoComplete="off"
                autoCapitalize="none"
                spellCheck={false}
                onChange={(e) => setDraft({ ...draft, protectedBranchPatterns: e.target.value })}
              />
              <p
                id="glob-help"
                style={{ fontSize: "0.8125rem", color: isValidGlob ? undefined : "var(--bad)" }}
                role={isValidGlob ? undefined : "alert"}
              >
                {isValidGlob
                  ? "Use exact names like main, or globs like release/*."
                  : "Patterns can’t contain spaces. Separate several with commas."}
              </p>
              {isValidGlob && (
                <div className="sd-tags" aria-label="Protected patterns">
                  {patterns.map((p) => (
                    <span key={p} className="sd-tag">
                      <Icon name="lock" size={14} />
                      {p}
                    </span>
                  ))}
                  {SUGGESTIONS.filter((s) => !patterns.includes(s)).map((s) => (
                    <button
                      key={s}
                      type="button"
                      className="sd-suggest"
                      onClick={() => addPattern(s)}
                      aria-label={`Add ${s}`}
                    >
                      <Icon name="plus" size={14} />
                      {s}
                    </button>
                  ))}
                </div>
              )}
            </div>
          </section>

          <section className="sd-card sd-card-pad sd-rise" style={{ ["--i" as string]: 2 }}>
            <div className="sd-card-head">
              <div>
                <h2>Pull request approvals</h2>
                <p>How many reviewers must approve before Sordian merges.</p>
              </div>
            </div>
            <div style={{ display: "grid", gap: 14 }}>
              <div style={{ display: "flex", alignItems: "baseline", justifyContent: "space-between" }}>
                <Label htmlFor="min-approvals">Minimum approvals</Label>
                <span className="sd-stat-value" aria-live="polite">
                  {draft.minApprovals}
                </span>
              </div>
              <Slider
                id="min-approvals"
                aria-label="Minimum approvals"
                min={0}
                max={5}
                step={1}
                value={[draft.minApprovals]}
                onValueChange={(val) => {
                  const next = Array.isArray(val) ? val[0] : val;
                  setDraft({ ...draft, minApprovals: next ?? 1 });
                }}
              />
              <div
                aria-hidden="true"
                className="sd-faint sd-num"
                style={{ display: "flex", justifyContent: "space-between", fontSize: "0.75rem" }}
              >
                {[0, 1, 2, 3, 4, 5].map((n) => (
                  <span key={n}>{n}</span>
                ))}
              </div>
            </div>
            <ToggleRow
              id="allow-author"
              title="Allow author self-approval"
              description="Let the person who opened a pull request count as one of its approvals."
              checked={draft.allowAuthorApproval}
              onChange={(checked) => setDraft({ ...draft, allowAuthorApproval: checked })}
            />
          </section>

          <section className="sd-card sd-card-pad sd-rise" style={{ ["--i" as string]: 3 }}>
            <div className="sd-card-head" style={{ marginBottom: 0 }}>
              <div>
                <h2>History and branches</h2>
                <p>Keep a clean, trustworthy commit history.</p>
              </div>
            </div>
            <ToggleRow
              id="linear-history"
              title="Enforce linear history"
              description="Block force-pushes and other updates that rewrite history."
              checked={draft.enforceLinearHistory}
              onChange={(checked) => setDraft({ ...draft, enforceLinearHistory: checked })}
            />
            <ToggleRow
              id="branch-delete"
              title="Allow branch deletion"
              description="When off, branches can’t be deleted through Sordian."
              checked={draft.allowBranchDeletion}
              onChange={(checked) => setDraft({ ...draft, allowBranchDeletion: checked })}
            />
          </section>
        </div>

        <aside
          className="sd-card sd-card-pad sd-rise lg:sticky lg:top-24"
          style={{ ["--i" as string]: 4 }}
          aria-labelledby="policy-summary"
        >
          <div className="sd-card-head">
            <div>
              <h2 id="policy-summary">What this means</h2>
              <p>A plain-language preview of your rules.</p>
            </div>
          </div>
          <ul style={{ display: "grid", gap: 14, listStyle: "none" }}>
            {summary.map((line) => (
              <li key={line} style={{ display: "flex", gap: 10, fontSize: "0.9375rem", lineHeight: 1.5 }}>
                <Icon name="check" size={18} style={{ flex: "none", marginTop: 2, color: "var(--ink)" }} />
                <span>{line}</span>
              </li>
            ))}
          </ul>
        </aside>
      </div>

      {(dirty || saved || saveError) && (
        <div className="sd-savebar" role="region" aria-label="Save changes">
          {saveError ? (
            <span style={{ color: "var(--bad)" }} role="alert">
              {saveError}
            </span>
          ) : saved && !dirty ? (
            <span style={{ color: "var(--ok)" }} role="status">
              Policy saved
            </span>
          ) : (
            <span>You have unsaved changes</span>
          )}
          {dirty && (
            <>
              <Button
                variant="ghost"
                onClick={() => {
                  setDraft(current ?? EMPTY_POLICY);
                  setSaveError(null);
                }}
                disabled={saving}
              >
                Discard
              </Button>
              <Button onClick={handleSave} disabled={!isValidGlob || saving}>
                {saving ? (
                  <>
                    <Spinner /> Saving…
                  </>
                ) : (
                  "Save policy"
                )}
              </Button>
            </>
          )}
        </div>
      )}
    </>
  );
}

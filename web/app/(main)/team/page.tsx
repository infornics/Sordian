"use client";

import { useState } from "react";
import { Icon, PageHeader } from "@/components/common";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

const ROLES = ["OWNER", "ADMIN", "DEVELOPER", "VIEWER"];

export default function TeamPage() {
  const [tokenName, setTokenName] = useState("");
  const [generatedNote, setGeneratedNote] = useState<string | null>(null);

  const handleGenerate = () => {
    if (!tokenName.trim()) return;
    setGeneratedNote(`Token "${tokenName.trim()}" ready to issue via POST /api/v1/tokens.`);
    setTokenName("");
  };

  return (
    <>
      <PageHeader
        title="Team & tokens"
        description="Organization roles and the Git push tokens developers use to push through Sordian."
        actions={
          <span className="sd-chip" data-tone="accent">
            RBAC enabled
          </span>
        }
      />

      <div className="grid items-start gap-4 lg:grid-cols-[minmax(0,7fr)_minmax(0,4fr)]">
        <section className="sd-card sd-card-pad sd-rise" style={{ ["--i" as string]: 1 }}>
          <div className="sd-card-head">
            <div>
              <h2>Git push tokens</h2>
              <p>Each developer gets their own token, so every push is attributed to a person.</p>
            </div>
            <div className="sd-empty-icon" style={{ width: 40, height: 40, borderRadius: 12, flex: "none" }}>
              <Icon name="key" />
            </div>
          </div>

          <form
            onSubmit={(e) => {
              e.preventDefault();
              handleGenerate();
            }}
            style={{ display: "grid", gap: 12 }}
          >
            <Label htmlFor="token-name">Token name</Label>
            <div style={{ display: "flex", gap: 12, flexWrap: "wrap" }}>
              <Input
                id="token-name"
                placeholder="laptop-cli"
                value={tokenName}
                autoComplete="off"
                autoCapitalize="none"
                spellCheck={false}
                onChange={(e) => setTokenName(e.target.value)}
                style={{ flex: "1 1 220px", maxWidth: 360 }}
              />
              <Button type="submit" disabled={!tokenName.trim()}>
                Generate token
              </Button>
            </div>
            <p style={{ fontSize: "0.8125rem" }}>
              Name it after the device or tool, like <span className="sd-mono">laptop-cli</span> or{" "}
              <span className="sd-mono">ci-runner</span>.
            </p>
          </form>

          {generatedNote && (
            <div className="sd-callout" data-tone="ok" role="status" style={{ marginTop: 16 }}>
              <Icon name="check" />
              <div className="sd-callout-body">{generatedNote}</div>
            </div>
          )}
        </section>

        <section className="sd-card sd-card-pad sd-rise" style={{ ["--i" as string]: 2 }}>
          <div className="sd-card-head">
            <div>
              <h2>Roles</h2>
              <p>Access in your organization is assigned by role.</p>
            </div>
          </div>
          <ul style={{ display: "grid", gap: 10, listStyle: "none" }}>
            {ROLES.map((role) => (
              <li
                key={role}
                style={{
                  display: "flex",
                  alignItems: "center",
                  gap: 12,
                  padding: "12px 14px",
                  border: "1px solid var(--line)",
                  borderRadius: 14,
                }}
              >
                <Icon name="users" size={18} style={{ color: "var(--fg3)" }} />
                <span className="sd-mono" style={{ fontWeight: 600 }}>
                  {role}
                </span>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </>
  );
}

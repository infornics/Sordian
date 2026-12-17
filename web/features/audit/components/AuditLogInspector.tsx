"use client";

import { useState } from "react";
import { CopyButton, EmptyState, ErrorBanner, Icon, PageHeader } from "@/components/common";
import { formatWhen } from "@/lib/format";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { AuditLogItem, useGovernanceStore } from "@/store/useGovernanceStore";

const PAGE_SIZE = 25;
const FILTERS = ["ALL", "ACCEPTED", "REJECTED", "RECONCILED"] as const;
const FILTER_LABEL: Record<(typeof FILTERS)[number], string> = {
  ALL: "All",
  ACCEPTED: "Accepted",
  REJECTED: "Rejected",
  RECONCILED: "Reconciled",
};

const TONE: Record<AuditLogItem["decision"], "ok" | "bad" | "warn"> = {
  ACCEPTED: "ok",
  REJECTED: "bad",
  RECONCILED: "warn",
};

function DecisionChip({ decision }: { decision: AuditLogItem["decision"] }) {
  return (
    <span className="sd-chip" data-tone={TONE[decision]}>
      {FILTER_LABEL[decision]}
    </span>
  );
}

export function AuditLogInspector() {
  const { auditLogs, loading, error, fetchDashboardData } = useGovernanceStore();
  const [search, setSearch] = useState("");
  const [decisionFilter, setDecisionFilter] = useState<string>("ALL");
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [visible, setVisible] = useState(PAGE_SIZE);

  const q = search.toLowerCase();
  const filtered = auditLogs.filter((item) => {
    const matchesSearch =
      item.actor.toLowerCase().includes(q) ||
      item.repository.toLowerCase().includes(q) ||
      item.refName.toLowerCase().includes(q);
    const matchesDecision = decisionFilter === "ALL" || item.decision === decisionFilter;
    return matchesSearch && matchesDecision;
  });

  const counts = (d: string) =>
    d === "ALL" ? auditLogs.length : auditLogs.filter((l) => l.decision === d).length;

  const selectedIndex = filtered.findIndex((l) => l.id === selectedId);
  const selectedLog = selectedIndex >= 0 ? filtered[selectedIndex] : null;
  const shown = filtered.slice(0, visible);
  const hasFilters = search.length > 0 || decisionFilter !== "ALL";

  const clear = () => {
    setSearch("");
    setDecisionFilter("ALL");
  };

  const when = selectedLog ? formatWhen(selectedLog.createdAt) : null;

  return (
    <>
      <PageHeader
        title="Audit log"
        description="Every push decision Sordian has made, with the reason behind it."
      />

      {error && <ErrorBanner message={error} onRetry={() => void fetchDashboardData()} />}

      <div className="sd-rise" style={{ display: "flex", flexWrap: "wrap", gap: 12, alignItems: "center" }}>
        <div style={{ position: "relative", flex: "1 1 260px", maxWidth: 420 }}>
          <Icon
            name="search"
            size={18}
            style={{ position: "absolute", left: 14, top: 11, color: "var(--fg3)", pointerEvents: "none" }}
          />
          <Input
            type="search"
            aria-label="Filter by actor, repository or ref"
            placeholder="Search actor, repository or ref"
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setVisible(PAGE_SIZE);
            }}
            style={{ paddingLeft: 42 }}
          />
        </div>
        <div className="sd-seg" role="radiogroup" aria-label="Decision">
          {FILTERS.map((f) => (
            <button
              key={f}
              type="button"
              role="radio"
              aria-checked={decisionFilter === f}
              onClick={() => {
                setDecisionFilter(f);
                setVisible(PAGE_SIZE);
              }}
            >
              {FILTER_LABEL[f]} <small>{counts(f)}</small>
            </button>
          ))}
        </div>
      </div>

      {loading && auditLogs.length === 0 ? (
        <div className="sd-card sd-card-pad" aria-busy="true" aria-label="Loading audit log">
          <div style={{ display: "grid", gap: 12 }}>
            {[0, 1, 2, 3, 4].map((i) => (
              <span key={i} className="sd-skel" style={{ height: 44 }} />
            ))}
          </div>
        </div>
      ) : auditLogs.length === 0 ? (
        <div className="sd-card">
          <EmptyState
            icon="log"
            title="No pushes recorded yet"
            description="Once developers push through Sordian, every accepted and rejected push shows up here with its reason."
          />
        </div>
      ) : filtered.length === 0 ? (
        <div className="sd-card">
          <EmptyState
            icon="search"
            title="Nothing matches your filters"
            description="Try a different search term or decision."
            action={
              hasFilters && (
                <Button variant="outline" onClick={clear}>
                  Clear filters
                </Button>
              )
            }
          />
        </div>
      ) : (
        <>
          <p className="sd-faint" style={{ fontSize: "0.8125rem" }} role="status" aria-live="polite">
            Showing {shown.length} of {filtered.length} {filtered.length === 1 ? "event" : "events"}
          </p>

          {/* desktop table */}
          <div className="sd-table-wrap sd-only-desktop sd-rise" style={{ ["--i" as string]: 1 }}>
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>When</TableHead>
                  <TableHead>Actor</TableHead>
                  <TableHead>Repository</TableHead>
                  <TableHead>Ref</TableHead>
                  <TableHead>Decision</TableHead>
                  <TableHead className="w-10">
                    <span className="sr-only">Details</span>
                  </TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {shown.map((log) => {
                  const w = formatWhen(log.createdAt);
                  return (
                    <TableRow
                      key={log.id}
                      className="sd-tr-click"
                      onClick={() => setSelectedId(log.id)}
                    >
                      <TableCell className="sd-faint" title={w.absolute}>
                        {w.relative}
                      </TableCell>
                      <TableCell>
                        <button
                          type="button"
                          className="sd-linklike"
                          onClick={(e) => {
                            e.stopPropagation();
                            setSelectedId(log.id);
                          }}
                          aria-label={`Inspect push by ${log.actor} to ${log.refName}`}
                        >
                          {log.actor}
                        </button>
                      </TableCell>
                      <TableCell>{log.repository}</TableCell>
                      <TableCell>
                        <code className="sd-mono">{log.refName}</code>
                      </TableCell>
                      <TableCell>
                        <DecisionChip decision={log.decision} />
                      </TableCell>
                      <TableCell className="text-right sd-faint">
                        <Icon name="chevron" size={16} />
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          </div>

          {/* mobile list */}
          <div className="sd-card sd-show-mobile sd-rise" style={{ ["--i" as string]: 1 }}>
            <div className="sd-list" style={{ width: "100%" }}>
              {shown.map((log) => (
                <button key={log.id} type="button" className="sd-row" onClick={() => setSelectedId(log.id)}>
                  <div className="sd-row-main">
                    <span className="sd-row-title">{log.actor}</span>
                    <span className="sd-row-sub sd-mono" style={{ overflow: "hidden", textOverflow: "ellipsis" }}>
                      {log.repository} · {log.refName}
                    </span>
                    <span className="sd-row-sub">{formatWhen(log.createdAt).relative}</span>
                  </div>
                  <DecisionChip decision={log.decision} />
                </button>
              ))}
            </div>
          </div>

          {filtered.length > shown.length && (
            <div style={{ display: "grid", placeItems: "center" }}>
              <Button variant="outline" onClick={() => setVisible((v) => v + PAGE_SIZE)}>
                Show {Math.min(PAGE_SIZE, filtered.length - shown.length)} more
              </Button>
            </div>
          )}
        </>
      )}

      <Dialog open={!!selectedLog} onOpenChange={(open) => !open && setSelectedId(null)}>
        <DialogContent side="right">
          <DialogHeader>
            <DialogTitle>Push details</DialogTitle>
            <DialogDescription>
              {selectedLog ? `${selectedLog.actor} · ${when?.relative}` : ""}
            </DialogDescription>
          </DialogHeader>
          {selectedLog && when && (
            <div style={{ display: "grid", gap: 20 }}>
              <div
                className="sd-callout"
                data-tone={TONE[selectedLog.decision]}
                style={{ alignItems: "flex-start" }}
              >
                <Icon name={selectedLog.decision === "ACCEPTED" ? "check" : "alert"} />
                <div className="sd-callout-body">
                  <strong>{FILTER_LABEL[selectedLog.decision]}</strong>
                  <p style={{ color: "var(--fg2)", marginTop: 2 }}>
                    {selectedLog.reason || "No diagnostics were recorded for this push."}
                  </p>
                </div>
              </div>

              <dl style={{ display: "grid", gap: 16, margin: 0 }}>
                <div className="sd-field">
                  <dt>Repository</dt>
                  <dd>{selectedLog.repository}</dd>
                </div>
                <div className="sd-field">
                  <dt>Actor</dt>
                  <dd>{selectedLog.actor}</dd>
                </div>
                <div className="sd-field">
                  <dt>Time</dt>
                  <dd>{when.absolute}</dd>
                </div>
                <div className="sd-field">
                  <dt>Ref</dt>
                  <dd>
                    <code className="sd-mono">{selectedLog.refName}</code>
                  </dd>
                </div>
                <div className="sd-field">
                  <dt>Before</dt>
                  <dd>
                    <div className="sd-oid">
                      <code className="sd-mono">{selectedLog.oldOid}</code>
                      <CopyButton text={selectedLog.oldOid} label="Copy old commit" size="icon-sm" />
                    </div>
                  </dd>
                </div>
                <div className="sd-field">
                  <dt>After</dt>
                  <dd>
                    <div className="sd-oid">
                      <code className="sd-mono">{selectedLog.newOid}</code>
                      <CopyButton text={selectedLog.newOid} label="Copy new commit" size="icon-sm" />
                    </div>
                  </dd>
                </div>
                <div className="sd-field">
                  <dt>Correlation ID</dt>
                  <dd>
                    <div className="sd-oid">
                      <code className="sd-mono">{selectedLog.correlationId}</code>
                      <CopyButton text={selectedLog.correlationId} label="Copy correlation ID" size="icon-sm" />
                    </div>
                  </dd>
                </div>
              </dl>

              <div style={{ display: "flex", gap: 8, justifyContent: "space-between" }}>
                <Button
                  variant="outline"
                  disabled={selectedIndex <= 0}
                  onClick={() => setSelectedId(filtered[selectedIndex - 1].id)}
                >
                  <Icon name="arrow" style={{ transform: "scaleX(-1)" }} /> Previous
                </Button>
                <Button
                  variant="outline"
                  disabled={selectedIndex >= filtered.length - 1}
                  onClick={() => setSelectedId(filtered[selectedIndex + 1].id)}
                >
                  Next <Icon name="arrow" />
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </>
  );
}

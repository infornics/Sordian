"use client";

import { useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { AuditLogItem, useGovernanceStore } from "@/store/useGovernanceStore";

export function AuditLogInspector() {
  const { auditLogs } = useGovernanceStore();
  const [search, setSearch] = useState("");
  const [decisionFilter, setDecisionFilter] = useState<string>("ALL");
  const [selectedLog, setSelectedLog] = useState<AuditLogItem | null>(null);

  const filtered = auditLogs.filter((item) => {
    const matchesSearch =
      item.actor.toLowerCase().includes(search.toLowerCase()) ||
      item.repository.toLowerCase().includes(search.toLowerCase()) ||
      item.refName.toLowerCase().includes(search.toLowerCase());
    const matchesDecision = decisionFilter === "ALL" || item.decision === decisionFilter;
    return matchesSearch && matchesDecision;
  });

  return (
    <Card>
      <CardHeader>
        <CardTitle>Real-Time Audit Log & Push Inspector</CardTitle>
        <CardDescription>
          Filter push decisions and inspect correlation IDs, ref changes, and policy diagnostics.
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex flex-wrap gap-3">
          <Input
            placeholder="Filter by actor, repository, or ref..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="max-w-sm"
          />
          <Select value={decisionFilter} onValueChange={(v) => setDecisionFilter(v ?? "ALL")}>
            <SelectTrigger className="w-[180px]">
              <SelectValue placeholder="Decision" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Decisions</SelectItem>
              <SelectItem value="ACCEPTED">ACCEPTED</SelectItem>
              <SelectItem value="REJECTED">REJECTED</SelectItem>
              <SelectItem value="RECONCILED">RECONCILED</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Actor</TableHead>
              <TableHead>Repository</TableHead>
              <TableHead>Ref</TableHead>
              <TableHead>Decision</TableHead>
              <TableHead className="text-right">Details</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {filtered.map((log) => (
              <TableRow key={log.id}>
                <TableCell className="font-medium">{log.actor}</TableCell>
                <TableCell>{log.repository}</TableCell>
                <TableCell className="font-mono text-xs">{log.refName}</TableCell>
                <TableCell>
                  <Badge variant={log.decision === "REJECTED" ? "destructive" : "secondary"}>
                    {log.decision}
                  </Badge>
                </TableCell>
                <TableCell className="text-right">
                  <Button variant="outline" size="sm" onClick={() => setSelectedLog(log)}>
                    Inspect
                  </Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>

        <Dialog open={!!selectedLog} onOpenChange={(open) => !open && setSelectedLog(null)}>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Push Audit Details</DialogTitle>
              <DialogDescription>Correlation ID: {selectedLog?.correlationId}</DialogDescription>
            </DialogHeader>
            {selectedLog && (
              <div className="space-y-2 text-sm">
                <div>Repository: {selectedLog.repository}</div>
                <div>Actor: {selectedLog.actor}</div>
                <div className="font-mono text-xs">
                  {selectedLog.oldOid.slice(0, 8)} → {selectedLog.newOid.slice(0, 8)} ({selectedLog.refName})
                </div>
                <div>Diagnostics: {selectedLog.reason}</div>
              </div>
            )}
          </DialogContent>
        </Dialog>
      </CardContent>
    </Card>
  );
}

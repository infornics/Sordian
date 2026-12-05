"use client";

import { useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Slider } from "@/components/ui/slider";
import { Switch } from "@/components/ui/switch";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export function VisualPolicyEditor() {
  const { selectedRepoId, policies, updatePolicy } = useGovernanceStore();
  const current = policies[selectedRepoId];
  const [draft, setDraft] = useState(current);
  const [saved, setSaved] = useState(false);

  const isValidGlob = draft.protectedBranchPatterns
    .split(",")
    .map((s) => s.trim())
    .every((p) => p.length === 0 || !p.includes(" "));

  const handleSave = () => {
    updatePolicy(selectedRepoId, draft);
    setSaved(true);
    setTimeout(() => setSaved(false), 2000);
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Visual Policy Editor</CardTitle>
        <CardDescription>
          Configure protected branch globs, approval thresholds, and history rules.
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-6">
        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <Label htmlFor="protected-globs">Protected Branch Patterns (comma-separated)</Label>
            <Badge variant={isValidGlob ? "secondary" : "destructive"}>
              {isValidGlob ? "Valid Glob" : "Invalid Pattern"}
            </Badge>
          </div>
          <Input
            id="protected-globs"
            value={draft.protectedBranchPatterns}
            onChange={(e) => setDraft({ ...draft, protectedBranchPatterns: e.target.value })}
          />
        </div>

        <div className="space-y-2">
          <Label>Minimum Approvals: {draft.minApprovals}</Label>
          <Slider
            min={0}
            max={5}
            step={1}
            value={[draft.minApprovals]}
            onValueChange={(val) => {
              const next = Array.isArray(val) ? val[0] : val;
              setDraft({ ...draft, minApprovals: next ?? 1 });
            }}
          />
        </div>

        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <Label htmlFor="allow-author">Allow Author Self-Approval</Label>
            <Switch
              id="allow-author"
              checked={draft.allowAuthorApproval}
              onCheckedChange={(checked) => setDraft({ ...draft, allowAuthorApproval: checked })}
            />
          </div>

          <div className="flex items-center justify-between">
            <Label htmlFor="linear-history">Enforce Linear History (Block Force-Push)</Label>
            <Switch
              id="linear-history"
              checked={draft.enforceLinearHistory}
              onCheckedChange={(checked) => setDraft({ ...draft, enforceLinearHistory: checked })}
            />
          </div>

          <div className="flex items-center justify-between">
            <Label htmlFor="branch-delete">Allow Branch Deletion</Label>
            <Switch
              id="branch-delete"
              checked={draft.allowBranchDeletion}
              onCheckedChange={(checked) => setDraft({ ...draft, allowBranchDeletion: checked })}
            />
          </div>
        </div>

        <Button onClick={handleSave} disabled={!isValidGlob}>
          {saved ? "Policy Saved" : "Save Policy"}
        </Button>
      </CardContent>
    </Card>
  );
}

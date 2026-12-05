"use client";

import { useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { env } from "@/lib/env";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export function RepositorySetupWizard() {
  const { repositories, selectedRepoId, setSelectedRepoId, loading } = useGovernanceStore();
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const selectedRepo = repositories.find((r) => r.id === selectedRepoId) ?? repositories[0];

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Repository & Write-Path Setup Wizard</CardTitle>
          <CardDescription>Loading enrolled repositories...</CardDescription>
        </CardHeader>
      </Card>
    );
  }

  if (!selectedRepo) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Repository & Write-Path Setup Wizard</CardTitle>
          <CardDescription>No enrolled repositories found in the database.</CardDescription>
        </CardHeader>
      </Card>
    );
  }

  const pushUrl = `${env.sordianGitHost}/${selectedRepo.org}/${selectedRepo.name}.git`;
  const remoteCmd = `git remote set-url --push origin ${pushUrl}`;

  const handleCopy = async () => {
    await navigator.clipboard.writeText(remoteCmd);
    setCopiedId(selectedRepo.id);
    setTimeout(() => setCopiedId(null), 2000);
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Repository & Write-Path Setup Wizard</CardTitle>
        <CardDescription>
          Clone/fetch directly from GitHub, and route all Git pushes through Sordian.
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex flex-wrap gap-2">
          {repositories.map((repo) => (
            <Button
              key={repo.id}
              variant={repo.id === selectedRepo.id ? "default" : "outline"}
              onClick={() => setSelectedRepoId(repo.id)}
              className="gap-2"
            >
              {repo.org}/{repo.name}
              {repo.driftDetected ? (
                <Badge variant="destructive">Drift</Badge>
              ) : (
                <Badge variant="secondary">Protected</Badge>
              )}
            </Button>
          ))}
        </div>

        <div className="flex items-center gap-2">
          <Input readOnly value={remoteCmd} className="font-mono text-xs" />
          <Button onClick={handleCopy} variant="secondary">
            {copiedId === selectedRepo.id ? "Copied" : "Copy"}
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}

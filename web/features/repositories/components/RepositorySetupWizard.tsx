"use client";

import { useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { env } from "@/lib/env";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export function RepositorySetupWizard() {
  const {
    repositories,
    selectedRepoId,
    setSelectedRepoId,
    enrollRepository,
    loading,
  } = useGovernanceStore();
  const [copiedId, setCopiedId] = useState<string | null>(null);
  const [org, setOrg] = useState("");
  const [name, setName] = useState("");
  const [installationId, setInstallationId] = useState("");
  const [enrolling, setEnrolling] = useState(false);

  const selectedRepo =
    repositories.find((r) => r.id === selectedRepoId) ?? repositories[0];

  const handleEnroll = async () => {
    if (!org.trim() || !name.trim()) return;
    setEnrolling(true);
    try {
      await enrollRepository({
        org: org.trim(),
        name: name.trim(),
        githubInstallationId: installationId.trim()
          ? Number(installationId.trim())
          : undefined,
      });
      setOrg("");
      setName("");
      setInstallationId("");
    } finally {
      setEnrolling(false);
    }
  };

  const handleCopy = async () => {
    if (!selectedRepo) return;
    const pushUrl = `${env.sordianGitHost}/${selectedRepo.org}/${selectedRepo.name}.git`;
    await navigator.clipboard.writeText(
      `git remote set-url --push origin ${pushUrl}`,
    );
    setCopiedId(selectedRepo.id);
    setTimeout(() => setCopiedId(null), 2000);
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Repository & Write-Path Setup Wizard</CardTitle>
        <CardDescription>
          Enroll a repository and route all Git pushes through Sordian.
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-6">
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-4">
          <div className="space-y-1">
            <Label htmlFor="enroll-org">Organization</Label>
            <Input
              id="enroll-org"
              placeholder="infornics"
              value={org}
              onChange={(e) => setOrg(e.target.value)}
            />
          </div>
          <div className="space-y-1">
            <Label htmlFor="enroll-repo">Repository</Label>
            <Input
              id="enroll-repo"
              placeholder="test-repo"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </div>
          <div className="space-y-1">
            <Label htmlFor="enroll-inst">Installation ID</Label>
            <Input
              id="enroll-inst"
              placeholder="189258025"
              value={installationId}
              onChange={(e) => setInstallationId(e.target.value)}
            />
          </div>
          <div className="flex items-end">
            <Button
              onClick={handleEnroll}
              disabled={enrolling || !org.trim() || !name.trim()}
            >
              {enrolling ? "Enrolling..." : "Enroll Repository"}
            </Button>
          </div>
        </div>

        <Separator />

        {loading ? (
          <CardDescription>Loading enrolled repositories...</CardDescription>
        ) : !selectedRepo ? (
          <CardDescription>
            No enrolled repositories yet. Enroll one above.
          </CardDescription>
        ) : (
          <div className="space-y-4">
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
              <Input
                readOnly
                value={`git remote set-url --push origin ${env.sordianGitHost}/${selectedRepo.org}/${selectedRepo.name}.git`}
                className="font-mono text-xs"
              />
              <Button onClick={handleCopy} variant="secondary">
                {copiedId === selectedRepo.id ? "Copied" : "Copy"}
              </Button>
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

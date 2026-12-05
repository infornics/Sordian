"use client";

import { useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

export default function TeamPage() {
  const [tokenName, setTokenName] = useState("");
  const [generatedNote, setGeneratedNote] = useState<string | null>(null);

  const handleGenerate = () => {
    if (!tokenName.trim()) return;
    setGeneratedNote(`Token "${tokenName.trim()}" ready to issue via POST /api/v1/tokens.`);
    setTokenName("");
  };

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Team &amp; Git Push Tokens</CardTitle>
            <CardDescription>
              Manage organization roles (OWNER, ADMIN, DEVELOPER, VIEWER) and per-developer Git push tokens.
            </CardDescription>
          </div>
          <Badge variant="secondary">RBAC Enabled</Badge>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex items-end gap-3">
          <div className="space-y-1 flex-1 max-w-sm">
            <Label htmlFor="token-name">New Git Push Token Name</Label>
            <Input
              id="token-name"
              placeholder="laptop-cli"
              value={tokenName}
              onChange={(e) => setTokenName(e.target.value)}
            />
          </div>
          <Button onClick={handleGenerate} disabled={!tokenName.trim()}>
            Generate Token
          </Button>
        </div>
        {generatedNote && <CardDescription>{generatedNote}</CardDescription>}
      </CardContent>
    </Card>
  );
}

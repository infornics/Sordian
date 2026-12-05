"use client";

import { useEffect } from "react";
import { Badge } from "@/components/ui/badge";
import { Card, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Separator } from "@/components/ui/separator";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { AuditLogInspector } from "@/features/audit/components/AuditLogInspector";
import { VisualPolicyEditor } from "@/features/policies/components/VisualPolicyEditor";
import { RepositorySetupWizard } from "@/features/repositories/components/RepositorySetupWizard";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export default function DashboardPage() {
  const { selectedInstallation, setSelectedInstallation, fetchDashboardData, error } =
    useGovernanceStore();

  useEffect(() => {
    void fetchDashboardData();
  }, [fetchDashboardData]);

  return (
    <div className="min-h-screen bg-background text-foreground p-6">
      <div className="mx-auto max-w-6xl space-y-6">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between">
            <div>
              <CardTitle className="text-2xl">Sordian Governance Gateway</CardTitle>
            </div>
            <div className="flex items-center gap-3">
              <Badge variant={error ? "destructive" : "secondary"}>
                {error ? "Backend Unreachable" : "Gateway Healthy"}
              </Badge>
              <Select
                value={selectedInstallation}
                onValueChange={(v) => v && setSelectedInstallation(v)}
              >
                <SelectTrigger className="w-[240px]">
                  <SelectValue placeholder="Select Installation" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="infornics (App #6069037)">infornics (App #6069037)</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </CardHeader>
        </Card>

        <Separator />

        <Tabs defaultValue="setup" className="space-y-4">
          <TabsList>
            <TabsTrigger value="setup">Setup Wizard</TabsTrigger>
            <TabsTrigger value="policy">Policy Editor</TabsTrigger>
            <TabsTrigger value="audit">Audit Log</TabsTrigger>
          </TabsList>

          <TabsContent value="setup">
            <RepositorySetupWizard />
          </TabsContent>
          <TabsContent value="policy">
            <VisualPolicyEditor />
          </TabsContent>
          <TabsContent value="audit">
            <AuditLogInspector />
          </TabsContent>
        </Tabs>
      </div>
    </div>
  );
}

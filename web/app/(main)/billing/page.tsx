"use client";

import { useEffect, useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { apiClient } from "@/lib/api/client";

interface PlanInfo {
  plan: string;
  enrolledRepos: number;
  maxRepos: number;
}

export default function BillingPage() {
  const [planInfo, setPlanInfo] = useState<PlanInfo | null>(null);

  useEffect(() => {
    apiClient
      .get<PlanInfo>("/api/v1/billing/plan")
      .then((res) => setPlanInfo(res.data))
      .catch(() => setPlanInfo(null));
  }, []);

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Billing &amp; Plan Quotas</CardTitle>
            <CardDescription>Current subscription tier and repository quota usage.</CardDescription>
          </div>
          <Badge variant="secondary">{planInfo?.plan ?? "FREE"}</Badge>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {planInfo ? (
          <div className="text-sm">
            Enrolled Repositories: {planInfo.enrolledRepos} / {planInfo.maxRepos}
          </div>
        ) : (
          <CardDescription>Connect backend to view live quota usage.</CardDescription>
        )}
        <Button variant="outline">Upgrade to Pro</Button>
      </CardContent>
    </Card>
  );
}

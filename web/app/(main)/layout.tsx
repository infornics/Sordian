"use client";

import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardHeader, CardTitle } from "@/components/ui/card";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Separator } from "@/components/ui/separator";
import { useGovernanceStore } from "@/store/useGovernanceStore";

const NAV_ITEMS = [
  { href: "/dashboard", label: "Setup Wizard" },
  { href: "/policies", label: "Policy Editor" },
  { href: "/audit", label: "Audit Log" },
  { href: "/team", label: "Team & Tokens" },
  { href: "/billing", label: "Billing" },
];

export default function MainLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [authorized, setAuthorized] = useState(false);
  const { selectedInstallation, setSelectedInstallation, fetchDashboardData, error } =
    useGovernanceStore();

  useEffect(() => {
    const token = typeof window !== "undefined" ? localStorage.getItem("sordian_token") : null;
    if (!token) {
      router.replace("/login");
      return;
    }
    setAuthorized(true);
    void fetchDashboardData();
  }, [fetchDashboardData, router]);

  if (!authorized) {
    return null;
  }

  return (
    <div className="min-h-screen bg-background text-foreground p-6">
      <div className="mx-auto max-w-6xl space-y-6">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between">
            <CardTitle className="text-2xl">Sordian Governance Gateway</CardTitle>
            <div className="flex items-center gap-3">
              <Badge
                variant={error ? "destructive" : "outline"}
                className={error ? "" : "border-emerald-500/30 bg-emerald-500/10 text-emerald-500"}
              >
                {error ? "Backend Unreachable" : "Gateway Healthy"}
              </Badge>
              <Select
                value={selectedInstallation}
                onValueChange={(v) => v && setSelectedInstallation(v)}
              >
                <SelectTrigger className="w-[220px]">
                  <SelectValue placeholder="Select App" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="Sordian by Infornics">Sordian by Infornics</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </CardHeader>
        </Card>

        <div className="flex items-center gap-2">
          {NAV_ITEMS.map((item) => (
            <Button
              key={item.href}
              variant={pathname === item.href ? "default" : "outline"}
              onClick={() => router.push(item.href)}
            >
              {item.label}
            </Button>
          ))}
        </div>

        <Separator />

        {children}
      </div>
    </div>
  );
}

"use client";

import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { NAV_ITEMS } from "@/components/layout/nav";
import { Sidebar } from "@/components/layout/sidebar/Sidebar";
import { TabBar } from "@/components/layout/tabbar/TabBar";
import { Topbar } from "@/components/layout/topbar/Topbar";
import { apiClient } from "@/lib/api/client";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export interface AuthUser {
  name: string;
  email: string;
  avatarUrl?: string | null;
}

export default function MainLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [authorized, setAuthorized] = useState(false);
  const [scrolled, setScrolled] = useState(false);
  const [user, setUser] = useState<AuthUser | null>(null);
  const { selectedInstallation, setSelectedInstallation, fetchDashboardData, error, loading } =
    useGovernanceStore();

  useEffect(() => {
    const token = typeof window !== "undefined" ? localStorage.getItem("sordian_token") : null;
    if (!token) {
      router.replace("/login");
      return;
    }
    setAuthorized(true);
    void fetchDashboardData();
    apiClient
      .get<AuthUser>("/api/v1/auth/me", {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((res) => setUser(res.data))
      .catch(() => {});
  }, [fetchDashboardData, router]);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 4);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  const signOut = () => {
    try {
      localStorage.removeItem("sordian_token");
    } catch {}
    router.replace("/login");
  };

  if (!authorized) {
    return (
      <div className="sd-app" style={{ minHeight: "100dvh", display: "grid", placeItems: "center" }}>
        <span className="sd-spin" role="status" aria-label="Loading" />
        <div style={{ display: "none" }}>{children}</div>
      </div>
    );
  }

  const current = NAV_ITEMS.find((i) => pathname === i.href || pathname.startsWith(`${i.href}/`));

  return (
    <div className="sd-app sd-shell">
      <a href="#main" className="sd-skip">
        Skip to content
      </a>

      <Sidebar current={current?.href} user={user} onSignOut={signOut} />

      <div className="sd-col">
        <Topbar
          title={current?.label ?? "Sordian"}
          scrolled={scrolled}
          error={error}
          loading={loading}
          selectedInstallation={selectedInstallation}
          onInstallationChange={setSelectedInstallation}
          onRefresh={() => void fetchDashboardData()}
          onSignOut={signOut}
        />
        <main id="main" className="sd-main">
          <div className="sd-page">{children}</div>
        </main>
      </div>

      <TabBar current={current?.href} />
    </div>
  );
}

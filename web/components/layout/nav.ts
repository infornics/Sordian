import type { IconName } from "@/components/common";

export const NAV_ITEMS: { href: string; label: string; short: string; icon: IconName }[] = [
  { href: "/dashboard", label: "Repositories", short: "Repos", icon: "repos" },
  { href: "/policies", label: "Policies", short: "Policies", icon: "shield" },
  { href: "/audit", label: "Audit log", short: "Audit", icon: "log" },
  { href: "/team", label: "Team & tokens", short: "Team", icon: "users" },
  { href: "/billing", label: "Billing", short: "Billing", icon: "card" },
];

import { Icon, Logo } from "@/components/common";
import { ThemeToggle } from "@/components/theme";
import { Button } from "@/components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { useGovernanceStore } from "@/store/useGovernanceStore";

export function Topbar({
  title,
  scrolled,
  error,
  loading,
  selectedInstallation,
  onInstallationChange,
  onRefresh,
  onSignOut,
}: {
  title: string;
  scrolled: boolean;
  error: string | null;
  loading: boolean;
  selectedInstallation: string;
  onInstallationChange: (installation: string) => void;
  onRefresh: () => void;
  onSignOut: () => void;
}) {
  const tone = error ? "bad" : loading ? "idle" : "ok";
  const healthLabel = error ? "Backend unreachable" : loading ? "Connecting…" : "Gateway healthy";

  const { githubOrganizations, githubAccounts } = useGovernanceStore();

  return (
    <div className="sd-top" data-scrolled={scrolled} role="banner">
      <div className="sd-top-title">
        <span className="sd-brand-sm" aria-hidden="true">
          <Logo size={24} />
        </span>
        <span className="sd-crumb">{title}</span>
      </div>
      <div className="sd-top-acts">
        <div className="sd-only-desktop" style={{ display: "flex", gap: "8px" }}>
          <Select
            value={selectedInstallation}
            onValueChange={(v) => v && onInstallationChange(v)}
          >
            <SelectTrigger className="w-[180px]" aria-label="Organizations">
              <SelectValue placeholder="Organizations" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="All Organizations">All Organizations</SelectItem>
              {githubOrganizations.map((org) => (
                <SelectItem key={org.installationId} value={org.login}>
                  {org.login}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Select defaultValue="All Accounts">
            <SelectTrigger className="w-[170px]" aria-label="Accounts">
              <SelectValue placeholder="Accounts" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="All Accounts">All Accounts</SelectItem>
              {githubAccounts.map((acc) => (
                <SelectItem key={acc.installationId} value={acc.login}>
                  {acc.login}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <a
            href="https://github.com/apps/sordian-by-infornics/installations/new"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex h-9 items-center justify-center rounded-md border border-border px-3 text-xs font-medium hover:bg-muted"
          >
            Configure
          </a>
        </div>
        <ThemeToggle />
        <Button
          variant="ghost"
          size="icon"
          className="sd-only-mobile"
          onClick={onSignOut}
          aria-label="Sign out"
        >
          <Icon name="logout" />
        </Button>
      </div>
    </div>
  );
}

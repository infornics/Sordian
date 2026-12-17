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

  return (
    <div className="sd-top" data-scrolled={scrolled} role="banner">
      <div className="sd-top-title">
        <span className="sd-brand-sm" aria-hidden="true">
          <Logo size={24} />
        </span>
        <span className="sd-crumb">{title}</span>
      </div>
      <div className="sd-top-acts">
        <button
          type="button"
          className="sd-pill-btn"
          data-tone={tone}
          onClick={onRefresh}
          title={error ? "Click to retry" : "Click to refresh"}
          aria-label={`${healthLabel}. Refresh`}
        >
          <span className="sd-dot" aria-hidden="true" />
          <span className="sd-only-desktop">{healthLabel}</span>
        </button>
        <div className="sd-only-desktop">
          <Select
            value={selectedInstallation}
            onValueChange={(v) => v && onInstallationChange(v)}
          >
            <SelectTrigger className="w-[220px]" aria-label="GitHub App installation">
              <SelectValue placeholder="Select App" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="Sordian by Infornics">Sordian by Infornics</SelectItem>
            </SelectContent>
          </Select>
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

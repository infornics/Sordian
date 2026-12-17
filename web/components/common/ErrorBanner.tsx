import { Icon } from "@/components/common/icons";
import { Button } from "@/components/ui/button";

export function ErrorBanner({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div className="sd-callout sd-rise" data-tone="bad" role="alert">
      <Icon name="alert" />
      <div className="sd-callout-body">
        <strong>Couldn’t reach the Sordian backend.</strong>
        <p style={{ color: "var(--fg2)" }}>{message}</p>
      </div>
      {onRetry && (
        <Button variant="outline" size="sm" onClick={onRetry}>
          <Icon name="refresh" /> Retry
        </Button>
      )}
    </div>
  );
}

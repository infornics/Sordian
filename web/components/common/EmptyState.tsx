import type { ReactNode } from "react";
import { Icon, type IconName } from "@/components/common/icons";

export function EmptyState({
  icon,
  title,
  description,
  action,
}: {
  icon: IconName;
  title: string;
  description: string;
  action?: ReactNode;
}) {
  return (
    <div className="sd-empty">
      <div className="sd-empty-icon">
        <Icon name={icon} size={26} />
      </div>
      <h2>{title}</h2>
      <p>{description}</p>
      {action}
    </div>
  );
}

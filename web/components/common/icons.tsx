import { HugeiconsIcon } from "@hugeicons/react";
import {
  Activity01Icon,
  AlertCircleIcon,
  ArrowRight01Icon,
  CheckmarkCircle01Icon,
  Copy01Icon,
  CreditCardIcon,
  Folder01Icon,
  Key01Icon,
  Logout01Icon,
  Moon01Icon,
  PlusSignIcon,
  Search01Icon,
  Shield01Icon,
  Sun01Icon,
  UserGroupIcon,
} from "@hugeicons/core-free-icons";
import type { SVGProps } from "react";

const HUGE_ICONS = {
  repos: Folder01Icon,
  shield: Shield01Icon,
  log: Activity01Icon,
  users: UserGroupIcon,
  card: CreditCardIcon,
  sun: Sun01Icon,
  moon: Moon01Icon,
  logout: Logout01Icon,
  copy: Copy01Icon,
  check: CheckmarkCircle01Icon,
  plus: PlusSignIcon,
  arrow: ArrowRight01Icon,
  key: Key01Icon,
  search: Search01Icon,
  alert: AlertCircleIcon,
} as const;

export type IconName = keyof typeof HUGE_ICONS | string;

export function Icon({
  name,
  size = 18,
  className,
}: {
  name: IconName;
  size?: number;
  className?: string;
} & Omit<SVGProps<SVGSVGElement>, "name">) {
  const iconData = HUGE_ICONS[name as keyof typeof HUGE_ICONS] ?? Folder01Icon;
  return <HugeiconsIcon icon={iconData} size={size} strokeWidth={1.75} className={className} />;
}

export function Logo({ size = 24 }: { size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" aria-hidden="true">
      <rect width="24" height="24" rx="6" fill="var(--accent)" />
      <path d="M4 12h16M12 6v12" stroke="var(--on-accent)" strokeWidth="2.5" strokeLinecap="round" />
    </svg>
  );
}

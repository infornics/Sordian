import Link from "next/link";
import { Icon } from "@/components/common";
import { NAV_ITEMS } from "@/components/layout/nav";

export function TabBar({ current }: { current?: string }) {
  return (
    <div className="sd-tabbar" role="navigation" aria-label="Main">
      {NAV_ITEMS.map((item) => (
        <Link
          key={item.href}
          href={item.href}
          aria-current={item.href === current ? "page" : undefined}
        >
          <Icon name={item.icon} size={22} />
          {item.short}
        </Link>
      ))}
    </div>
  );
}

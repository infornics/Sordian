import Link from "next/link";
import { Icon, Logo } from "@/components/common";
import { NAV_ITEMS } from "@/components/layout/nav";

export function Sidebar({ current, onSignOut }: { current?: string; onSignOut: () => void }) {
  return (
    <aside className="sd-side" aria-label="Sidebar">
      <Link href="/dashboard" className="sd-brand">
        <Logo />
        Sordian
      </Link>
      <div className="sd-nav" role="navigation" aria-label="Main">
        {NAV_ITEMS.map((item) => (
          <Link
            key={item.href}
            href={item.href}
            aria-current={item.href === current ? "page" : undefined}
          >
            <Icon name={item.icon} />
            {item.label}
          </Link>
        ))}
      </div>
      <div className="sd-side-foot">
        <button type="button" className="sd-linkbtn" onClick={onSignOut}>
          <Icon name="logout" />
          Sign out
        </button>
      </div>
    </aside>
  );
}

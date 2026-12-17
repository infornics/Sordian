import Link from "next/link";
import { Icon, Logo } from "@/components/common";
import { NAV_ITEMS } from "@/components/layout/nav";

export interface SidebarUser {
  name: string;
  email: string;
  avatarUrl?: string | null;
}

export function Sidebar({
  current,
  user,
  onSignOut,
}: {
  current?: string;
  user?: SidebarUser | null;
  onSignOut: () => void;
}) {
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
      <div className="sd-side-foot" style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
        {user && (
          <div style={{ display: "flex", alignItems: "center", gap: "10px", padding: "4px 6px" }}>
            {user.avatarUrl ? (
              <img
                src={user.avatarUrl}
                alt={user.name}
                style={{ width: 28, height: 28, borderRadius: "999px", objectFit: "cover" }}
              />
            ) : (
              <div
                style={{
                  width: 28,
                  height: 28,
                  borderRadius: "999px",
                  background: "var(--accent)",
                  color: "var(--on-accent)",
                  display: "grid",
                  placeItems: "center",
                  fontSize: "0.75rem",
                  fontWeight: 600,
                  flexShrink: 0,
                }}
              >
                {user.name.slice(0, 1).toUpperCase()}
              </div>
            )}
            <div style={{ minWidth: 0 }}>
              <div style={{ fontSize: "0.8125rem", fontWeight: 500, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                {user.name}
              </div>
              <div style={{ fontSize: "0.75rem", color: "var(--fg3)", overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                {user.email}
              </div>
            </div>
          </div>
        )}
        <button type="button" className="sd-linkbtn" onClick={onSignOut}>
          <Icon name="logout" />
          Sign out
        </button>
      </div>
    </aside>
  );
}

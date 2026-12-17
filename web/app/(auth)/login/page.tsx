"use client";

import Image from "next/image";
import Link from "next/link";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { Icon, Logo, Spinner } from "@/components/common";
import { ThemeToggle } from "@/components/theme";
import { brandIcons } from "@/public/icons";
import { apiClient } from "@/lib/api/client";

type Provider = "GITHUB" | "GOOGLE";

export default function LoginPage() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [active, setActive] = useState<Provider | null>(null);

  const handleOAuth = async (provider: Provider) => {
    setError(null);
    setLoading(true);
    setActive(provider);
    try {
      const res = await apiClient.post<{ token: string }>(`/api/v1/auth/oauth/${provider}`, {
        providerUserId: provider === "GITHUB" ? "infornics-gh" : "infornics-google",
        email: "rachit@infornics.com",
        name: "Rachit",
      });
      localStorage.setItem("sordian_token", res.data.token);
      router.push("/dashboard");
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { error?: string } } })?.response?.data?.error ??
        "Sign-in failed. Make sure the backend is running.";
      setError(msg);
    } finally {
      setLoading(false);
      setActive(null);
    }
  };

  return (
    <div className="sd-auth">
      <section className="sd-auth-art" aria-label="About Sordian">
        <Link href="/" className="sd-brand">
          <Logo />
          Sordian
        </Link>

        <div style={{ display: "grid", gap: 28 }}>
          <h2>Every push checked before it reaches GitHub.</h2>
          <ul className="sd-auth-points">
            <li>
              <Icon name="check" size={18} />
              Protected branches, force-push and deletion rules enforced at the gateway.
            </li>
            <li>
              <Icon name="check" size={18} />
              Pull requests merge only with eligible, current approvals.
            </li>
            <li>
              <Icon name="check" size={18} />
              GitHub stays the canonical repository. Nothing to migrate.
            </li>
          </ul>
        </div>

        <div className="sd-verdicts" aria-hidden="true">
          <div className="sd-verdict-row" data-ok="true">
            <code>git push origin feature/refunds</code>
            <b>Accepted</b>
          </div>
          <div className="sd-verdict-row" data-ok="false">
            <code>git push origin main</code>
            <b>Rejected</b>
          </div>
          <div className="sd-verdict-row" data-ok="false">
            <code>git push --force origin feature/refunds</code>
            <b>Rejected</b>
          </div>
        </div>
      </section>

      <main className="sd-auth-form">
        <div className="sd-auth-top">
          <Link href="/" className="sd-linkbtn" style={{ width: "auto", paddingInline: 10 }}>
            <Icon name="arrow" style={{ transform: "scaleX(-1)" }} />
            Home
          </Link>
          <ThemeToggle />
        </div>

        <div className="sd-auth-card sd-rise">
          <div style={{ display: "grid", gap: 10 }}>
            <span className="sd-chip" data-tone="accent" style={{ justifySelf: "start" }}>
              OAuth-only access
            </span>
            <h1>Sign in to Sordian</h1>
            <p style={{ fontSize: "0.9375rem" }}>
              Use your GitHub or Google account. Password-based login is disabled.
            </p>
          </div>

          {error && (
            <div className="sd-callout" data-tone="bad" role="alert">
              <Icon name="alert" />
              <div className="sd-callout-body">{error}</div>
            </div>
          )}

          <div style={{ display: "grid", gap: 12 }}>
            <button
              type="button"
              className="btn pri"
              style={{ width: "100%", gap: 10, minHeight: 52, borderRadius: 14 }}
              disabled={loading}
              aria-busy={active === "GITHUB"}
              onClick={() => handleOAuth("GITHUB")}
            >
              {active === "GITHUB" ? (
                <Spinner />
              ) : (
                <Image src={brandIcons.gitHubLogo} alt="" width={18} height={18} />
              )}
              {active === "GITHUB" ? "Signing in…" : "Continue with GitHub"}
            </button>
            <button
              type="button"
              className="btn"
              style={{ width: "100%", gap: 10, minHeight: 52, borderRadius: 14 }}
              disabled={loading}
              aria-busy={active === "GOOGLE"}
              onClick={() => handleOAuth("GOOGLE")}
            >
              {active === "GOOGLE" ? (
                <Spinner />
              ) : (
                <Image src={brandIcons.googleLogo} alt="" width={18} height={18} />
              )}
              {active === "GOOGLE" ? "Signing in…" : "Continue with Google"}
            </button>
          </div>

          <p className="sd-faint" style={{ fontSize: "0.8125rem", textAlign: "center" }}>
            <Icon name="lock" size={14} style={{ verticalAlign: "-2px", marginRight: 6 }} />
            No passwords involved. GitHub or Google handles sign-in.
          </p>
        </div>
      </main>
    </div>
  );
}

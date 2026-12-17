"use client";

import Image from "next/image";
import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { brandIcons } from "@/public/icons";
import { apiClient } from "@/lib/api/client";

export default function LoginPage() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const exchangedRef = useRef(false);

  useEffect(() => {
    if (exchangedRef.current) return;
    const params = new URLSearchParams(window.location.search);
    const code = params.get("code");
    const state = params.get("state");
    if (!code || (state !== "github" && state !== "google")) {
      return;
    }
    exchangedRef.current = true;

    setLoading(true);
    setError(null);
    apiClient
      .post<{ token: string }>(`/api/v1/auth/oauth/${state}/callback`, {
        code,
        redirectUri: `${window.location.origin}/login`,
      })
      .then((res) => {
        localStorage.setItem("sordian_token", res.data.token);
        router.replace("/dashboard");
      })
      .catch((err: unknown) => {
        const msg =
          (err as { response?: { data?: { error?: string } } })?.response?.data?.error ??
          "OAuth sign-in failed.";
        setError(msg);
        setLoading(false);
      });
  }, [router]);

  const handleOAuth = (provider: "GITHUB" | "GOOGLE") => {
    setError(null);
    const redirectUri = encodeURIComponent(`${window.location.origin}/login`);
    if (provider === "GITHUB") {
      const clientId = process.env.NEXT_PUBLIC_GITHUB_CLIENT_ID;
      if (!clientId) {
        setError("Missing NEXT_PUBLIC_GITHUB_CLIENT_ID in web/.env");
        return;
      }
      window.location.href = `https://github.com/login/oauth/authorize?client_id=${clientId}&redirect_uri=${redirectUri}&scope=read:user%20user:email&state=github`;
    } else {
      const clientId = process.env.NEXT_PUBLIC_GOOGLE_CLIENT_ID;
      if (!clientId) {
        setError("Missing NEXT_PUBLIC_GOOGLE_CLIENT_ID in web/.env");
        return;
      }
      window.location.href = `https://accounts.google.com/o/oauth2/v2/auth?client_id=${clientId}&redirect_uri=${redirectUri}&response_type=code&scope=openid%20email%20profile&state=google`;
    }
  };

  return (
    <div
      style={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        padding: "24px",
        background: "var(--bg)",
        color: "var(--fg)",
      }}
    >
      <div
        style={{
          width: "100%",
          maxWidth: "420px",
          background: "var(--surface)",
          border: "1px solid var(--line)",
          borderRadius: "20px",
          padding: "32px",
          display: "flex",
          flexDirection: "column",
          gap: "20px",
        }}
      >
        <div style={{ display: "flex", flexDirection: "column", gap: "8px", textAlign: "center" }}>
          <span
            style={{
              alignSelf: "center",
              fontSize: "0.75rem",
              fontWeight: 500,
              padding: "4px 10px",
              borderRadius: "999px",
              border: "1px solid var(--line)",
              color: "var(--fg2)",
            }}
          >
            OAuth-Only Access
          </span>
          <h1 style={{ fontSize: "1.625rem", lineHeight: 1.2, letterSpacing: "-0.02em" }}>
            Sign in to Sordian
          </h1>
          <p style={{ fontSize: "0.9375rem", color: "var(--fg2)" }}>
            Use your GitHub or Google account. Password-based login is disabled.
          </p>
        </div>

        {error && (
          <div
            style={{
              border: "1px solid var(--bad)",
              borderRadius: "10px",
              padding: "12px",
              fontSize: "0.875rem",
              color: "var(--bad)",
            }}
          >
            {error}
          </div>
        )}

        <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
          <button
            type="button"
            className="btn pri"
            style={{ width: "100%", gap: "10px" }}
            disabled={loading}
            onClick={() => handleOAuth("GITHUB")}
          >
            <Image src={brandIcons.gitHubLogo} alt="GitHub" width={18} height={18} />
            {loading ? "Signing in..." : "Continue with GitHub"}
          </button>
          <button
            type="button"
            className="btn"
            style={{ width: "100%", gap: "10px" }}
            disabled={loading}
            onClick={() => handleOAuth("GOOGLE")}
          >
            <Image src={brandIcons.googleLogo} alt="Google" width={18} height={18} />
            Continue with Google
          </button>
        </div>
      </div>
    </div>
  );
}

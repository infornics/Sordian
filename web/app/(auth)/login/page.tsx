"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";

export default function LoginPage() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);

  const handleOAuth = (provider: "GITHUB" | "GOOGLE") => {
    setError(null);
    // OAuth redirect entry point (configured per environment)
    router.push(`/dashboard?provider=${provider.toLowerCase()}`);
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-background p-6">
      <Card className="w-full max-w-md">
        <CardHeader className="space-y-2 text-center">
          <Badge variant="secondary" className="mx-auto w-fit">
            OAuth-Only Access
          </Badge>
          <CardTitle className="text-2xl">Sign in to Sordian</CardTitle>
          <CardDescription>
            Use your GitHub or Google account. Password-based login is disabled.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-3">
          {error && (
            <div className="rounded-md border border-destructive p-3 text-sm text-destructive">
              {error}
            </div>
          )}
          <Button className="w-full" onClick={() => handleOAuth("GITHUB")}>
            Continue with GitHub
          </Button>
          <Button variant="outline" className="w-full" onClick={() => handleOAuth("GOOGLE")}>
            Continue with Google
          </Button>
        </CardContent>
      </Card>
    </div>
  );
}

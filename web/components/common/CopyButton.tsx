"use client";

import { useState } from "react";
import { Icon } from "@/components/common/icons";
import { Button } from "@/components/ui/button";

/** Copies text, then confirms in place for two seconds. Never throws if the clipboard is blocked. */
export function CopyButton({
  text,
  label = "Copy",
  className,
  variant = "ghost",
  size = "sm",
}: {
  text: string;
  label?: string;
  className?: string;
  variant?: "ghost" | "outline" | "secondary";
  size?: "sm" | "icon-sm" | "default";
}) {
  const [state, setState] = useState<"idle" | "done" | "fail">("idle");
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(text);
      setState("done");
    } catch {
      setState("fail");
    }
    setTimeout(() => setState("idle"), 2000);
  };
  const iconOnly = size === "icon-sm";
  return (
    <Button
      type="button"
      variant={variant}
      size={size}
      onClick={copy}
      className={className}
      aria-label={iconOnly ? `${label} to clipboard` : undefined}
    >
      <Icon name={state === "done" ? "check" : "copy"} />
      {!iconOnly && (state === "done" ? "Copied" : state === "fail" ? "Press ⌘C" : label)}
      <span className="sr-only" role="status">
        {state === "done" ? "Copied to clipboard" : ""}
      </span>
    </Button>
  );
}

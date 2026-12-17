/** "3 minutes ago" for recent items, falls back to the raw string if it isn't a valid date. */
export function formatWhen(iso: string): { relative: string; absolute: string } {
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return { relative: iso || "—", absolute: iso };
  const diff = (d.getTime() - Date.now()) / 1000;
  const rtf = new Intl.RelativeTimeFormat("en", { numeric: "auto" });
  const steps: [Intl.RelativeTimeFormatUnit, number][] = [
    ["year", 31536000],
    ["month", 2592000],
    ["day", 86400],
    ["hour", 3600],
    ["minute", 60],
  ];
  let relative = "just now";
  for (const [unit, secs] of steps) {
    if (Math.abs(diff) >= secs) {
      relative = rtf.format(Math.round(diff / secs), unit);
      break;
    }
  }
  return {
    relative,
    absolute: d.toLocaleString(undefined, { dateStyle: "medium", timeStyle: "medium" }),
  };
}

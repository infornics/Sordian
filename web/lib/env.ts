function requireEnv(value: string | undefined, name: string): string {
  if (!value || value.trim().length === 0) {
    throw new Error(`Missing required environment variable: ${name}`);
  }
  return value.trim();
}

export const env = {
  get apiBaseUrl(): string {
    return requireEnv(process.env.NEXT_PUBLIC_API_BASE_URL, "NEXT_PUBLIC_API_BASE_URL");
  },
  get sordianGitHost(): string {
    return requireEnv(process.env.NEXT_PUBLIC_SORDIAN_GIT_HOST, "NEXT_PUBLIC_SORDIAN_GIT_HOST");
  },
};

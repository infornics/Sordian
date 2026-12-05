export const API_ENDPOINTS = {
  REPOSITORIES: "/api/v1/repositories",
  POLICY: (repoId: string) => `/api/v1/repositories/${repoId}/policy`,
  AUDIT_LOGS: "/api/v1/audit-logs",
  MERGE_PR: (owner: string, repo: string, pullNumber: number) =>
    `/api/v1/repos/${owner}/${repo}/pulls/${pullNumber}/merge`,
  WEBHOOK_GITHUB: "/api/v1/webhooks/github",
} as const;

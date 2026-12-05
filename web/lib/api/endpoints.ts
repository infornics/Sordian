export const API_ENDPOINTS = {
  MERGE_PR: (owner: string, repo: string, pullNumber: number) =>
    `/api/v1/repos/${owner}/${repo}/pulls/${pullNumber}/merge`,
  WEBHOOK_GITHUB: "/api/v1/webhooks/github",
} as const;

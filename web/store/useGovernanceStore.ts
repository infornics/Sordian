import { create } from "zustand";

export interface RepositoryItem {
  id: string;
  org: string;
  name: string;
  defaultBranch: string;
  isActive: boolean;
  driftDetected: boolean;
}

export interface PolicyConfig {
  protectedBranchPatterns: string;
  minApprovals: number;
  allowAuthorApproval: boolean;
  enforceLinearHistory: boolean;
  allowBranchDeletion: boolean;
}

export interface AuditLogItem {
  id: string;
  correlationId: string;
  actor: string;
  repository: string;
  refName: string;
  oldOid: string;
  newOid: string;
  decision: "ACCEPTED" | "REJECTED" | "RECONCILED";
  reason: string;
  createdAt: string;
}

interface GovernanceState {
  selectedInstallation: string;
  selectedRepoId: string;
  repositories: RepositoryItem[];
  policies: Record<string, PolicyConfig>;
  auditLogs: AuditLogItem[];
  setSelectedInstallation: (installation: string) => void;
  setSelectedRepoId: (repoId: string) => void;
  updatePolicy: (repoId: string, policy: PolicyConfig) => void;
}

const INITIAL_REPOS: RepositoryItem[] = [
  {
    id: "repo-1",
    org: "infornics",
    name: "test-repo",
    defaultBranch: "main",
    isActive: true,
    driftDetected: false,
  },
  {
    id: "repo-2",
    org: "infornics",
    name: "core-api",
    defaultBranch: "main",
    isActive: true,
    driftDetected: true,
  },
];

const INITIAL_POLICIES: Record<string, PolicyConfig> = {
  "repo-1": {
    protectedBranchPatterns: "main,master,release/*",
    minApprovals: 1,
    allowAuthorApproval: false,
    enforceLinearHistory: true,
    allowBranchDeletion: false,
  },
  "repo-2": {
    protectedBranchPatterns: "main,production/*",
    minApprovals: 2,
    allowAuthorApproval: false,
    enforceLinearHistory: true,
    allowBranchDeletion: false,
  },
};

const INITIAL_AUDIT_LOGS: AuditLogItem[] = [
  {
    id: "aud-1",
    correlationId: "corr-9f81a2",
    actor: "rachit",
    repository: "infornics/test-repo",
    refName: "refs/heads/test-sordian-push",
    oldOid: "0000000000000000000000000000000000000000",
    newOid: "1c80c50a3e1b4f2d89c123456789abcdef012345",
    decision: "ACCEPTED",
    reason: "Fast-forward branch creation permitted",
    createdAt: "2026-12-05T11:49:04Z",
  },
  {
    id: "aud-2",
    correlationId: "corr-7c44b1",
    actor: "rachit",
    repository: "infornics/test-repo",
    refName: "refs/heads/test-sordian-push",
    oldOid: "1c80c50a3e1b4f2d89c123456789abcdef012345",
    newOid: "0000000000000000000000000000000000000000",
    decision: "REJECTED",
    reason: "[SORDIAN REJECTED] Branch deletion is denied by default to prevent history reset.",
    createdAt: "2026-12-05T11:52:51Z",
  },
  {
    id: "aud-3",
    correlationId: "corr-3a19e8",
    actor: "ci-bot",
    repository: "infornics/core-api",
    refName: "refs/heads/release/v2.0",
    oldOid: "aaaa1111bbbb2222cccc3333dddd4444eeee5555",
    newOid: "ffff6666eeee7777dddd8888cccc9999bbbb0000",
    decision: "RECONCILED",
    reason: "OUTCOME_UNKNOWN resolved to CONFIRMED via GitHub Ref API",
    createdAt: "2026-12-05T12:01:10Z",
  },
];

export const useGovernanceStore = create<GovernanceState>((set) => ({
  selectedInstallation: "infornics (App #6069037)",
  selectedRepoId: "repo-1",
  repositories: INITIAL_REPOS,
  policies: INITIAL_POLICIES,
  auditLogs: INITIAL_AUDIT_LOGS,
  setSelectedInstallation: (selectedInstallation) => set({ selectedInstallation }),
  setSelectedRepoId: (selectedRepoId) => set({ selectedRepoId }),
  updatePolicy: (repoId, policy) =>
    set((state) => ({
      policies: { ...state.policies, [repoId]: policy },
    })),
}));

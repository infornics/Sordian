import { create } from "zustand";
import { apiClient } from "@/lib/api/client";
import { API_ENDPOINTS } from "@/lib/api/endpoints";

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

export interface GitHubInstallationAccount {
  installationId: number;
  login: string;
  avatarUrl?: string | null;
}

interface GovernanceState {
  selectedInstallation: string;
  selectedRepoId: string | null;
  repositories: RepositoryItem[];
  policies: Record<string, PolicyConfig>;
  auditLogs: AuditLogItem[];
  githubOrganizations: GitHubInstallationAccount[];
  githubAccounts: GitHubInstallationAccount[];
  loading: boolean;
  error: string | null;
  setSelectedInstallation: (installation: string) => void;
  setSelectedRepoId: (repoId: string) => void;
  fetchDashboardData: () => Promise<void>;
  enrollRepository: (payload: {
    org: string;
    name: string;
    githubInstallationId?: number;
  }) => Promise<void>;
  fetchPolicy: (repoId: string) => Promise<void>;
  savePolicy: (repoId: string, policy: PolicyConfig) => Promise<void>;
}

export const useGovernanceStore = create<GovernanceState>((set, get) => ({
  selectedInstallation: "All Organizations",
  selectedRepoId: null,
  repositories: [],
  policies: {},
  auditLogs: [],
  githubOrganizations: [],
  githubAccounts: [],
  loading: false,
  error: null,

  setSelectedInstallation: (selectedInstallation) => set({ selectedInstallation }),

  setSelectedRepoId: (repoId) => {
    set({ selectedRepoId: repoId });
    void get().fetchPolicy(repoId);
  },

  fetchDashboardData: async () => {
    set({ loading: true, error: null });
    try {
      await apiClient.post("/api/v1/github/sync").catch(() => {});
      const [reposRes, logsRes, instRes] = await Promise.all([
        apiClient.get<RepositoryItem[]>(API_ENDPOINTS.REPOSITORIES),
        apiClient.get<AuditLogItem[]>(API_ENDPOINTS.AUDIT_LOGS),
        apiClient
          .get<{ organizations: GitHubInstallationAccount[]; accounts: GitHubInstallationAccount[] }>(
            "/api/v1/github/installations"
          )
          .catch(() => ({ data: { organizations: [], accounts: [] } })),
      ]);
      const repositories = reposRes.data;
      const firstRepoId = repositories[0]?.id ?? null;
      set({
        repositories,
        auditLogs: logsRes.data,
        githubOrganizations: instRes.data.organizations,
        githubAccounts: instRes.data.accounts,
        selectedRepoId: get().selectedRepoId ?? firstRepoId,
        loading: false,
      });
      const activeId = get().selectedRepoId;
      if (activeId) {
        await get().fetchPolicy(activeId);
      }
    } catch (err) {
      set({
        loading: false,
        error: err instanceof Error ? err.message : "Failed to load dashboard data",
      });
    }
  },

  enrollRepository: async (payload) => {
    const res = await apiClient.post<RepositoryItem>(API_ENDPOINTS.REPOSITORIES, payload);
    set((state) => ({
      repositories: [...state.repositories, res.data],
      selectedRepoId: res.data.id,
    }));
  },

  fetchPolicy: async (repoId) => {
    try {
      const res = await apiClient.get<PolicyConfig>(API_ENDPOINTS.POLICY(repoId));
      set((state) => ({
        policies: { ...state.policies, [repoId]: res.data },
      }));
    } catch {
      // No policy configured yet for this repository
    }
  },

  savePolicy: async (repoId, policy) => {
    const res = await apiClient.put<PolicyConfig>(API_ENDPOINTS.POLICY(repoId), policy);
    set((state) => ({
      policies: { ...state.policies, [repoId]: res.data },
    }));
  },
}));

-- ==============================================================================
-- V1__initial_schema.sql
-- Sordian Core Governance Schema: Organizations, Repositories, Policies & Audits
-- ==============================================================================

-- 1. Organizations table
CREATE TABLE organizations (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    github_installation_id BIGINT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_organizations_slug ON organizations(slug);
CREATE INDEX idx_organizations_github_installation_id ON organizations(github_installation_id);

-- 2. Repositories table
CREATE TABLE repositories (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    github_repo_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    default_branch VARCHAR(100) NOT NULL DEFAULT 'main',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_repo_org_name UNIQUE (organization_id, name)
);

CREATE INDEX idx_repositories_org_id ON repositories(organization_id);
CREATE INDEX idx_repositories_name ON repositories(name);

-- 3. Repository Policies table
CREATE TABLE repository_policies (
    id UUID PRIMARY KEY,
    repository_id UUID NOT NULL REFERENCES repositories(id) ON DELETE CASCADE,
    version INTEGER NOT NULL DEFAULT 1,
    protected_branch_patterns VARCHAR(500) NOT NULL DEFAULT 'main,master,release/*',
    min_approvals INTEGER NOT NULL DEFAULT 1,
    allow_author_approval BOOLEAN NOT NULL DEFAULT FALSE,
    enforce_linear_history BOOLEAN NOT NULL DEFAULT TRUE,
    allow_branch_deletion BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL DEFAULT 'system',
    CONSTRAINT uq_policy_repo_version UNIQUE (repository_id, version)
);

CREATE INDEX idx_repository_policies_repo_id ON repository_policies(repository_id);

-- 4. Push Attempts (Audit trail) table
CREATE TABLE push_attempts (
    id UUID PRIMARY KEY,
    repository_id UUID NOT NULL REFERENCES repositories(id) ON DELETE CASCADE,
    pusher_id VARCHAR(100) NOT NULL,
    ref_name VARCHAR(255) NOT NULL,
    old_oid VARCHAR(40) NOT NULL,
    new_oid VARCHAR(40) NOT NULL,
    status VARCHAR(50) NOT NULL,
    rejection_reason VARCHAR(500),
    duration_ms BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_push_attempts_repo_id ON push_attempts(repository_id);
CREATE INDEX idx_push_attempts_created_at ON push_attempts(created_at);
CREATE INDEX idx_push_attempts_status ON push_attempts(status);

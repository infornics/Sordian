package com.infornics.sordian.modules.github.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.GitHubJwtGenerator;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.Organization;
import com.infornics.sordian.modules.governance.models.Repository;
import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import com.infornics.sordian.modules.governance.repositories.OrganizationRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/github")
@RequiredArgsConstructor
public class GitHubInstallationsController {

    private final GitHubAppProperties properties;
    private final GitHubJwtGenerator jwtGenerator;
    private final InstallationTokenBroker tokenBroker;
    private final OrganizationRepository organizationRepository;
    private final GitRepositoryRepository gitRepositoryRepository;
    private final RestClient.Builder restClientBuilder;

    @Transactional
    @PostMapping("/sync")
    public Map<String, Integer> syncRepositories() {
        int synced = 0;
        String jwt = jwtGenerator.generateJwt(properties.getAppId(), properties.getPrivateKeyPem());
        RestClient client = restClientBuilder.build();
        JsonNode installations = client.get()
                .uri(properties.getApiBaseUrl() + "/app/installations")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .retrieve()
                .body(JsonNode.class);

        if (installations != null && installations.isArray()) {
            for (JsonNode inst : installations) {
                long installationId = inst.path("id").asLong();
                String orgSlug = inst.path("account").path("login").asText();
                Organization org = organizationRepository.findBySlug(orgSlug)
                        .orElseGet(() -> organizationRepository.save(Organization.builder()
                                .id(UUID.randomUUID())
                                .slug(orgSlug)
                                .name(orgSlug)
                                .githubInstallationId(installationId)
                                .build()));

                String instToken = tokenBroker.getInstallationToken(installationId);
                JsonNode reposRes = client.get()
                        .uri(properties.getApiBaseUrl() + "/installation/repositories")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + instToken)
                        .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                        .header("X-GitHub-Api-Version", "2022-11-28")
                        .retrieve()
                        .body(JsonNode.class);

                JsonNode repos = reposRes != null ? reposRes.path("repositories") : null;
                if (repos != null && repos.isArray()) {
                    for (JsonNode r : repos) {
                        long githubRepoId = r.path("id").asLong();
                        String repoName = r.path("name").asText();
                        var existingById = gitRepositoryRepository.findByGithubRepoId(githubRepoId);
                        var existingByName = gitRepositoryRepository.findByOrganizationSlugAndName(orgSlug, repoName);
                        if (existingById.isEmpty() && existingByName.isEmpty()) {
                            gitRepositoryRepository.save(Repository.builder()
                                    .id(UUID.randomUUID())
                                    .organization(org)
                                    .githubRepoId(githubRepoId)
                                    .name(repoName)
                                    .defaultBranch(r.path("default_branch").asText("main"))
                                    .isActive(true)
                                    .build());
                            synced++;
                        } else if (existingByName.isPresent() && !existingByName.get().getGithubRepoId().equals(githubRepoId)) {
                            Repository existing = existingByName.get();
                            existing.setGithubRepoId(githubRepoId);
                            gitRepositoryRepository.save(existing);
                        }
                    }
                }
            }
        }
        return Map.of("synced", synced);
    }

    @GetMapping("/installations")
    public Map<String, List<InstallationAccount>> listInstallations() {
        List<InstallationAccount> organizations = new ArrayList<>();
        List<InstallationAccount> accounts = new ArrayList<>();

        String jwt = jwtGenerator.generateJwt(properties.getAppId(), properties.getPrivateKeyPem());
        JsonNode response = restClientBuilder.build()
                .get()
                .uri(properties.getApiBaseUrl() + "/app/installations")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .retrieve()
                .body(JsonNode.class);

        if (response != null && response.isArray()) {
            for (JsonNode inst : response) {
                long installationId = inst.path("id").asLong();
                JsonNode account = inst.path("account");
                String login = account.path("login").asText();
                String type = account.path("type").asText();
                String avatarUrl = account.path("avatar_url").asText(null);
                InstallationAccount item = new InstallationAccount(installationId, login, avatarUrl);
                if ("Organization".equalsIgnoreCase(type)) {
                    organizations.add(item);
                } else {
                    accounts.add(item);
                }
            }
        }

        return Map.of("organizations", organizations, "accounts", accounts);
    }

    public record InstallationAccount(long installationId, String login, String avatarUrl) {}
}

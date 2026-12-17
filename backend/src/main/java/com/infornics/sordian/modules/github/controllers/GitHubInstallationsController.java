package com.infornics.sordian.modules.github.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.GitHubJwtGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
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
    private final RestClient.Builder restClientBuilder;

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

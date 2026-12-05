package com.infornics.sordian.modules.github.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "sordian.github.app")
public class GitHubAppProperties {

    private String appId;
    private String privateKeyPem;
    private String webhookSecret;
    private String apiBaseUrl = "https://api.github.com";
    private long tokenRefreshBufferSeconds = 300;
}

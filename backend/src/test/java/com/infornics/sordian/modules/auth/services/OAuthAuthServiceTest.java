package com.infornics.sordian.modules.auth.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infornics.sordian.modules.auth.services.OAuthAuthService.AuthResult;
import com.infornics.sordian.modules.auth.services.OAuthAuthService.OAuthProviderConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({OAuthAuthService.class, JwtTokenService.class, ObjectMapper.class})
class OAuthAuthServiceTest {

    @Autowired
    private OAuthAuthService oAuthAuthService;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Test
    void loginWithOAuthProfile_crossProviderSameEmail_throwsConflict() {
        AuthResult googleLogin = oAuthAuthService.loginWithOAuthProfile(
                "GOOGLE", "g-123", "rachit@infornics.com", "Rachit", null);
        assertThat(jwtTokenService.verifyAndGetUserId(googleLogin.token()))
                .isEqualTo(googleLogin.user().getId());

        assertThatThrownBy(() -> oAuthAuthService.loginWithOAuthProfile(
                "GITHUB", "gh-999", "rachit@infornics.com", "Rachit", null))
                .isInstanceOf(OAuthProviderConflictException.class)
                .hasMessage("An account with this email already exists using GOOGLE. Please sign in with GOOGLE.");
    }
}

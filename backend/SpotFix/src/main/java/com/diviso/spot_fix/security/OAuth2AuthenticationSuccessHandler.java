package com.diviso.spot_fix.security;

import com.diviso.spot_fix.config.ApplicationProperties;
import com.diviso.spot_fix.domain.Authority;
import com.diviso.spot_fix.domain.User;
import com.diviso.spot_fix.repository.AuthorityRepository;
import com.diviso.spot_fix.repository.UserRepository;
import com.diviso.spot_fix.security.DomainUserDetailsService.UserWithId;
import java.util.Collections;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2AuthenticationSuccessHandler
    extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String frontendUrl;

    public OAuth2AuthenticationSuccessHandler(
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        ApplicationProperties applicationProperties
    ) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.frontendUrl = applicationProperties.getFrontendUrl();
    }

    @Override
    @Transactional
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws java.io.IOException {

        OAuth2AuthenticationToken oauthToken =
            (OAuth2AuthenticationToken) authentication;

        OAuth2User oauthUser = oauthToken.getPrincipal();

        String email = oauthUser.getAttribute("email");

        if (email == null || email.isBlank()) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Google account does not provide an email"
            );
            return;
        }

        User user = userRepository
            .findOneWithAuthoritiesByEmailIgnoreCase(email)
            .orElseGet(() -> createUser(oauthUser, email));

        UserWithId userWithId = UserWithId.fromUser(user);

        Authentication jwtAuthentication =
            new UsernamePasswordAuthenticationToken(
                userWithId,
                null,
                userWithId.getAuthorities()
            );

        String jwt = jwtService.createToken(jwtAuthentication, false);

        String redirectUrl =
            frontendUrl + "/oauth2/callback?token=" +
            java.net.URLEncoder.encode(
                jwt,
                java.nio.charset.StandardCharsets.UTF_8
            );

        response.sendRedirect(redirectUrl);
    }

    private User createUser(OAuth2User oauthUser, String email) {

        User user = new User();

        String login = generateUniqueLogin(email);

        user.setLogin(login);
        user.setEmail(email);

        user.setFirstName(
            oauthUser.getAttribute("given_name")
        );

        user.setLastName(
            oauthUser.getAttribute("family_name")
        );

        user.setImageUrl(
            oauthUser.getAttribute("picture")
        );

        user.setActivated(true);

        user.setLangKey("en");

        // Google users don't need a local password.
        // We still need a valid BCrypt hash because the DB column is NOT NULL.
        user.setPassword(
            passwordEncoder.encode(UUID.randomUUID().toString())
        );

        Authority userAuthority = authorityRepository
            .findById(AuthoritiesConstants.USER)
            .orElseThrow(() ->
                new IllegalStateException("ROLE_USER authority not found")
            );

        user.setAuthorities(
            Collections.singleton(userAuthority)
        );

        return userRepository.save(user);
    }

    private String generateUniqueLogin(String email) {

        String base = email.substring(
            0,
            email.indexOf('@')
        );

        base = base
            .replaceAll("[^a-zA-Z0-9]", "")
            .toLowerCase();

        if (base.isBlank()) {
            base = "google";
        }

        base = base.substring(
            0,
            Math.min(base.length(), 40)
        );

        String login = base;

        int counter = 1;

        while (userRepository.findOneByLogin(login).isPresent()) {
            String suffix = "_" + counter++;

            int maxBaseLength = 50 - suffix.length();

            login =
                base.substring(
                    0,
                    Math.min(base.length(), maxBaseLength)
                ) + suffix;
        }

        return login;
    }
}

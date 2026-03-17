package com.zmhspec.controller;

import com.zmhspec.dto.ApiResponse;
import com.zmhspec.entity.User;
import com.zmhspec.service.AuthService;
import com.zmhspec.service.OAuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/auth/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oAuthService;
    private final AuthService authService;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;
    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String googleClientSecret;
    @Value("${spring.security.oauth2.client.registration.github.client-id}")
    private String githubClientId;
    @Value("${spring.security.oauth2.client.registration.github.client-secret}")
    private String githubClientSecret;
    @Value("${app.cors.allowed-origins}")
    private String frontendUrl;

    // --- Google OAuth ---

    @GetMapping("/google")
    public void initiateGoogleLogin(HttpServletResponse response) throws IOException {
        String state = oAuthService.generateState();
        String redirectUri = URLEncoder.encode(getBaseUrl() + "/auth/oauth/google/callback", StandardCharsets.UTF_8);
        String url = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + googleClientId
                + "&redirect_uri=" + redirectUri
                + "&response_type=code"
                + "&scope=openid%20profile%20email"
                + "&state=" + state;
        response.sendRedirect(url);
    }

    @GetMapping("/google/callback")
    public void handleGoogleCallback(@RequestParam String code, @RequestParam String state,
                                     HttpServletResponse response) throws IOException {
        if (!oAuthService.validateState(state)) {
            response.sendRedirect(frontendUrl + "/login?error=csrf");
            return;
        }

        try {
            // Exchange code for token
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("code", code);
            params.add("client_id", googleClientId);
            params.add("client_secret", googleClientSecret);
            params.add("redirect_uri", getBaseUrl() + "/auth/oauth/google/callback");
            params.add("grant_type", "authorization_code");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            ResponseEntity<Map> tokenResponse = restTemplate.exchange(
                    "https://oauth2.googleapis.com/token",
                    HttpMethod.POST,
                    new HttpEntity<>(params, headers),
                    Map.class);

            String accessToken = (String) tokenResponse.getBody().get("access_token");

            // Get user info
            HttpHeaders userHeaders = new HttpHeaders();
            userHeaders.setBearerAuth(accessToken);
            ResponseEntity<Map> userResponse = restTemplate.exchange(
                    "https://www.googleapis.com/oauth2/v2/userinfo",
                    HttpMethod.GET,
                    new HttpEntity<>(userHeaders),
                    Map.class);

            Map userInfo = userResponse.getBody();
            String providerUserId = (String) userInfo.get("id");
            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");

            User user = oAuthService.handleOAuthCallback("google", providerUserId, email, name, accessToken);
            authService.setAuthCookies(response, user);
            response.sendRedirect(frontendUrl + "/");
        } catch (Exception e) {
            response.sendRedirect(frontendUrl + "/login?error=oauth_failed");
        }
    }

    // --- GitHub OAuth ---

    @GetMapping("/github")
    public void initiateGithubLogin(HttpServletResponse response) throws IOException {
        String state = oAuthService.generateState();
        String redirectUri = URLEncoder.encode(getBaseUrl() + "/auth/oauth/github/callback", StandardCharsets.UTF_8);
        String url = "https://github.com/login/oauth/authorize"
                + "?client_id=" + githubClientId
                + "&redirect_uri=" + redirectUri
                + "&scope=user:email"
                + "&state=" + state;
        response.sendRedirect(url);
    }

    @GetMapping("/github/callback")
    public void handleGithubCallback(@RequestParam String code, @RequestParam String state,
                                     HttpServletResponse response) throws IOException {
        if (!oAuthService.validateState(state)) {
            response.sendRedirect(frontendUrl + "/login?error=csrf");
            return;
        }

        try {
            // Exchange code for token
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");

            Map<String, String> body = Map.of(
                    "client_id", githubClientId,
                    "client_secret", githubClientSecret,
                    "code", code,
                    "redirect_uri", getBaseUrl() + "/auth/oauth/github/callback"
            );

            ResponseEntity<Map> tokenResponse = restTemplate.exchange(
                    "https://github.com/login/oauth/access_token",
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    Map.class);

            String accessToken = (String) tokenResponse.getBody().get("access_token");

            // Get user info
            HttpHeaders userHeaders = new HttpHeaders();
            userHeaders.setBearerAuth(accessToken);
            ResponseEntity<Map> userResponse = restTemplate.exchange(
                    "https://api.github.com/user",
                    HttpMethod.GET,
                    new HttpEntity<>(userHeaders),
                    Map.class);

            Map userInfo = userResponse.getBody();
            String providerUserId = String.valueOf(userInfo.get("id"));
            String email = (String) userInfo.get("email");
            String login = (String) userInfo.get("login");

            // If email is private, fetch from emails API
            if (email == null) {
                ResponseEntity<Object[]> emailsResponse = restTemplate.exchange(
                        "https://api.github.com/user/emails",
                        HttpMethod.GET,
                        new HttpEntity<>(userHeaders),
                        Object[].class);
                for (Object emailObj : emailsResponse.getBody()) {
                    Map emailMap = (Map) emailObj;
                    if (Boolean.TRUE.equals(emailMap.get("primary"))) {
                        email = (String) emailMap.get("email");
                        break;
                    }
                }
            }

            User user = oAuthService.handleOAuthCallback("github", providerUserId, email, login, accessToken);
            authService.setAuthCookies(response, user);
            response.sendRedirect(frontendUrl + "/");
        } catch (Exception e) {
            response.sendRedirect(frontendUrl + "/login?error=oauth_failed");
        }
    }

    // --- Link OAuth to existing account ---

    @PostMapping("/{provider}/link")
    public ResponseEntity<ApiResponse<Void>> linkOAuthAccount(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String provider,
            @RequestBody Map<String, String> body) {
        oAuthService.linkOAuthAccount(currentUser, provider,
                body.get("providerUserId"), body.get("accessToken"));
        return ResponseEntity.ok(ApiResponse.success("OAuth账号关联成功"));
    }

    // --- Unlink OAuth account ---

    @DeleteMapping("/{provider}")
    public ResponseEntity<ApiResponse<Void>> unlinkOAuthAccount(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String provider) {
        oAuthService.unlinkOAuthAccount(currentUser, provider);
        return ResponseEntity.ok(ApiResponse.success("OAuth账号解绑成功"));
    }

    private String getBaseUrl() {
        return "http://localhost:8080";
    }
}

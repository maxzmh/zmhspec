package com.zmhspec.service;

import com.zmhspec.entity.OAuthAccount;
import com.zmhspec.entity.User;
import com.zmhspec.repository.OAuthAccountRepository;
import com.zmhspec.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OAuthService {

    private final UserRepository userRepository;
    private final OAuthAccountRepository oauthAccountRepository;

    private final ConcurrentHashMap<String, String> stateStore = new ConcurrentHashMap<>();

    public String generateState() {
        String state = UUID.randomUUID().toString();
        stateStore.put(state, "valid");
        return state;
    }

    public boolean validateState(String state) {
        return stateStore.remove(state) != null;
    }

    @Transactional
    public User handleOAuthCallback(String provider, String providerUserId, String email,
                                     String username, String accessToken) {
        // Check if OAuth account already exists
        return oauthAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .map(oa -> oa.getUser())
                .orElseGet(() -> createOrLinkUser(provider, providerUserId, email, username, accessToken));
    }

    @Transactional
    public OAuthAccount linkOAuthAccount(User currentUser, String provider, String providerUserId,
                                          String accessToken) {
        // Check if this OAuth account is already linked to another user
        oauthAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("该" + provider + "账号已关联其他用户");
                });

        OAuthAccount oauthAccount = new OAuthAccount();
        oauthAccount.setUser(currentUser);
        oauthAccount.setProvider(provider);
        oauthAccount.setProviderUserId(providerUserId);
        oauthAccount.setAccessToken(accessToken);

        return oauthAccountRepository.save(oauthAccount);
    }

    @Transactional
    public void unlinkOAuthAccount(User user, String provider) {
        OAuthAccount account = oauthAccountRepository.findByProviderAndProviderUserId(provider,
                user.getOauthAccounts().stream()
                        .filter(oa -> oa.getProvider().equals(provider))
                        .map(OAuthAccount::getProviderUserId)
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("未关联该" + provider + "账号"))
        ).orElseThrow(() -> new IllegalArgumentException("未关联该" + provider + "账号"));

        // Check: must retain at least one login method
        boolean hasPassword = user.getPasswordHash() != null;
        long oauthCount = user.getOauthAccounts().size();

        if (!hasPassword && oauthCount <= 1) {
            throw new IllegalArgumentException("请先设置密码再解绑，否则将无法登录");
        }

        if (hasPassword && oauthCount <= 0) {
            throw new IllegalArgumentException("至少保留一种登录方式");
        }

        oauthAccountRepository.delete(account);
        user.getOauthAccounts().removeIf(oa -> oa.getProvider().equals(provider));
    }

    private User createOrLinkUser(String provider, String providerUserId, String email,
                                   String username, String accessToken) {
        // Try to find existing user by email
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            // Create new user
            user = new User();
            user.setEmail(email);
            user.setUsername(ensureUniqueUsername(username));
            user = userRepository.save(user);
        }

        // Link OAuth account
        OAuthAccount oauthAccount = new OAuthAccount();
        oauthAccount.setUser(user);
        oauthAccount.setProvider(provider);
        oauthAccount.setProviderUserId(providerUserId);
        oauthAccount.setAccessToken(accessToken);
        oauthAccountRepository.save(oauthAccount);

        return user;
    }

    private String ensureUniqueUsername(String username) {
        if (!userRepository.existsByUsername(username)) {
            return username;
        }
        String candidate;
        int suffix = 1;
        do {
            candidate = username + suffix++;
        } while (userRepository.existsByUsername(candidate));
        return candidate;
    }
}

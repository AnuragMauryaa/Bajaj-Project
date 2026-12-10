package com.mingled.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);
    private static final SecureRandom RANDOM = new SecureRandom();
    private final AuthAccountRepository accounts;
    private final RefreshSessionRepository sessions;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long accessMinutes;
    private final long refreshDays;

    public AuthService(AuthAccountRepository accounts, RefreshSessionRepository sessions, PasswordEncoder passwords,
            JwtEncoder jwtEncoder, @Value("${mingled.jwt.issuer}") String issuer,
            @Value("${mingled.jwt.access-token-minutes}") long accessMinutes,
            @Value("${mingled.jwt.refresh-token-days}") long refreshDays) {
        this.accounts = accounts; this.sessions = sessions; this.passwords = passwords; this.jwtEncoder = jwtEncoder;
        this.issuer = issuer; this.accessMinutes = accessMinutes; this.refreshDays = refreshDays;
    }

    @Transactional
    public TokenResponse signUp(String email, String password, String displayName) {
        String normalized = normalize(email);
        if (accounts.existsByEmail(normalized)) throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        AuthAccount account = accounts.save(new AuthAccount(normalized, passwords.encode(password), displayName.trim()));
        return issue(account);
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public TokenResponse signIn(String email, String password) {
        AuthAccount account = accounts.findByEmail(normalize(email)).orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        Instant now = Instant.now();
        if (account.getLockedUntil() != null && account.getLockedUntil().isAfter(now))
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Sign-in is temporarily unavailable. Try again later.");
        if (!account.isEnabled() || !passwords.matches(password, account.getPasswordHash())) {
            int failures = account.getFailedSignIns() + 1;
            account.recordFailure(failures >= MAX_FAILURES ? now.plus(LOCK_DURATION) : null);
            throw new BadCredentialsException("Invalid email or password");
        }
        account.clearFailures();
        return issue(account);
    }

    @Transactional
    public TokenResponse refresh(String rawToken) {
        RefreshSession old = sessions.findByTokenHashForUpdate(hash(rawToken)).orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if (old.isRevoked() || !old.getExpiresAt().isAfter(Instant.now())) throw new BadCredentialsException("Invalid refresh token");
        AuthAccount account = accounts.findById(old.getAccountId()).orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        old.revoke();
        return issue(account);
    }

    @Transactional
    public void signOut(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        sessions.findByTokenHash(hash(rawToken)).ifPresent(RefreshSession::revoke);
    }

    private TokenResponse issue(AuthAccount account) {
        Instant now = Instant.now();
        Instant expires = now.plus(Duration.ofMinutes(accessMinutes));
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).subject(account.getEmail()).issuedAt(now).expiresAt(expires)
                .id(UUID.randomUUID().toString()).claim("roles", java.util.List.of("USER"))
                .claim("account_id", account.getId().toString()).build();
        String access = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        byte[] bytes = new byte[48]; RANDOM.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.save(new RefreshSession(hash(refresh), account.getId(), now.plus(Duration.ofDays(refreshDays))));
        return new TokenResponse("Bearer", access, Duration.between(now, expires).toSeconds(), refresh,
                new AccountView(account.getId(), account.getEmail(), account.getDisplayName()));
    }
    private static String normalize(String email) { return email.trim().toLowerCase(java.util.Locale.ROOT); }
    private static String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    public record TokenResponse(String tokenType, String accessToken, long expiresIn, String refreshToken, AccountView account) { }
    public record AccountView(UUID id, String email, String displayName) { }
}







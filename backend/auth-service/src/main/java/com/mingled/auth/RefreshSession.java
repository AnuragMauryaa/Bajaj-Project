package com.mingled.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_sessions", indexes = @Index(name = "idx_refresh_hash", columnList = "tokenHash", unique = true))
public class RefreshSession {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, length = 64) private String tokenHash;
    @Column(nullable = false) private UUID accountId;
    @Column(nullable = false) private Instant expiresAt;
    @Column(nullable = false) private boolean revoked = false;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected RefreshSession() { }
    public RefreshSession(String tokenHash, UUID accountId, Instant expiresAt) { this.tokenHash = tokenHash; this.accountId = accountId; this.expiresAt = expiresAt; }
    public UUID getAccountId() { return accountId; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isRevoked() { return revoked; }
    public void revoke() { revoked = true; }
}

package com.mingled.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_accounts")
public class AuthAccount {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true, length = 320)
    private String email;
    @Column(nullable = false, length = 100)
    private String passwordHash;
    @Column(nullable = false, length = 80)
    private String displayName;
    @Column(nullable = false)
    private boolean enabled = true;
    @Column(nullable = false)
    private int failedSignIns = 0;
    private Instant lockedUntil;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected AuthAccount() { }
    public AuthAccount(String email, String passwordHash, String displayName) {
        this.email = email; this.passwordHash = passwordHash; this.displayName = displayName;
    }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getDisplayName() { return displayName; }
    public boolean isEnabled() { return enabled; }
    public int getFailedSignIns() { return failedSignIns; }
    public Instant getLockedUntil() { return lockedUntil; }
    public void recordFailure(Instant lockUntil) { failedSignIns++; if (lockUntil != null) lockedUntil = lockUntil; }
    public void clearFailures() { failedSignIns = 0; lockedUntil = null; }
}

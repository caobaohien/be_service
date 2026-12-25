package com.clt.identity.service;

import com.clt.identity.config.JwtProperties;
import com.clt.identity.entity.AppUser;
import com.clt.identity.entity.RefreshToken;
import com.clt.identity.exception.AppException;
import com.clt.identity.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Opaque, single-use refresh tokens with rotation and reuse detection.
 * Only a SHA-256 hash is persisted; presenting an already-used token revokes its whole family.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository repository;
    private final JwtProperties props;
    private final Clock clock;

    public record Rotation(AppUser user, String newToken) {}

    public long ttlSeconds() {
        return props.refreshTtl().toSeconds();
    }

    /** Starts a new family (a fresh login). */
    @Transactional
    public String issue(AppUser user, String deviceInfo) {
        return issue(user, UUID.randomUUID(), deviceInfo);
    }

    /** noRollbackFor: the family revocation on reuse must be committed even though we throw. */
    @Transactional(noRollbackFor = AppException.class)
    public Rotation rotate(String rawToken) {
        RefreshToken current = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> AppException.unauthenticated("Invalid refresh token"));

        if (current.getRevokedAt() != null) {
            repository.revokeFamily(current.getFamilyId(), clock.instant());
            throw AppException.unauthenticated("Refresh token reuse detected");
        }
        if (current.getExpiresAt().isBefore(clock.instant())) {
            throw AppException.unauthenticated("Refresh token expired");
        }
        current.setRevokedAt(clock.instant());
        String next = issue(current.getUser(), current.getFamilyId(), current.getDeviceInfo());
        return new Rotation(current.getUser(), next);
    }

    /** Logout: idempotent, kills the whole login session. */
    @Transactional
    public void revoke(String rawToken) {
        repository.findByTokenHash(hash(rawToken))
                .ifPresent(t -> repository.revokeFamily(t.getFamilyId(), clock.instant()));
    }

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    void purgeExpired() {
        repository.deleteExpiredBefore(clock.instant().minus(Duration.ofDays(7)));
    }

    private String issue(AppUser user, UUID family, String deviceInfo) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(hash(raw))
                .familyId(family)
                .deviceInfo(deviceInfo)
                .expiresAt(clock.instant().plus(props.refreshTtl()))
                .build());
        return raw;
    }

    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

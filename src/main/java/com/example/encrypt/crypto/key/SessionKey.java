package com.example.encrypt.crypto.key;

import lombok.Getter;

import javax.crypto.SecretKey;
import java.time.Instant;

@Getter
public class SessionKey {

    private final String sessionId;
    private final SecretKey secretKey;
    private final Instant createdAt;
    private final Instant expiresAt;

    public SessionKey(String sessionId, SecretKey secretKey, Instant createdAt, Instant expiresAt) {
        this.sessionId = sessionId;
        this.secretKey = secretKey;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public boolean expired() {
        return Instant.now().isAfter(expiresAt);
    }
}
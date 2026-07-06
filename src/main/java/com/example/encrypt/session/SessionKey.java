package com.example.encrypt.session;

import lombok.Getter;

import javax.crypto.SecretKey;
import java.time.Instant;

@Getter
public class SessionKey {
    private final String sessionId;
    private final SecretKey aesKey;
    private final Instant expiresAt;

    public SessionKey(String sessionId, SecretKey aesKey, Instant expiresAt) {
        this.sessionId = sessionId;
        this.aesKey = aesKey;
        this.expiresAt = expiresAt;
    }

    public boolean expired() {
        return Instant.now().isAfter(expiresAt);
    }
}
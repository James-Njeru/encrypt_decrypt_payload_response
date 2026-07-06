package com.example.encrypt.crypto.key;

import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryKeyService implements KeyService {

    private final Map<String, SessionKey> sessions = new ConcurrentHashMap<>();

    @Override
    public SessionKey createSession() {
        try {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(256);

            SecretKey key = generator.generateKey();

            String id = UUID.randomUUID().toString();

            SessionKey session = new SessionKey(id, key, Instant.now(),
                            Instant.now().plus(30, ChronoUnit.MINUTES));

            sessions.put(id, session);

            return session;

        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException(ex);
        }

    }

    @Override
    public SessionKey get(String sessionId) {

        SessionKey session = sessions.get(sessionId);

        if (session == null) return null;

        if (session.expired()) {
            sessions.remove(sessionId);

            return null;
        }
        return session;
    }

    @Override
    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

}
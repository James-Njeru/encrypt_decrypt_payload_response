package com.example.encrypt.session;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemorySessionRepository implements SessionRepository {

    private final Map<String, SessionKey> store = new ConcurrentHashMap<>();

    @Override
    public void save(SessionKey session) {
        store.put(session.getSessionId(), session);
    }

    @Override
    public SessionKey get(String sessionId) {

        SessionKey session = store.get(sessionId);

        if (session == null) return null;

        if (session.expired()) {
            store.remove(sessionId);
            return null;
        }
        return session;
    }

    @Override
    public void remove(String sessionId) {
        store.remove(sessionId);
    }

}
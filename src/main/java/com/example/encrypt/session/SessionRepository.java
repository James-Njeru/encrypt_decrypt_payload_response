package com.example.encrypt.session;

public interface SessionRepository {

    void save(SessionKey session);

    SessionKey get(String sessionId);

    void remove(String sessionId);
}
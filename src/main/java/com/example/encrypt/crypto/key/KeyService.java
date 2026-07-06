package com.example.encrypt.crypto.key;

public interface KeyService {

    SessionKey createSession();

    SessionKey get(String sessionId);

    void remove(String sessionId);

}
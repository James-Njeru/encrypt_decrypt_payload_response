package com.example.encrypt.controller;

import com.example.encrypt.crypto.RsaCryptoService;
import com.example.encrypt.dto.SessionRequest;
import com.example.encrypt.session.SessionKey;
import com.example.encrypt.session.SessionRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/encryption")
public class EncryptionSessionController {

    private final RsaCryptoService rsaCryptoService;
    private final SessionRepository sessionRepository;

    public EncryptionSessionController(RsaCryptoService rsaCryptoService, SessionRepository sessionRepository) {
        this.rsaCryptoService = rsaCryptoService;
        this.sessionRepository = sessionRepository;
    }

    @PostMapping("/session")
    public Map<String, String> createSession(@RequestBody SessionRequest request) {
        try {
            // 1. Decode Base64
            byte[] encryptedKey = Base64.getDecoder().decode(request.getEncryptedAesKey());

            // 2. Decrypt AES key using RSA private key
            byte[] aesKeyBytes = rsaCryptoService.decrypt(encryptedKey);

            SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

            // 3. Create session
            String sessionId = UUID.randomUUID().toString();

            SessionKey session = new SessionKey(sessionId, aesKey, Instant.now().plusSeconds(1800));

            sessionRepository.save(session);

            // 4. Return session id
            return Map.of("sessionId", sessionId);

        } catch (Exception ex) {
            throw new RuntimeException("Session creation failed", ex);
        }
    }

}
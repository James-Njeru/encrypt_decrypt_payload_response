package com.example.encrypt.advice;

import com.example.encrypt.crypto.CryptoService;
import com.example.encrypt.annotation.Encrypted;
import com.example.encrypt.crypto.key.KeyService;
import com.example.encrypt.crypto.key.SessionKey;
import com.example.encrypt.dto.EncryptedPayload;
import com.example.encrypt.util.EncryptionUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice
public class EncryptionResponseAdvice implements ResponseBodyAdvice<Object> {

    private final ObjectMapper mapper;
    private final CryptoService cryptoService;
    private final KeyService keyService;

    public EncryptionResponseAdvice(ObjectMapper mapper,
                                    CryptoService cryptoService, KeyService keyService) {
        this.mapper = mapper;
        this.cryptoService = cryptoService;
        this.keyService = keyService;
    }

    @Override
    public boolean supports(
            MethodParameter returnType,
            Class<? extends HttpMessageConverter<?>> converterType) {

        return EncryptionUtils.encrypted(returnType);
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType contentType,
            Class<? extends HttpMessageConverter<?>> converterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {

        try {

            // 1. Skip null
            if (body == null) {
                return null;
            }

            // 2. Prevent double encryption
            if (body instanceof EncryptedPayload) {
                return body;
            }

            // 3. Convert to JSON
            String json = mapper.writeValueAsString(body);

            // 4. Encrypt
            String sessionId = request.getHeaders().getFirst("X-Encryption-Session");
            SessionKey session = keyService.get(sessionId);

            if (session == null) {
                throw new RuntimeException("Invalid encryption session");
            }

            String encrypted = cryptoService.encrypt(json, session.getSecretKey());

            // 5. Ensure correct content type
            response.getHeaders()
                    .setContentType(MediaType.APPLICATION_JSON);

            return new EncryptedPayload(encrypted);

        } catch (Exception ex) {
            throw new RuntimeException("Encryption failed", ex);
        }
    }
}
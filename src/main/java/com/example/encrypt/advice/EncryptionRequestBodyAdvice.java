package com.example.encrypt.advice;

import com.example.encrypt.crypto.CryptoService;
import com.example.encrypt.annotation.Encrypted;
import com.example.encrypt.crypto.key.KeyService;
import com.example.encrypt.crypto.key.SessionKey;
import com.example.encrypt.dto.EncryptedPayload;
import com.example.encrypt.util.EncryptionUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

//A servlet filter cannot reliably know which controller method will handle the request.
//When your OncePerRequestFilter runs, Spring hasn't selected the controller yet
//Spring already has an extension point specifically for processing @RequestBody.

@RestControllerAdvice
public class EncryptionRequestBodyAdvice extends RequestBodyAdviceAdapter {

    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper;
    private final KeyService keyService;

    public EncryptionRequestBodyAdvice(
            CryptoService cryptoService,
            ObjectMapper objectMapper,
            KeyService keyService) {

        this.cryptoService = cryptoService;
        this.objectMapper = objectMapper;
        this.keyService = keyService;
    }

    @Override
    public boolean supports(
            MethodParameter parameter,
            Type targetType,
            Class<? extends HttpMessageConverter<?>> converterType) {

        return EncryptionUtils.encrypted(parameter);
    }

    @Override
    public HttpInputMessage beforeBodyRead(
            HttpInputMessage inputMessage,
            MethodParameter parameter,
            Type targetType,
            Class<? extends HttpMessageConverter<?>> converterType)
            throws IOException {

        String body = StreamUtils.copyToString(
                inputMessage.getBody(),
                StandardCharsets.UTF_8);

        if (body.isBlank()) {
            return inputMessage;
        }

        EncryptedPayload encryptedPayload =
                objectMapper.readValue(body, EncryptedPayload.class);

        if (encryptedPayload.getPayload() == null
                || encryptedPayload.getPayload().isBlank()) {
            throw new IllegalArgumentException("Encrypted payload is missing.");
        }

        String sessionId =
                inputMessage.getHeaders()
                        .getFirst("X-Encryption-Session");

        if (sessionId == null) {
            throw new IllegalArgumentException("Missing encryption session");
        }

        SessionKey session = keyService.get(sessionId);

        if (session == null) {
            throw new IllegalArgumentException("Invalid or expired session");
        }

        String decryptedJson =
                cryptoService.decrypt(
                        encryptedPayload.getPayload(),
                        session.getSecretKey()
                );

        return new HttpInputMessage() {

            @Override
            public InputStream getBody() {
                return new ByteArrayInputStream(
                        decryptedJson.getBytes(StandardCharsets.UTF_8));
            }

            @Override
            public HttpHeaders getHeaders() {
                return inputMessage.getHeaders();
            }
        };
    }
}

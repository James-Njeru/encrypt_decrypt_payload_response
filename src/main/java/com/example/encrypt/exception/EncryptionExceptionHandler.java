package com.example.encrypt.exception;

import com.example.encrypt.crypto.CryptoException;
import com.example.encrypt.dto.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class EncryptionExceptionHandler {

    @ExceptionHandler(CryptoException.class)
    public ResponseEntity<?> handle(CryptoException ex) {

        return ResponseEntity.badRequest()
                .body(new ErrorResponse("INVALID_ENCRYPTION", ex.getMessage()));
    }

}
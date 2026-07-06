package com.example.encrypt.util;

import com.example.encrypt.annotation.Encrypted;
import org.springframework.core.MethodParameter;

public final class EncryptionUtils {

    private EncryptionUtils() {
    }

    public static boolean encrypted(MethodParameter parameter) {

        return parameter.hasMethodAnnotation(Encrypted.class)
                || parameter.getContainingClass()
                .isAnnotationPresent(Encrypted.class);
    }

}
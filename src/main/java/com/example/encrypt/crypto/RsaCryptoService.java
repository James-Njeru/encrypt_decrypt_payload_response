package com.example.encrypt.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.security.PrivateKey;

@Service
public class RsaCryptoService {

    private final PrivateKey privateKey;

    public RsaCryptoService(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public byte[] decrypt(byte[] encrypted) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            cipher.init(Cipher.DECRYPT_MODE, privateKey);

            return cipher.doFinal(encrypted);

        } catch (Exception ex) {
            throw new RuntimeException("RSA decryption failed", ex);
        }
    }

}
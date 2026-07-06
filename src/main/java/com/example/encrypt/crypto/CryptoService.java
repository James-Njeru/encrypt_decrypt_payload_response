package com.example.encrypt.crypto;

import javax.crypto.SecretKey;

public interface CryptoService {

    String encrypt(String plaintext, SecretKey key);

    String decrypt(String ciphertext, SecretKey key);

}
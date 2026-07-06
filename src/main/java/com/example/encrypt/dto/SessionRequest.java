package com.example.encrypt.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SessionRequest {

    private String encryptedAesKey;

}
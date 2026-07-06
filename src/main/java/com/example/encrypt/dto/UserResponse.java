package com.example.encrypt.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {

    private String message;

    public UserResponse(String message) {
        this.message = message;
    }

}
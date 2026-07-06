package com.example.encrypt.controller;

import com.example.encrypt.annotation.Encrypted;
import com.example.encrypt.dto.UserRequest;
import com.example.encrypt.dto.UserResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@Encrypted can be applied to either a controller or an individual method

@RestController
@RequestMapping("/users")
public class UserController {

    @PostMapping
    @Encrypted
    public UserResponse create(
            @RequestBody UserRequest request) {

        return new UserResponse(
                "Welcome " + request.getName());

    }

}
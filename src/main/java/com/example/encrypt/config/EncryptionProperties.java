package com.example.encrypt.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("encryption")
@Getter
@Setter
public class EncryptionProperties {

    private boolean enabled = true;

    private String header = "X-Encryption-Session";

    private Duration sessionTimeout = Duration.ofMinutes(30);

}
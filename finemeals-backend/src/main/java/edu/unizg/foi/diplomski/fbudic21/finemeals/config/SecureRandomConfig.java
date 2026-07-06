package edu.unizg.foi.diplomski.fbudic21.finemeals.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecureRandomConfig {

    @Bean
    public java.security.SecureRandom secureRandom() {
        return new java.security.SecureRandom();
    }
}

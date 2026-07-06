package edu.unizg.foi.diplomski.fbudic21.finemeals.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private Token access;
    private Token refresh;

    @Getter
    @Setter
    public static class Token {
        private String secret;
        private long validMillis;
    }
}

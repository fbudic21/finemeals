package edu.unizg.foi.diplomski.fbudic21.finemeals.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.clients.spoonacular")
public class SpoonacularConfig {

    private String apiKey;
    private String baseUrl;
    private Map<String, String> endpoints = new HashMap<>();

}

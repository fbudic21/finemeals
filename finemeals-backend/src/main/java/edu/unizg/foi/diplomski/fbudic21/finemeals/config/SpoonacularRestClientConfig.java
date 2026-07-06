package edu.unizg.foi.diplomski.fbudic21.finemeals.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class SpoonacularRestClientConfig {

    @Bean
    public RestClient spoonacularRestClient(SpoonacularConfig spoonacularConfig) {
        return RestClient.builder()
                .baseUrl(spoonacularConfig.getBaseUrl())
                .defaultHeader("x-api-key", spoonacularConfig.getApiKey())
                .build();
    }
}

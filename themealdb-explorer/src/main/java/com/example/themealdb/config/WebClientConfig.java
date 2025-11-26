package com.example.themealdb.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${mealdb.base-url:https://www.themealdb.com/api/json/v1/1}")
    private String baseUrl;

    // explicit WebClient.Builder bean so auto-wiring works in all environments
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    // named WebClient bean for the MealDb client
    @Bean
    public WebClient mealDbWebClient(WebClient.Builder builder) {
        return builder.baseUrl(baseUrl).build();
    }
}

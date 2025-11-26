package com.example.themealdb.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Component
public class MealDbClient {

    private final WebClient client;

    // WebClient is configured in WebClientConfig and injected
    public MealDbClient(WebClient mealDbWebClient) {
        this.client = mealDbWebClient;
    }

    public Mono<Map> searchByName(String q) {
        return client.get()
                .uri(uriBuilder -> uriBuilder.path("/search.php")
                        .queryParam("s", q)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10));
    }

    public Mono<Map> lookupById(String id) {
        return client.get()
                .uri(uriBuilder -> uriBuilder.path("/lookup.php")
                        .queryParam("i", id)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10));
    }

    public Mono<Map> randomMeal() {
        return client.get()
                .uri("/random.php")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10));
    }

    public Mono<Map> listCategories() {
        return client.get()
                .uri("/list.php?c=list")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10));
    }

    public Mono<Map> filterByCategory(String category) {
        return client.get()
                .uri(uriBuilder -> uriBuilder.path("/filter.php")
                        .queryParam("c", category)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10));
    }
}

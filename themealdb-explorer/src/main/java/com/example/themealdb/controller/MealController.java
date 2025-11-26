package com.example.themealdb.controller;

import com.example.themealdb.dto.MealSummary;
import java.util.List;

import com.example.themealdb.service.MealService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    @GetMapping("/meals/search")
    public ResponseEntity<?> search(@RequestParam("q") String q) {
        if (q == null || q.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "q query param required"));
        }
        Mono<Map> result = mealService.searchMeals(q.trim());
        Map body = result.block(); // simple synchronous response
        return ResponseEntity.ok(body);
    }

    @GetMapping("/meals/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        if (id == null || id.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "id required"));
        }
        Map body = mealService.getMealById(id).block();
        return ResponseEntity.ok(body);
    }

    @GetMapping("/meals/random")
    public ResponseEntity<?> random() {
        Map body = mealService.getRandomMeal().block();
        return ResponseEntity.ok(body);
    }

    // Search -> simplified summaries
    @GetMapping("/meals/search-simple")
    public ResponseEntity<?> searchSimple(@RequestParam("q") String q) {
        if (q == null || q.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "q query param required"));
        }
        List<MealSummary> list = mealService.searchMealsSummary(q.trim());
        return ResponseEntity.ok(list);
    }

    // Category -> simplified summaries
    @GetMapping("/categories/{category}/meals-simple")
    public ResponseEntity<?> mealsByCategorySimple(@PathVariable String category) {
        if (category == null || category.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "category required"));
        }
        List<MealSummary> list = mealService.mealsByCategorySummary(category);
        return ResponseEntity.ok(list);
    }



    @GetMapping("/categories")
    public ResponseEntity<?> categories() {
        Map body = mealService.listCategories().block();
        return ResponseEntity.ok(body);
    }

    @GetMapping("/categories/{category}/meals")
    public ResponseEntity<?> mealsByCategory(@PathVariable String category) {
        if (category == null || category.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "category required"));
        }
        Map body = mealService.mealsByCategory(category).block();
        return ResponseEntity.ok(body);
    }
}

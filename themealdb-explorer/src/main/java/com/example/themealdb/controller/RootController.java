package com.example.themealdb.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class RootController {

    // Simple JSON on root
    @GetMapping("/")
    public ResponseEntity<?> root() {
        return ResponseEntity.ok(Map.of(
                "app", "Themealdb Explorer backend",
                "status", "running",
                "endpoints", Map.of(
                        "health", "/api/health",
                        "categories", "/api/categories",
                        "search", "/api/meals/search?q={name}",
                        "mealById", "/api/meals/{id}",
                        "random", "/api/meals/random"
                )
        ));
    }

    // OR if you prefer a redirect to the health endpoint, use:
    // @GetMapping("/")
    // public String rootRedirect() {
    //     return "redirect:/api/health";
    // }
}

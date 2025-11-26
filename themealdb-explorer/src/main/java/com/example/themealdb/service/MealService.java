package com.example.themealdb.service;

import com.example.themealdb.client.MealDbClient;
import com.example.themealdb.dto.MealSummary;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class MealService {

    private final MealDbClient mealDbClient;

    public MealService(MealDbClient mealDbClient) {
        this.mealDbClient = mealDbClient;
    }

    @Cacheable(cacheNames = "search", key = "#q")
    public Mono<Map> searchMeals(String q) {
        return mealDbClient.searchByName(q);
    }

    @Cacheable(cacheNames = "mealById", key = "#id")
    public Mono<Map> getMealById(String id) {
        return mealDbClient.lookupById(id);
    }

    // not cached
    public Mono<Map> getRandomMeal() {
        return mealDbClient.randomMeal();
    }

    @Cacheable(cacheNames = "categories")
    public Mono<Map> listCategories() {
        return mealDbClient.listCategories();
    }

    @Cacheable(cacheNames = "categoryMeals", key = "#category")
    public Mono<Map> mealsByCategory(String category) {
        return mealDbClient.filterByCategory(category);
    }

    // ----- helper/summary methods used by simplified endpoints -----

    private String safeGet(Map m, String key) {
        if (m == null) return null;
        Object v = m.get(key);
        return v == null ? null : String.valueOf(v);
    }

    private List<MealSummary> mapToSummaries(Map raw) {
        if (raw == null) return Collections.emptyList();
        Object mealsObj = raw.get("meals");
        if (!(mealsObj instanceof List)) return Collections.emptyList();
        List<?> mealsList = (List<?>) mealsObj;
        List<MealSummary> out = new ArrayList<>(mealsList.size());
        for (Object o : mealsList) {
            if (!(o instanceof Map)) continue;
            Map meal = (Map) o;
            String id = safeGet(meal, "idMeal");
            String name = safeGet(meal, "strMeal");
            String thumb = safeGet(meal, "strMealThumb");
            String category = safeGet(meal, "strCategory");
            String area = safeGet(meal, "strArea");
            out.add(new MealSummary(id, name, thumb, category, area));
        }
        return out;
    }

    public List<MealSummary> searchMealsSummary(String q) {
        Map raw = searchMeals(q).block();
        return mapToSummaries(raw);
    }

    public List<MealSummary> mealsByCategorySummary(String category) {
        Map raw = mealsByCategory(category).block();
        return mapToSummaries(raw);
    }
}

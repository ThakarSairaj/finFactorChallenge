const API_BASE = "http://localhost:8080/api";

window.onload = function() {
  loadCategories();
};

function unwrapMealsResponse(data) {
  if (!data) return [];
  if (Array.isArray(data)) return data;
  if (data.meals === null) return [];
  if (Array.isArray(data.meals)) return data.meals;
  return [];
}

function loadCategories() {
  fetch(`${API_BASE}/categories`)
    .then(res => res.json())
    .then(data => {
      const raw = unwrapMealsResponse(data);
      const container = document.getElementById("categories");
      container.innerHTML = "";
      raw.forEach(item => {
        const cat = (typeof item === "string") ? item : (item.strCategory || item);
        const div = document.createElement("div");
        div.className = "category-item";
        div.innerText = cat;
        div.onclick = () => loadMealsByCategory(encodeURIComponent(cat));
        container.appendChild(div);
      });
    })
    .catch(err => {
      console.error("Failed to load categories:", err);
      document.getElementById("categories").innerText = "Failed to load categories (see console)";
    });
}

function loadMealsByCategory(category) {
  fetch(`${API_BASE}/categories/${category}/meals-simple`)
    .then(res => res.json())
    .then(data => {
      const list = unwrapMealsResponse(data);
      const normalized = list.map(m => {
        if (!m) return null;
        return {
          id: m.id || m.idMeal || m.ID || m.idMeal,
          name: m.name || m.strMeal,
          thumbnail: m.thumbnail || m.strMealThumb,
          category: m.category || m.strCategory || "",
          area: m.area || m.strArea || ""
        };
      }).filter(Boolean);
      renderMeals(normalized);
    })
    .catch(err => {
      console.error("Failed to load meals by category:", err);
      document.getElementById("meals").innerText = "Failed to load meals (see console)";
    });
}

function searchMeals() {
  const query = document.getElementById("searchInput").value.trim();
  if (!query) return;
  fetch(`${API_BASE}/meals/search-simple?q=${encodeURIComponent(query)}`)
    .then(res => res.json())
    .then(data => {
      const list = unwrapMealsResponse(data);
      const normalized = list.map(m => ({
        id: m.id || m.idMeal,
        name: m.name || m.strMeal,
        thumbnail: m.thumbnail || m.strMealThumb,
        category: m.category || m.strCategory,
        area: m.area || m.strArea
      }));
      renderMeals(normalized);
    })
    .catch(err => {
      console.error("Search failed:", err);
      document.getElementById("meals").innerText = "Search failed (see console)";
    });
}

function renderMeals(meals) {
  const container = document.getElementById("meals");
  container.innerHTML = "";
  if (!meals || meals.length === 0) {
    container.innerHTML = "<i>No meals found</i>";
    document.getElementById("mealDetails").innerHTML = "";
    return;
  }

  meals.forEach(meal => {
    const div = document.createElement("div");
    div.className = "meal-item";
    div.innerHTML = `
      <img src="${meal.thumbnail || ''}" alt="${meal.name || ''}">
      <h3>${meal.name || 'Unknown'}</h3>
      <small>${meal.category || ''} ${meal.area ? '• ' + meal.area : ''}</small>
    `;
    div.onclick = () => loadMealDetails(meal.id);
    container.appendChild(div);
  });

  document.getElementById("mealDetails").innerHTML = "";
}


function loadMealDetails(id) {
  fetch(`${API_BASE}/meals/${id}`)
    .then(res => res.json())
    .then(data => {
      const arr = unwrapMealsResponse(data);
      const meal = arr[0] || data.meal || null;
      if (!meal) {
        document.getElementById("mealDetails").innerHTML = "<i>Meal details not found</i>";
        return;
      }

      let ingredientsHtml = "";
      for (let i = 1; i <= 20; i++) {
        const ing = meal[`strIngredient${i}`];
        const meas = meal[`strMeasure${i}`] || "";
        if (ing && ing.trim()) ingredientsHtml += `<li>${ing} — ${meas}</li>`;
      }

      const ytEmbed = meal.strYoutube ? `<h3>Video</h3>
        <iframe width="560" height="315" src="${meal.strYoutube.replace("watch?v=","embed/")}" frameborder="0" allowfullscreen></iframe>` : "";

      document.getElementById("mealDetails").innerHTML = `
        <h2>${meal.strMeal || meal.name}</h2>
        <img src="${meal.strMealThumb || meal.thumbnail || ''}">
        <h3>Instructions</h3>
        <p>${meal.strInstructions || ''}</p>
        <h3>Ingredients</h3>
        <ul>${ingredientsHtml}</ul>
        ${ytEmbed}
      `;
    })
    .catch(err => {
      console.error("Failed to load meal detail:", err);
      document.getElementById("mealDetails").innerText = "Failed to load meal detail (see console)";
    });
}

package com.hamshika.foodcraft;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etBudget, etIngredients;
    Spinner spPreference;
    Button btnSuggest;

    // Meal model
    class Meal {
        String name;
        int cost;
        String type; // Veg / Non-Veg
        String[] ingredients;

        Meal(String name, int cost, String type, String[] ingredients) {
            this.name = name;
            this.cost = cost;
            this.type = type;
            this.ingredients = ingredients;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link UI elements
        etBudget = findViewById(R.id.etBudget);
        etIngredients = findViewById(R.id.etIngredients);
        spPreference = findViewById(R.id.spPreference);
        btnSuggest = findViewById(R.id.btnSuggest);

        // Spinner setup
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.food_preference,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPreference.setAdapter(adapter);

        // Meal data
        Meal[] meals = new Meal[]{
                new Meal("Veg Fried Rice", 50, "Veg",
                        new String[]{"rice", "onion", "vegetables"}),

                new Meal("Egg Fried Rice", 70, "Non-Veg",
                        new String[]{"rice", "egg", "onion"}),

                new Meal("Potato Curry", 40, "Veg",
                        new String[]{"potato", "onion", "spices"}),

                new Meal("Omelette", 30, "Non-Veg",
                        new String[]{"egg", "onion"})
        };

        // Button click logic
        btnSuggest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String budgetText = etBudget.getText().toString().trim();
                String ingredientsText = etIngredients.getText().toString().trim();
                String preference = spPreference.getSelectedItem().toString();

                if (budgetText.isEmpty() || ingredientsText.isEmpty()) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Missing Input")
                            .setMessage("Please enter budget and ingredients")
                            .setPositiveButton("OK", null)
                            .show();
                    return;
                }

                int budget = Integer.parseInt(budgetText);
                String[] userIngredients = ingredientsText.toLowerCase().split(",");

                Meal bestMeal = null;
                int bestMatch = 0;
                String matchedItems="";

                for (Meal meal : meals) {

                    if (!meal.type.equalsIgnoreCase(preference)) continue;
                    if (meal.cost > budget) continue;

                    int matchCount = 0;
                    for (String ing : meal.ingredients) {
                        for (String userIng : userIngredients) {
                            if (ing.equals(userIng.trim())) {
                                matchCount++;
                                if (!matchedItems.contains(ing)) {
                                    if (matchedItems.isEmpty()) {
                                        matchedItems = ing;
                                    } else {
                                        matchedItems += ", " + ing;
                                    }
                                }
                            }

                        }
                    }

                    if (matchCount > bestMatch) {
                        bestMatch = matchCount;
                        bestMeal = meal;
                    }
                }

                if (bestMeal == null) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("No Match Found")
                            .setMessage("Ingredients insufficient.\nTry adding rice or onion.")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Meal Suggestion")
                            .setMessage(
                                    "Meal: " + bestMeal.name +
                                            "\nCost: ₹" + bestMeal.cost +
                                            "\nMatched: " + matchedItems
                            )

                            .setPositiveButton("OK", null)
                            .show();
                }
            }
        });
    }
}

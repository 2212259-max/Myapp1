package com.example.okok;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * ComparisonActivity - Shows how gravity affects objects on different planets
 * Displays 4 panels: Earth, Moon, Mars, Space (Zero G)
 */
public class ComparisonActivity extends AppCompatActivity {

    private MiniSimulatorView earthView, moonView, marsView, spaceView;
    private Button btnDrop, btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_comparison);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.comparison_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        earthView = findViewById(R.id.earth_simulator);
        moonView = findViewById(R.id.moon_simulator);
        marsView = findViewById(R.id.mars_simulator);
        spaceView = findViewById(R.id.space_simulator);
        btnDrop = findViewById(R.id.btn_drop);
        btnReset = findViewById(R.id.btn_reset);

        // Set planet properties (gravity scaled for visual effect)
        // Earth = 9.8 -> 0.5 (reference)
        // Moon = 1.6 -> 0.08 (1.6/9.8 * 0.5)
        // Mars = 3.7 -> 0.19 (3.7/9.8 * 0.5)
        // Space = 0 -> 0
        earthView.setPlanet("Earth", 0.5f, "9.8 m/s²", 0xFF4CAF50);
        moonView.setPlanet("Moon", 0.08f, "1.6 m/s²", 0xFF9E9E9E);
        marsView.setPlanet("Mars", 0.19f, "3.7 m/s²", 0xFFE64A19);
        spaceView.setPlanet("Space", 0.0f, "0 m/s²", 0xFF1A1A2E);

        // Drop button - drops objects in all 4 panels simultaneously
        btnDrop.setOnClickListener(v -> {
            earthView.dropObjects();
            moonView.dropObjects();
            marsView.dropObjects();
            spaceView.dropObjects();
        });

        // Reset button
        btnReset.setOnClickListener(v -> {
            earthView.reset();
            moonView.reset();
            marsView.reset();
            spaceView.reset();
        });
    }
}

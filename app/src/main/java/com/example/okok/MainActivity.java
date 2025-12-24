package com.example.okok;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * MainActivity - Main dashboard with navigation to all features
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup navigation buttons
        Button btnSimulator = findViewById(R.id.btn_simulator);
        Button btnComparison = findViewById(R.id.btn_comparison);
        Button btnLearn = findViewById(R.id.btn_learn);
        Button btnQuiz = findViewById(R.id.btn_quiz);

        btnSimulator.setOnClickListener(v -> {
            startActivity(new Intent(this, SimulatorActivity.class));
        });

        btnComparison.setOnClickListener(v -> {
            startActivity(new Intent(this, ComparisonActivity.class));
        });

        btnLearn.setOnClickListener(v -> {
            startActivity(new Intent(this, LearnActivity.class));
        });

        btnQuiz.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
        });
    }
}
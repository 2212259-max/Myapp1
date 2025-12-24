package com.example.okok;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * QuizActivity - Interactive quiz about gravity concepts
 * Features multiple choice questions with score tracking
 */
public class QuizActivity extends AppCompatActivity {

    private TextView questionText, scoreText, resultText;
    private RadioGroup optionsGroup;
    private RadioButton option1, option2, option3, option4;
    private Button btnNext, btnRestart;
    private CardView questionCard, resultCard;

    private int currentQuestion = 0;
    private int score = 0;
    private int selectedAnswer = -1;

    // Quiz questions database
    private final String[][] questions = {
        {
            "What is gravity?",
            "A force that pushes objects up",
            "A force that pulls objects towards each other",
            "A type of radiation",
            "A form of light",
            "2" // Correct answer index (1-based)
        },
        {
            "Which planet has the strongest gravity?",
            "Earth",
            "Mars",
            "Jupiter",
            "Moon",
            "3"
        },
        {
            "What happens to objects in zero gravity?",
            "They fall very fast",
            "They become heavier",
            "They float and don't fall",
            "They disappear",
            "3"
        },
        {
            "On which celestial body would you weigh the least?",
            "Earth",
            "Moon",
            "Mars",
            "Sun",
            "2"
        },
        {
            "What is Earth's gravitational acceleration?",
            "5.5 m/s²",
            "9.8 m/s²",
            "15.2 m/s²",
            "1.6 m/s²",
            "2"
        },
        {
            "Who discovered the law of gravity?",
            "Albert Einstein",
            "Galileo Galilei",
            "Isaac Newton",
            "Stephen Hawking",
            "3"
        },
        {
            "What would happen if Earth had no gravity?",
            "We would all fly away into space",
            "Nothing would change",
            "We would become heavier",
            "Day and night would stop",
            "1"
        },
        {
            "Why do astronauts float in the ISS?",
            "There is no gravity in space",
            "They are in continuous free fall",
            "They have special suits",
            "The ISS creates anti-gravity",
            "2"
        },
        {
            "How does gravity affect time?",
            "It doesn't affect time at all",
            "Stronger gravity makes time go faster",
            "Stronger gravity makes time go slower",
            "Gravity stops time completely",
            "3"
        },
        {
            "What keeps the Moon orbiting Earth?",
            "Magnetic force",
            "Air pressure",
            "Earth's gravity",
            "The Sun's light",
            "3"
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.quiz_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        questionText = findViewById(R.id.question_text);
        scoreText = findViewById(R.id.score_text);
        resultText = findViewById(R.id.result_text);
        optionsGroup = findViewById(R.id.options_group);
        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);
        btnNext = findViewById(R.id.btn_next);
        btnRestart = findViewById(R.id.btn_restart);
        questionCard = findViewById(R.id.question_card);
        resultCard = findViewById(R.id.result_card);

        // Option selection listener
        optionsGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.option1) selectedAnswer = 1;
            else if (checkedId == R.id.option2) selectedAnswer = 2;
            else if (checkedId == R.id.option3) selectedAnswer = 3;
            else if (checkedId == R.id.option4) selectedAnswer = 4;
        });

        // Next button
        btnNext.setOnClickListener(v -> {
            if (selectedAnswer == -1) {
                Toast.makeText(this, "Please select an answer!", Toast.LENGTH_SHORT).show();
                return;
            }
            
            checkAnswer();
            
            if (currentQuestion < questions.length - 1) {
                currentQuestion++;
                loadQuestion();
            } else {
                showResults();
            }
        });

        // Restart button
        btnRestart.setOnClickListener(v -> {
            currentQuestion = 0;
            score = 0;
            selectedAnswer = -1;
            questionCard.setVisibility(View.VISIBLE);
            resultCard.setVisibility(View.GONE);
            loadQuestion();
        });

        // Load first question
        loadQuestion();
    }

    private void loadQuestion() {
        selectedAnswer = -1;
        optionsGroup.clearCheck();
        
        String[] q = questions[currentQuestion];
        questionText.setText(q[0]);
        option1.setText(q[1]);
        option2.setText(q[2]);
        option3.setText(q[3]);
        option4.setText(q[4]);
        
        updateScore();
    }

    private void checkAnswer() {
        int correctAnswer = Integer.parseInt(questions[currentQuestion][5]);
        if (selectedAnswer == correctAnswer) {
            score++;
            Toast.makeText(this, "Correct! ✓", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Wrong! The answer was: " + 
                questions[currentQuestion][correctAnswer], Toast.LENGTH_SHORT).show();
        }
    }

    private void updateScore() {
        scoreText.setText(String.format("Question %d/%d | Score: %d", 
            currentQuestion + 1, questions.length, score));
    }

    private void showResults() {
        questionCard.setVisibility(View.GONE);
        resultCard.setVisibility(View.VISIBLE);
        
        String message;
        if (score >= 8) {
            message = "🌟 Excellent! You're a gravity expert!\n\nScore: " + score + "/" + questions.length;
        } else if (score >= 6) {
            message = "👍 Great job! You know your gravity!\n\nScore: " + score + "/" + questions.length;
        } else if (score >= 4) {
            message = "📚 Good effort! Keep learning!\n\nScore: " + score + "/" + questions.length;
        } else {
            message = "🚀 Don't give up! Try again!\n\nScore: " + score + "/" + questions.length;
        }
        
        resultText.setText(message);
    }
}

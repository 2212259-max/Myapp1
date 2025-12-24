package com.example.okok;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity - Shows app logo for 2 seconds then goes to main screen
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Animate the title
        TextView titleText = findViewById(R.id.splash_title);
        TextView subtitleText = findViewById(R.id.splash_subtitle);
        
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1000);
        fadeIn.setFillAfter(true);
        
        titleText.startAnimation(fadeIn);
        
        AlphaAnimation fadeInDelayed = new AlphaAnimation(0.0f, 1.0f);
        fadeInDelayed.setDuration(1000);
        fadeInDelayed.setStartOffset(500);
        fadeInDelayed.setFillAfter(true);
        
        subtitleText.startAnimation(fadeInDelayed);

        // Go to main activity after 2.5 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2500);
    }
}

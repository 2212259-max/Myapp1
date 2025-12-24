package com.example.okok;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * SimulatorActivity - Main gravity simulation screen
 * Features: Add objects by tapping, adjust gravity, sensor mode, pause/clear
 */
public class SimulatorActivity extends AppCompatActivity implements SensorEventListener {

    private SimulatorView simulatorView;
    private SeekBar gravitySlider;
    private TextView gravityLabel;
    private Switch sensorSwitch;
    private Button btnPause, btnClear;
    
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private boolean sensorMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_simulator);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.simulator_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        simulatorView = findViewById(R.id.simulator_view);
        gravitySlider = findViewById(R.id.gravity_slider);
        gravityLabel = findViewById(R.id.gravity_value_label);
        sensorSwitch = findViewById(R.id.sensor_switch);
        btnPause = findViewById(R.id.btn_pause);
        btnClear = findViewById(R.id.btn_clear);

        // Setup sensor
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        // Gravity slider (0 to 100, maps to 0g to 2g)
        gravitySlider.setMax(100);
        gravitySlider.setProgress(25); // Start at ~0.5g (Earth-like in simulation)
        updateGravityLabel(25);
        
        gravitySlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!sensorMode) {
                    float gravity = progress * 0.02f; // 0 to 2
                    simulatorView.setGravityY(gravity);
                    updateGravityLabel(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Sensor mode toggle
        sensorSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sensorMode = isChecked;
            simulatorView.setSensorMode(isChecked);
            gravitySlider.setEnabled(!isChecked);
            
            if (isChecked) {
                gravityLabel.setText("Tilt phone to control!");
            } else {
                updateGravityLabel(gravitySlider.getProgress());
            }
        });

        // Pause button
        btnPause.setOnClickListener(v -> {
            simulatorView.togglePause();
            btnPause.setText(simulatorView.isPaused() ? 
                getString(R.string.btn_resume) : getString(R.string.btn_pause));
        });

        // Clear button
        btnClear.setOnClickListener(v -> {
            simulatorView.clearObjects();
        });
    }
    
    private void updateGravityLabel(int progress) {
        float gravity = progress * 0.02f;
        String gForce;
        if (progress == 0) {
            gForce = "Zero Gravity! 🚀";
        } else if (progress < 20) {
            gForce = String.format("%.2fG (Low - Moon-like)", gravity);
        } else if (progress < 60) {
            gForce = String.format("%.2fG (Earth-like)", gravity);
        } else {
            gForce = String.format("%.2fG (High - Jupiter-like)", gravity);
        }
        gravityLabel.setText(gForce);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorMode && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (sensorMode && event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            // Get accelerometer values
            float x = event.values[0]; // Left/right tilt
            float y = event.values[1]; // Forward/back tilt
            
            // Invert and scale for simulation
            // Phone flat: gravity pulls down
            // Tilt left: gravity pulls left
            simulatorView.setGravity(-x * 0.1f, y * 0.1f);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for this simulation
    }
}

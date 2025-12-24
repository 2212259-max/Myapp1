package com.example.okok;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * SimulatorView - Custom SurfaceView for gravity simulation
 * Handles rendering, physics updates, and touch input
 */
public class SimulatorView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    
    private Thread gameThread;
    private boolean isRunning = false;
    private boolean isPaused = false;
    
    private List<GravityObject> objects = new ArrayList<>();
    private List<Star> backgroundStars = new ArrayList<>();
    
    private float gravityX = 0;
    private float gravityY = 0.5f; // Default Earth-like gravity
    
    private Paint paint;
    private Random random = new Random();
    
    // Sensor mode
    private boolean sensorMode = false;
    
    public SimulatorView(Context context) {
        super(context);
        init();
    }
    
    public SimulatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public SimulatorView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        getHolder().addCallback(this);
        paint = new Paint();
        paint.setAntiAlias(true);
        setFocusable(true);
    }
    
    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        // Create background stars
        createBackgroundStars();
        
        isRunning = true;
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // Recreate stars when surface size changes
        createBackgroundStars();
    }
    
    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isRunning = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    private void createBackgroundStars() {
        backgroundStars.clear();
        int width = getWidth();
        int height = getHeight();
        if (width > 0 && height > 0) {
            for (int i = 0; i < 100; i++) {
                backgroundStars.add(new Star(
                    random.nextFloat() * width,
                    random.nextFloat() * height,
                    1 + random.nextFloat() * 2,
                    random.nextInt(200) + 55
                ));
            }
        }
    }
    
    @Override
    public void run() {
        while (isRunning) {
            if (!isPaused) {
                update();
            }
            draw();
            
            // Cap at ~60 FPS
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void update() {
        int width = getWidth();
        int height = getHeight();
        
        for (GravityObject obj : objects) {
            obj.update(gravityX, gravityY);
            obj.checkBounds(width, height);
        }
        
        // Twinkle background stars
        for (Star star : backgroundStars) {
            star.twinkle();
        }
    }
    
    private void draw() {
        Canvas canvas = null;
        try {
            canvas = getHolder().lockCanvas();
            if (canvas != null) {
                synchronized (getHolder()) {
                    drawCanvas(canvas);
                }
            }
        } finally {
            if (canvas != null) {
                getHolder().unlockCanvasAndPost(canvas);
            }
        }
    }
    
    private void drawCanvas(Canvas canvas) {
        // Draw space background
        canvas.drawColor(0xFF0D1B2A);
        
        // Draw background stars
        for (Star star : backgroundStars) {
            paint.setColor(Color.argb(star.alpha, 255, 255, 255));
            canvas.drawCircle(star.x, star.y, star.size, paint);
        }
        
        // Draw gravity direction indicator
        drawGravityIndicator(canvas);
        
        // Draw all objects
        for (GravityObject obj : objects) {
            obj.draw(canvas, paint);
        }
        
        // Draw object count
        paint.setColor(Color.WHITE);
        paint.setTextSize(36);
        canvas.drawText("Objects: " + objects.size(), 20, 50, paint);
        
        if (isPaused) {
            paint.setTextSize(80);
            paint.setColor(0xAAFFFFFF);
            String pauseText = "PAUSED";
            float textWidth = paint.measureText(pauseText);
            canvas.drawText(pauseText, (getWidth() - textWidth) / 2, getHeight() / 2f, paint);
        }
    }
    
    private void drawGravityIndicator(Canvas canvas) {
        float centerX = getWidth() - 80;
        float centerY = 80;
        float indicatorLength = 50;
        
        // Draw circle
        paint.setColor(0x44FFFFFF);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        canvas.drawCircle(centerX, centerY, indicatorLength, paint);
        
        // Draw gravity direction arrow
        float magnitude = (float) Math.sqrt(gravityX * gravityX + gravityY * gravityY);
        if (magnitude > 0.01f) {
            float arrowX = centerX + (gravityX / magnitude) * indicatorLength * 0.8f;
            float arrowY = centerY + (gravityY / magnitude) * indicatorLength * 0.8f;
            
            paint.setColor(0xFF64B5F6);
            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeWidth(4);
            canvas.drawLine(centerX, centerY, arrowX, arrowY, paint);
            canvas.drawCircle(arrowX, arrowY, 8, paint);
        }
        
        paint.setStyle(Paint.Style.FILL);
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            // Add new object at touch position
            if (objects.size() < 50) { // Limit to 50 objects for performance
                objects.add(new GravityObject(event.getX(), event.getY()));
            }
            return true;
        }
        return super.onTouchEvent(event);
    }
    
    // Public methods to control simulation
    
    public void setGravity(float x, float y) {
        this.gravityX = x;
        this.gravityY = y;
    }
    
    public void setGravityY(float y) {
        this.gravityY = y;
    }
    
    public void setSensorMode(boolean enabled) {
        this.sensorMode = enabled;
    }
    
    public boolean isSensorMode() {
        return sensorMode;
    }
    
    public void clearObjects() {
        objects.clear();
    }
    
    public void togglePause() {
        isPaused = !isPaused;
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public void pause() {
        isPaused = true;
    }
    
    public void resume() {
        isPaused = false;
    }
    
    public int getObjectCount() {
        return objects.size();
    }
    
    // Inner class for background stars
    private static class Star {
        float x, y, size;
        int alpha;
        int direction = 1;
        
        Star(float x, float y, float size, int alpha) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.alpha = alpha;
        }
        
        void twinkle() {
            alpha += direction * 2;
            if (alpha > 255) {
                alpha = 255;
                direction = -1;
            } else if (alpha < 50) {
                alpha = 50;
                direction = 1;
            }
        }
    }
}

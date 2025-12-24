package com.example.okok;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.ArrayList;
import java.util.List;

/**
 * MiniSimulatorView - Smaller version of simulator for comparison screen
 * Shows objects falling with a specific gravity value
 */
public class MiniSimulatorView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    
    private Thread gameThread;
    private boolean isRunning = false;
    private List<MiniObject> objects = new ArrayList<>();
    
    private float gravity = 0.5f;
    private String planetName = "Earth";
    private String gravityText = "9.8 m/s²";
    private int planetColor = 0xFF4CAF50;
    
    private Paint paint;
    private boolean objectsDropped = false;
    
    public MiniSimulatorView(Context context) {
        super(context);
        init();
    }
    
    public MiniSimulatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public MiniSimulatorView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        getHolder().addCallback(this);
        paint = new Paint();
        paint.setAntiAlias(true);
        setFocusable(false);
    }
    
    public void setPlanet(String name, float gravityValue, String gravityDisplay, int color) {
        this.planetName = name;
        this.gravity = gravityValue;
        this.gravityText = gravityDisplay;
        this.planetColor = color;
    }
    
    public void dropObjects() {
        objects.clear();
        int width = getWidth();
        
        // Add 3 balls at the top
        if (width > 0) {
            objects.add(new MiniObject(width * 0.25f, 100, 25, 0xFF64B5F6));
            objects.add(new MiniObject(width * 0.5f, 100, 30, 0xFFFF9800));
            objects.add(new MiniObject(width * 0.75f, 100, 20, 0xFFE91E63));
        }
        objectsDropped = true;
    }
    
    public void reset() {
        objects.clear();
        objectsDropped = false;
    }
    
    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        isRunning = true;
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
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
    
    @Override
    public void run() {
        while (isRunning) {
            update();
            draw();
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void update() {
        int height = getHeight();
        for (MiniObject obj : objects) {
            obj.vy += gravity;
            obj.y += obj.vy;
            
            // Bounce off bottom
            if (obj.y + obj.radius > height - 60) { // Leave space for label
                obj.y = height - 60 - obj.radius;
                obj.vy = -obj.vy * 0.6f;
                
                // Stop if very slow
                if (Math.abs(obj.vy) < 1) {
                    obj.vy = 0;
                }
            }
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
        // Background
        canvas.drawColor(0xFF1B263B);
        
        // Draw border
        paint.setColor(planetColor);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4);
        canvas.drawRect(2, 2, getWidth() - 2, getHeight() - 2, paint);
        paint.setStyle(Paint.Style.FILL);
        
        // Draw planet name at top
        paint.setColor(planetColor);
        paint.setTextSize(32);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(planetName, getWidth() / 2f, 40, paint);
        
        // Draw gravity value
        paint.setColor(0xFFB0BEC5);
        paint.setTextSize(24);
        canvas.drawText(gravityText, getWidth() / 2f, 70, paint);
        
        // Draw objects
        for (MiniObject obj : objects) {
            paint.setColor(obj.color);
            canvas.drawCircle(obj.x, obj.y, obj.radius, paint);
        }
        
        // Draw ground line
        paint.setColor(0xFF415A77);
        canvas.drawRect(0, getHeight() - 60, getWidth(), getHeight(), paint);
        
        paint.setTextAlign(Paint.Align.LEFT);
    }
    
    // Simple object class for comparison
    private static class MiniObject {
        float x, y, vy, radius;
        int color;
        
        MiniObject(float x, float y, float radius, int color) {
            this.x = x;
            this.y = y;
            this.vy = 0;
            this.radius = radius;
            this.color = color;
        }
    }
}

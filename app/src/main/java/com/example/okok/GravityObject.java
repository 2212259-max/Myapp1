package com.example.okok;

import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Random;

/**
 * GravityObject - Represents a single object in the gravity simulation
 * Each object has position, velocity, size, color and can be updated per frame
 */
public class GravityObject {
    public float x, y;           // Current position
    public float vx, vy;         // Velocity (speed and direction)
    public float radius;         // Size of the object
    public int color;            // Color of the object
    public int type;             // 0=ball, 1=star, 2=rocket
    
    private static final Random random = new Random();
    private static final int[] COLORS = {
        0xFF64B5F6, // Blue
        0xFF9C27B0, // Purple
        0xFF00BCD4, // Cyan
        0xFFFF9800, // Orange
        0xFFE91E63, // Pink
        0xFF4CAF50, // Green
        0xFFFFEB3B  // Yellow
    };
    
    public GravityObject(float x, float y) {
        this.x = x;
        this.y = y;
        this.vx = (random.nextFloat() - 0.5f) * 4; // Random initial velocity
        this.vy = (random.nextFloat() - 0.5f) * 4;
        this.radius = 20 + random.nextFloat() * 30; // Random size 20-50
        this.color = COLORS[random.nextInt(COLORS.length)];
        this.type = random.nextInt(3);
    }
    
    /**
     * Update position based on gravity
     * @param gravityX Horizontal gravity component
     * @param gravityY Vertical gravity component
     */
    public void update(float gravityX, float gravityY) {
        // Apply gravity to velocity
        vx += gravityX * 0.5f;
        vy += gravityY * 0.5f;
        
        // Apply velocity to position
        x += vx;
        y += vy;
        
        // Add some air resistance / drag
        vx *= 0.995f;
        vy *= 0.995f;
    }
    
    /**
     * Check and handle boundary collisions
     */
    public void checkBounds(int width, int height) {
        // Bounce off left/right walls
        if (x - radius < 0) {
            x = radius;
            vx = -vx * 0.7f; // Bounce with energy loss
        }
        if (x + radius > width) {
            x = width - radius;
            vx = -vx * 0.7f;
        }
        
        // Bounce off top/bottom walls
        if (y - radius < 0) {
            y = radius;
            vy = -vy * 0.7f;
        }
        if (y + radius > height) {
            y = height - radius;
            vy = -vy * 0.7f;
        }
    }
    
    /**
     * Draw this object on canvas
     */
    public void draw(Canvas canvas, Paint paint) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        
        switch (type) {
            case 0: // Ball
                canvas.drawCircle(x, y, radius, paint);
                // Add highlight
                paint.setColor(0x44FFFFFF);
                canvas.drawCircle(x - radius * 0.3f, y - radius * 0.3f, radius * 0.3f, paint);
                break;
                
            case 1: // Star
                drawStar(canvas, paint);
                break;
                
            case 2: // Rocket (triangle)
                drawRocket(canvas, paint);
                break;
        }
    }
    
    private void drawStar(Canvas canvas, Paint paint) {
        paint.setColor(color);
        float[] points = new float[20];
        for (int i = 0; i < 5; i++) {
            float angle = (float) (Math.PI * 2 * i / 5 - Math.PI / 2);
            float outerAngle = angle;
            float innerAngle = (float) (angle + Math.PI / 5);
            
            points[i * 4] = x + (float) Math.cos(outerAngle) * radius;
            points[i * 4 + 1] = y + (float) Math.sin(outerAngle) * radius;
            points[i * 4 + 2] = x + (float) Math.cos(innerAngle) * radius * 0.5f;
            points[i * 4 + 3] = y + (float) Math.sin(innerAngle) * radius * 0.5f;
        }
        
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(points[0], points[1]);
        for (int i = 0; i < 5; i++) {
            path.lineTo(points[i * 4 + 2], points[i * 4 + 3]);
            path.lineTo(points[((i + 1) % 5) * 4], points[((i + 1) % 5) * 4 + 1]);
        }
        path.close();
        canvas.drawPath(path, paint);
    }
    
    private void drawRocket(Canvas canvas, Paint paint) {
        paint.setColor(color);
        android.graphics.Path path = new android.graphics.Path();
        
        // Simple rocket shape (triangle pointing up based on velocity)
        float angle = (float) Math.atan2(vy, vx) + (float) Math.PI / 2;
        
        float tipX = x + (float) Math.cos(angle - Math.PI / 2) * radius;
        float tipY = y + (float) Math.sin(angle - Math.PI / 2) * radius;
        
        float leftX = x + (float) Math.cos(angle + Math.PI * 2 / 3 - Math.PI / 2) * radius * 0.7f;
        float leftY = y + (float) Math.sin(angle + Math.PI * 2 / 3 - Math.PI / 2) * radius * 0.7f;
        
        float rightX = x + (float) Math.cos(angle + Math.PI * 4 / 3 - Math.PI / 2) * radius * 0.7f;
        float rightY = y + (float) Math.sin(angle + Math.PI * 4 / 3 - Math.PI / 2) * radius * 0.7f;
        
        path.moveTo(tipX, tipY);
        path.lineTo(leftX, leftY);
        path.lineTo(rightX, rightY);
        path.close();
        
        canvas.drawPath(path, paint);
    }
}

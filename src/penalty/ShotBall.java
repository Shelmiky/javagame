package penalty;

import java.awt.Rectangle;

public class ShotBall implements GameConfig {
    private double x = BALL_START_X;
    private double y = BALL_START_Y;
    private double dx;
    private double dy;
    private boolean flying;

    public void reset() {
        x = BALL_START_X;
        y = BALL_START_Y;
        dx = 0;
        dy = 0;
        flying = false;
    }

    public void shoot(int targetX) {
        if (flying) {
            return;
        }

        double centerX = x + BALL_SIZE / 2.0;
        double centerY = y + BALL_SIZE / 2.0;
        double targetY = GOAL_Y + GOAL_HEIGHT / 2.0;
        double vectorX = targetX - centerX;
        double vectorY = targetY - centerY;
        double length = Math.sqrt(vectorX * vectorX + vectorY * vectorY);

        dx = vectorX / length * SHOT_SPEED;
        dy = vectorY / length * SHOT_SPEED;
        flying = true;
    }

    public void move() {
        if (!flying) {
            return;
        }
        x += dx;
        y += dy;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), BALL_SIZE, BALL_SIZE);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isFlying() {
        return flying;
    }
}

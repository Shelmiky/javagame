package penalty;

import java.awt.Rectangle;
import java.util.Random;

public class Goalkeeper implements GameConfig {
    private final Random random = new Random();
    private double x = GOAL_X + GOAL_WIDTH / 2.0 - KEEPER_WIDTH / 2.0;
    private double targetX = x;

    public void reset() {
        x = GOAL_X + GOAL_WIDTH / 2.0 - KEEPER_WIDTH / 2.0;
        targetX = x;
    }

    public void chooseDive(int aimX) {
        int mistake = random.nextInt(191) - 95;
        if (random.nextInt(100) < 22) {
            mistake += random.nextBoolean() ? 95 : -95;
        }
        targetX = aimX - KEEPER_WIDTH / 2.0 + mistake;
        keepTargetInsideGoal();
    }

    public void update() {
        if (Math.abs(x - targetX) <= KEEPER_SPEED) {
            x = targetX;
        } else if (x < targetX) {
            x += KEEPER_SPEED;
        } else {
            x -= KEEPER_SPEED;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), KEEPER_Y, KEEPER_WIDTH, KEEPER_HEIGHT);
    }

    public double getX() {
        return x;
    }

    private void keepTargetInsideGoal() {
        if (targetX < GOAL_X + 12) {
            targetX = GOAL_X + 12;
        }
        if (targetX > GOAL_X + GOAL_WIDTH - KEEPER_WIDTH - 12) {
            targetX = GOAL_X + GOAL_WIDTH - KEEPER_WIDTH - 12;
        }
    }
}

package penalty;

import java.util.Random;

public class GameEngine implements GameConfig {
    private final Random random = new Random();
    private final ShotBall ball = new ShotBall();
    private final Goalkeeper keeper = new Goalkeeper();

    private int aimX = WINDOW_WIDTH / 2;
    private int goals;
    private int saves;
    private int shots;
    private int resultPauseTicks;
    private boolean paused;
    private boolean gameOver;
    private String statusText = "Aim with mouse, shoot with click or Space.";

    public synchronized void newGame() {
        goals = 0;
        saves = 0;
        shots = 0;
        paused = false;
        gameOver = false;
        resultPauseTicks = 0;
        statusText = "Score at least 3 goals from 5 penalties.";
        ball.reset();
        keeper.reset();
    }

    public synchronized void update() {
        if (paused || gameOver) {
            return;
        }

        keeper.update();
        ball.move();

        if (ball.isFlying()) {
            checkShotResult();
        } else if (resultPauseTicks > 0) {
            resultPauseTicks--;
            if (resultPauseTicks == 0) {
                prepareNextShot();
            }
        }
    }

    public synchronized void setAimX(int mouseX) {
        if (mouseX < AIM_MIN_X) {
            aimX = AIM_MIN_X;
        } else if (mouseX > AIM_MAX_X) {
            aimX = AIM_MAX_X;
        } else {
            aimX = mouseX;
        }
    }

    public synchronized void moveAimLeft() {
        setAimX(aimX - 22);
    }

    public synchronized void moveAimRight() {
        setAimX(aimX + 22);
    }

    public synchronized void shoot() {
        if (gameOver) {
            newGame();
            return;
        }
        if (paused) {
            togglePause();
            return;
        }
        if (!ball.isFlying() && resultPauseTicks == 0) {
            keeper.chooseDive(aimX);
            ball.shoot(aimX);
            statusText = "Shot!";
        }
    }

    public synchronized void togglePause() {
        if (!gameOver) {
            paused = !paused;
            statusText = paused ? "Paused. Press P to continue." : "Choose a corner.";
        }
    }

    public synchronized ShotBall getBall() {
        return ball;
    }

    public synchronized Goalkeeper getKeeper() {
        return keeper;
    }

    public synchronized int getAimX() {
        return aimX;
    }

    public synchronized int getGoals() {
        return goals;
    }

    public synchronized int getSaves() {
        return saves;
    }

    public synchronized int getShots() {
        return shots;
    }

    public synchronized int getCurrentShotNumber() {
        if (shots >= TARGET_SHOTS) {
            return TARGET_SHOTS;
        }
        return shots + 1;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized boolean isGameOver() {
        return gameOver;
    }

    public synchronized String getStatusText() {
        return statusText;
    }

    private void checkShotResult() {
        boolean cornerShot = aimX <= GOAL_X + CORNER_SAFE_ZONE || aimX >= GOAL_X + GOAL_WIDTH - CORNER_SAFE_ZONE;
        if (ball.getBounds().intersects(keeper.getBounds())) {
            if (cornerShot && random.nextInt(100) < 42) {
                goals++;
                finishShot("Goal into the corner!");
                return;
            }
            saves++;
            finishShot("Saved by the keeper.");
            return;
        }

        if (ball.getY() <= GOAL_Y + GOAL_HEIGHT - BALL_SIZE) {
            if (ball.getX() + BALL_SIZE / 2.0 >= GOAL_X && ball.getX() + BALL_SIZE / 2.0 <= GOAL_X + GOAL_WIDTH) {
                goals++;
                finishShot("Goal!");
            } else {
                saves++;
                finishShot("Wide shot.");
            }
        }
    }

    private void finishShot(String message) {
        shots++;
        ball.reset();
        statusText = message;
        resultPauseTicks = 52;

        if (shots >= TARGET_SHOTS) {
            gameOver = true;
            statusText = goals >= 3
                    ? "Series won: " + goals + " goals. Press N or Space."
                    : "Series lost: " + goals + " goals. Press N or Space.";
        }
    }

    private void prepareNextShot() {
        keeper.reset();
        statusText = "Penalty " + (shots + 1) + " of " + TARGET_SHOTS + ". Pick a corner.";
    }
}

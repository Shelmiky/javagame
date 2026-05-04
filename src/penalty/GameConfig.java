package penalty;

import java.awt.Color;

public interface GameConfig {
    int WINDOW_WIDTH = 960;
    int WINDOW_HEIGHT = 620;
    int TICK_DELAY_MS = 16;

    int FIELD_TOP = 70;
    int FIELD_BOTTOM = 590;
    int GOAL_X = 250;
    int GOAL_Y = 82;
    int GOAL_WIDTH = 460;
    int GOAL_HEIGHT = 126;

    int KEEPER_WIDTH = 84;
    int KEEPER_HEIGHT = 32;
    int KEEPER_Y = GOAL_Y + GOAL_HEIGHT - 44;
    double KEEPER_SPEED = 4.8;

    int BALL_SIZE = 22;
    int BALL_START_X = WINDOW_WIDTH / 2 - BALL_SIZE / 2;
    int BALL_START_Y = 522;
    double SHOT_SPEED = 13.5;

    int AIM_MIN_X = GOAL_X + 32;
    int AIM_MAX_X = GOAL_X + GOAL_WIDTH - 32;
    int TARGET_SHOTS = 5;
    int CORNER_SAFE_ZONE = 78;

    Color SKY_TOP = new Color(33, 107, 167);
    Color SKY_BOTTOM = new Color(116, 188, 213);
    Color GRASS_DARK = new Color(31, 123, 65);
    Color GRASS_LIGHT = new Color(45, 153, 80);
    Color LINE_COLOR = new Color(242, 249, 239);
    Color BALL_COLOR = new Color(250, 246, 228);
    Color KEEPER_COLOR = new Color(238, 70, 82);
    Color TARGET_COLOR = new Color(255, 214, 77);
    Color TEXT_COLOR = new Color(250, 252, 255);
    Color DARK_TEXT_COLOR = new Color(24, 38, 48);
}

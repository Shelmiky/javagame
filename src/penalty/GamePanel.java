package penalty;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable, GameConfig {
    private static final long serialVersionUID = 1L;

    private final GameEngine engine = new GameEngine();
    private Thread gameThread;
    private boolean running;

    public GamePanel() {
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setFocusable(true);
        setBackground(GRASS_DARK);

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                engine.setAimX(event.getX());
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                engine.setAimX(event.getX());
            }

            @Override
            public void mousePressed(MouseEvent event) {
                engine.setAimX(event.getX());
                engine.shoot();
            }
        };
        addMouseMotionListener(mouseAdapter);
        addMouseListener(mouseAdapter);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                handleKey(event.getKeyCode());
            }
        });

        engine.newGame();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        startLoop();
    }

    @Override
    public void removeNotify() {
        stopLoop();
        super.removeNotify();
    }

    @Override
    public void run() {
        while (running) {
            engine.update();
            repaint();
            try {
                Thread.sleep(TICK_DELAY_MS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawScene(g);
            drawGoal(g);
            drawActors(g);
            drawHud(g);
        } finally {
            g.dispose();
        }
    }

    private void startLoop() {
        if (gameThread != null && gameThread.isAlive()) {
            return;
        }
        running = true;
        gameThread = new Thread(this, "Penalty shootout game loop");
        gameThread.start();
    }

    private void stopLoop() {
        running = false;
        if (gameThread != null) {
            gameThread.interrupt();
        }
    }

    private void handleKey(int keyCode) {
        if (keyCode == KeyEvent.VK_N) {
            engine.newGame();
        } else if (keyCode == KeyEvent.VK_P) {
            engine.togglePause();
        } else if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER) {
            engine.shoot();
        } else if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            engine.moveAimLeft();
        } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            engine.moveAimRight();
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            System.exit(0);
        }
        repaint();
    }

    private void drawScene(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, FIELD_TOP + 110, SKY_BOTTOM));
        g.fillRect(0, 0, WINDOW_WIDTH, FIELD_TOP + 130);

        g.setColor(new Color(31, 58, 78, 90));
        for (int i = 0; i < 7; i++) {
            int x = 70 + i * 135;
            g.fillRect(x, 34, 54, 92);
            g.fillRect(x + 14, 14, 26, 20);
        }

        g.setColor(GRASS_DARK);
        g.fillRect(0, FIELD_TOP + 115, WINDOW_WIDTH, WINDOW_HEIGHT - FIELD_TOP);

        for (int i = 0; i < 12; i++) {
            g.setColor(i % 2 == 0 ? GRASS_LIGHT : GRASS_DARK);
            int y = FIELD_TOP + 115 + i * 42;
            g.fillRect(0, y, WINDOW_WIDTH, 42);
        }

        g.setStroke(new BasicStroke(4f));
        g.setColor(new Color(255, 255, 255, 190));
        g.drawArc(300, 330, 360, 180, 0, 180);
        g.drawOval(WINDOW_WIDTH / 2 - 6, BALL_START_Y + 8, 12, 12);
        g.drawLine(120, FIELD_BOTTOM - 30, WINDOW_WIDTH - 120, FIELD_BOTTOM - 30);
    }

    private void drawGoal(Graphics2D g) {
        g.setColor(new Color(225, 237, 244));
        g.fillRect(GOAL_X - 12, GOAL_Y - 14, 18, GOAL_HEIGHT + 24);
        g.fillRect(GOAL_X + GOAL_WIDTH - 6, GOAL_Y - 14, 18, GOAL_HEIGHT + 24);
        g.fillRect(GOAL_X - 12, GOAL_Y - 14, GOAL_WIDTH + 24, 18);

        g.setColor(new Color(235, 245, 250, 92));
        g.setStroke(new BasicStroke(2f));
        for (int x = GOAL_X + 28; x < GOAL_X + GOAL_WIDTH; x += 34) {
            g.drawLine(x, GOAL_Y + 6, x, GOAL_Y + GOAL_HEIGHT + 6);
        }
        for (int y = GOAL_Y + 22; y < GOAL_Y + GOAL_HEIGHT + 8; y += 24) {
            g.drawLine(GOAL_X, y, GOAL_X + GOAL_WIDTH, y);
        }

        g.setStroke(new BasicStroke(3f));
        g.setColor(LINE_COLOR);
        g.drawRect(GOAL_X, GOAL_Y, GOAL_WIDTH, GOAL_HEIGHT);
    }

    private void drawActors(Graphics2D g) {
        int aimX;
        ShotBall ball;
        Goalkeeper keeper;
        synchronized (engine) {
            aimX = engine.getAimX();
            ball = engine.getBall();
            keeper = engine.getKeeper();
        }

        g.setStroke(new BasicStroke(3f));
        g.setColor(TARGET_COLOR);
        g.drawOval(aimX - 18, GOAL_Y + GOAL_HEIGHT / 2 - 18, 36, 36);
        g.drawLine(aimX - 25, GOAL_Y + GOAL_HEIGHT / 2, aimX + 25, GOAL_Y + GOAL_HEIGHT / 2);
        g.drawLine(aimX, GOAL_Y + GOAL_HEIGHT / 2 - 25, aimX, GOAL_Y + GOAL_HEIGHT / 2 + 25);

        int keeperX = (int) keeper.getX();
        g.setColor(new Color(88, 22, 32, 90));
        g.fillOval(keeperX - 8, KEEPER_Y + 22, KEEPER_WIDTH + 16, 18);
        g.setColor(KEEPER_COLOR);
        g.fillRoundRect(keeperX, KEEPER_Y, KEEPER_WIDTH, KEEPER_HEIGHT, 18, 18);
        g.setColor(new Color(255, 230, 191));
        g.fillOval(keeperX + KEEPER_WIDTH / 2 - 13, KEEPER_Y - 24, 26, 26);

        drawBall(g, (int) ball.getX(), (int) ball.getY());
    }

    private void drawBall(Graphics2D g, int x, int y) {
        g.setColor(new Color(30, 40, 32, 85));
        g.fillOval(x - 6, y + BALL_SIZE - 3, BALL_SIZE + 12, 10);
        g.setColor(BALL_COLOR);
        g.fillOval(x, y, BALL_SIZE, BALL_SIZE);
        g.setColor(new Color(35, 42, 48));
        g.setStroke(new BasicStroke(2f));
        g.drawArc(x + 4, y + 3, 12, 16, 45, 260);
        g.drawLine(x + 5, y + 11, x + 17, y + 11);
    }

    private void drawHud(Graphics2D g) {
        String status;
        int goals;
        int saves;
        int currentShot;
        boolean paused;
        boolean gameOver;
        synchronized (engine) {
            status = engine.getStatusText();
            goals = engine.getGoals();
            saves = engine.getSaves();
            currentShot = engine.getCurrentShotNumber();
            paused = engine.isPaused();
            gameOver = engine.isGameOver();
        }

        g.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.setColor(TEXT_COLOR);
        g.drawString("Penalty Shootout", 34, 42);

        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.drawString("Goals: " + goals + "   Saved/Missed: " + saves + "   Shot: " + currentShot + "/" + TARGET_SHOTS,
                608, 42);

        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        drawCentered(g, status, WINDOW_WIDTH / 2, 272, TEXT_COLOR);

        g.setFont(new Font("Segoe UI", Font.BOLD, 17));
        drawCentered(g, "Mouse or A/D to aim    Click/Space to shoot    P pause    N new game",
                WINDOW_WIDTH / 2, WINDOW_HEIGHT - 20, TEXT_COLOR);

        if (paused || gameOver) {
            drawOverlay(g, gameOver, status);
        }
    }

    private void drawOverlay(Graphics2D g, boolean gameOver, String status) {
        g.setColor(new Color(8, 22, 24, 155));
        g.fillRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
        g.setFont(new Font("Segoe UI", Font.BOLD, 42));
        drawCentered(g, gameOver ? "SERIES FINISHED" : "PAUSE", WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2 - 16, TEXT_COLOR);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 21));
        drawCentered(g, status, WINDOW_WIDTH / 2, WINDOW_HEIGHT / 2 + 26, TEXT_COLOR);
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int baselineY, Color color) {
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }
}

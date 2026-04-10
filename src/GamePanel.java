import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GamePanel extends JPanel implements ActionListener {
    public static final int PANEL_WIDTH = 800;
    public static final int PANEL_HEIGHT = 600;

    enum GameState {
        MENU, PLAYING, GAME_OVER
    }

    private GameState state = GameState.MENU;
    private Bird bird;
    private PipeManager pipeManager;
    private ScoreManager scoreManager;
    private Timer gameTimer;
    private long levitationEndTime;

    public GamePanel() {
        this.setFocusable(true);
        this.setBackground(new Color(135, 206, 235)); // Sky blue
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));

        bird = new Bird(100, PANEL_HEIGHT / 2);
        pipeManager = new PipeManager(PANEL_WIDTH, PANEL_HEIGHT);
        scoreManager = new ScoreManager();

        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleInput(e.getKeyCode());
            }
        });

        // ~60 FPS
        gameTimer = new Timer(16, this);
        gameTimer.start();
    }

    private void handleInput(int keyCode) {
        if (keyCode == KeyEvent.VK_SPACE) {
            if (state == GameState.MENU) {
                startGame();
            } else if (state == GameState.PLAYING) {
                levitationEndTime = 0; // cancel levitation if player jumps
                bird.jump();
            } else if (state == GameState.GAME_OVER) {
                state = GameState.MENU;
            }
        }
    }

    private void startGame() {
        bird.reset(PANEL_HEIGHT / 2);
        pipeManager.start();
        scoreManager.resetScore();
        state = GameState.PLAYING;
        levitationEndTime = System.currentTimeMillis() + 1000;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == GameState.PLAYING) {
            if (System.currentTimeMillis() < levitationEndTime) {
                bird.hover();
            } else {
                bird.update();
            }
            pipeManager.update(scoreManager, bird);
            checkCollisions();
        }
        repaint();
    }

    private void checkCollisions() {
        Rectangle birdBounds = bird.getBounds();

        // Check ground and ceiling
        if (birdBounds.y + birdBounds.height >= PANEL_HEIGHT || birdBounds.y <= 0) {
            gameOver();
        }

        // Check pipes
        if (pipeManager.checkCollision(birdBounds)) {
            gameOver();
        }
    }

    private void gameOver() {
        state = GameState.GAME_OVER;
        scoreManager.updateHighScore();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw pipes
        g2d.setColor(new Color(34, 139, 34)); // Forest green
        for (PipeManager.PipePair pair : pipeManager.getPipePairs()) {
            g2d.fillRect(pair.topPipe.x, pair.topPipe.y, pair.topPipe.width, pair.topPipe.height);
            g2d.fillRect(pair.bottomPipe.x, pair.bottomPipe.y, pair.bottomPipe.width, pair.bottomPipe.height);
        }

        // Draw bird
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(bird.getX(), bird.getY(), bird.getWidth(), bird.getHeight());

        // Draw UI
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));

        if (state == GameState.MENU) {
            drawCenteredString(g2d, "FLAPPY BIRD", -50);
            drawCenteredString(g2d, "Press SPACE to Start", 0);
            drawCenteredString(g2d, "High Score: " + scoreManager.getHighScore(), 50);
        } else if (state == GameState.PLAYING) {
            g2d.drawString("Score: " + scoreManager.getScore(), 20, 40);
        } else if (state == GameState.GAME_OVER) {
            g2d.drawString("Score: " + scoreManager.getScore(), 20, 40);
            drawCenteredString(g2d, "GAME OVER", -50);
            drawCenteredString(g2d, "Press SPACE to Menu", 0);
            drawCenteredString(g2d, "High Score: " + scoreManager.getHighScore(), 50);
        }
        
        // Fixes animation lag/stutter on many OSes
        Toolkit.getDefaultToolkit().sync();
    }

    private void drawCenteredString(Graphics2D g2d, String text, int yOffset) {
        int stringLen = (int) g2d.getFontMetrics().getStringBounds(text, g2d).getWidth();
        int start = PANEL_WIDTH / 2 - stringLen / 2;
        g2d.drawString(text, start, PANEL_HEIGHT / 2 + yOffset);
    }
}

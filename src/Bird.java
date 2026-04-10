import java.awt.Rectangle;

public class Bird {
    private int x;
    private int y;
    private int width;
    private int height;
    private int velocity;
    private final int gravity = 1;
    private final int jumpStrength = -10;
    private int startLevelY;
    
    public Bird(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.width = 30;
        this.height = 30;
        this.velocity = 0;
    }

    public void update() {
        velocity += gravity;
        if (velocity > 15) velocity = 15; // Terminal velocity
        y += velocity;
    }

    public void jump() {
        velocity = jumpStrength;
    }
    
    public void reset(int startY) {
        this.y = startY;
        this.startLevelY = startY;
        this.velocity = 0;
    }

    public void hover() {
        this.y = startLevelY + (int)(Math.sin(System.currentTimeMillis() / 150.0) * 8);
        this.velocity = 0;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}

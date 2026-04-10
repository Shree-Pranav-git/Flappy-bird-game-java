import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class PipeManager {
    public class PipePair {
        public Rectangle topPipe;
        public Rectangle bottomPipe;
        public boolean passed;

        public PipePair(int x, int gap, int topHeight, int width, int panelHeight) {
            topPipe = new Rectangle(x, 0, width, topHeight);
            bottomPipe = new Rectangle(x, topHeight + gap, width, panelHeight - topHeight - gap);
            passed = false;
        }
    }

    private ArrayList<PipePair> pipePairs;
    private int pipeWidth = 60;
    private int pipeSpeed = 5;
    private int gap = 150; 
    private int width; 
    private int height; 
    private Random random;

    public PipeManager(int width, int height) {
        this.width = width;
        this.height = height;
        this.pipePairs = new ArrayList<>();
        this.random = new Random();
    }

    public void start() {
        pipePairs.clear();
        addPipePair(width); 
        addPipePair(width + width / 2 + 50); 
    }

    private void addPipePair(int xPos) {
        int minHeight = 50;
        int maxHeight = height - gap - minHeight;
        if (maxHeight <= minHeight) maxHeight = minHeight + 1;
        int topHeight = random.nextInt(maxHeight - minHeight) + minHeight;

        pipePairs.add(new PipePair(xPos, gap, topHeight, pipeWidth, height));
    }

    public void update(ScoreManager scoreManager, Bird bird) {
        Iterator<PipePair> iterator = pipePairs.iterator();
        int newPipesNeeded = 0;
        
        while (iterator.hasNext()) {
            PipePair pair = iterator.next();
            pair.topPipe.x -= pipeSpeed;
            pair.bottomPipe.x -= pipeSpeed;

            if (!pair.passed && pair.topPipe.x + pair.topPipe.width < bird.getX()) {
                pair.passed = true;
                scoreManager.incrementScore();
            }

            if (pair.topPipe.x + pair.topPipe.width < 0) {
                iterator.remove();
                newPipesNeeded++;
            }
        }
        
        for (int i = 0; i < newPipesNeeded; i++) {
            int nextX = width;
            if (pipePairs.size() > 0) {
                nextX = pipePairs.get(pipePairs.size() - 1).topPipe.x + (width / 2) + 50;
            }
            addPipePair(nextX);
        }
    }

    public boolean checkCollision(Rectangle birdBounds) {
        for (PipePair pair : pipePairs) {
            if (pair.topPipe.intersects(birdBounds) || pair.bottomPipe.intersects(birdBounds)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<PipePair> getPipePairs() {
        return pipePairs;
    }
}

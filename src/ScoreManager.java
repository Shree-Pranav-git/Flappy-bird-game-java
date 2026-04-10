import java.io.*;

public class ScoreManager {
    private int score;
    private int highScore;
    private final String HIGH_SCORE_FILE = "highscore.txt";

    public ScoreManager() {
        score = 0;
        loadHighScore();
    }

    public void incrementScore() {
        score++;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public void resetScore() {
        score = 0;
    }

    public void updateHighScore() {
        if (score > highScore) {
            highScore = score;
            saveHighScore();
        }
    }

    private void loadHighScore() {
        try {
            File file = new File(HIGH_SCORE_FILE);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line = reader.readLine();
                if (line != null) {
                    highScore = Integer.parseInt(line.trim());
                }
                reader.close();
            } else {
                highScore = 0;
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Could not load high score: " + e.getMessage());
            highScore = 0;
        }
    }

    private void saveHighScore() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE));
            writer.write(String.valueOf(highScore));
            writer.close();
        } catch (IOException e) {
            System.err.println("Could not save high score: " + e.getMessage());
        }
    }
}

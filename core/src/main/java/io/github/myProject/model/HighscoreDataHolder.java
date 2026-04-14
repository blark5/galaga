package io.github.myProject.model;

import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class HighscoreDataHolder implements GameObserver, Serializable {
    private static final long serialVersionUID = 1L;
    
    private int highestScore;
    private final Map<String, Integer> totalKills;
    private final Map<String, Integer> recordSessionKills;

    public HighscoreDataHolder() {
        this.highestScore = 0;
        this.totalKills = new HashMap<>();
        this.recordSessionKills = new HashMap<>();
    }

    public int getHighestScore() {
        return highestScore;
    }

    public Map<String, Integer> getTotalKills() { return totalKills; }
    public Map<String, Integer> getRecordSessionKills() { return recordSessionKills; }

    @Override
    public void update(GamePublisher publisher, String event) {
        if (publisher instanceof ScoreManager) {
            ScoreManager sm = (ScoreManager) publisher;
            
            if ("SCORE_CHANGED".equals(event)) {
                if (sm.getCurrentScore() > this.highestScore) {
                    this.highestScore = sm.getCurrentScore();
                }
            } else if (event != null && event.startsWith("ENEMY_KILLED:")) {
                String enemyType = event.split(":")[1];
                
                // Track total kills across all games
                totalKills.put(enemyType, totalKills.getOrDefault(enemyType, 0) + 1);

                // Check record kills in single session
                int currentSessionCount = sm.getCurrentSessionKills().getOrDefault(enemyType, 0);
                int recordCount = recordSessionKills.getOrDefault(enemyType, 0);
                if (currentSessionCount > recordCount) {
                    recordSessionKills.put(enemyType, currentSessionCount);
                }
            }
        }
    }

    // --- SERIALIZATION HELPERS ---
    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("stats.dat"))) {
            oos.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static HighscoreDataHolder load() {
        File file = new File("stats.dat");
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (HighscoreDataHolder) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        return new HighscoreDataHolder();
    }
}

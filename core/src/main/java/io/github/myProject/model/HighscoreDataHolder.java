package io.github.myProject.model;

import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.model.managers.ScoreManager;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Data structure for tracking player achievements and session statistics.
 * Acts as an Observer to the ScoreManager to automate highscore updates 
 * and kill tracking without manual intervention in the controller.
 */
public class HighscoreDataHolder implements GameObserver, Serializable {
    /** Version ID for serialization compatibility */
    private static final long serialVersionUID = 1L;
    
    /** The all-time highest score achieved on this machine */
    private int highestScore;
    
    /** Lifetime kill counts for every enemy type encountered */
    private final Map<String, Integer> totalKills;
    
    /** The maximum kills achieved in any single session for each enemy type */
    private final Map<String, Integer> recordSessionKills;

    /**
     * Initializes a fresh stats container with zeroed values.
     */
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

    /**
     * Responds to score and kill events to update internal record tracking.
     * @param publisher The object that sent the event (usually ScoreManager).
     * @param event The event string (e.g., "SCORE_CHANGED", "ENEMY_KILLED:Bee").
     */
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
    /**
     * Serializes the current statistics to 'stats.dat'.
     */
    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("stats.dat"))) {
            oos.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deserializes record data from disk or returns a new instance if no file exists.
     * @return A HighscoreDataHolder containing the loaded or default statistics.
     */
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

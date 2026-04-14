package io.github.myProject.model;

import io.github.myProject.util.events.AbstractGamePublisher;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class ScoreManager extends AbstractGamePublisher implements Serializable {
    private static final long serialVersionUID = 1L;

    private int currentScore;
    private Map<String, Integer> currentSessionKills;

    public ScoreManager() {
        this.currentScore = 0;
        this.currentSessionKills = new HashMap<>();
    }

    public void addScore(int points) {
        if (points < 0) return;
        this.currentScore += points;
        notifyObservers("SCORE_CHANGED");
    }

    public void registerKill(String enemyType, int points) {
        currentSessionKills.put(enemyType, currentSessionKills.getOrDefault(enemyType, 0) + 1);
        addScore(points);
        notifyObservers("ENEMY_KILLED:" + enemyType);
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public Map<String, Integer> getCurrentSessionKills() {
        return currentSessionKills;
    }

    public void resetScore() {
        this.currentScore = 0;
        this.currentSessionKills.clear();
        notifyObservers("SCORE_CHANGED");
    }
}

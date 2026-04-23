package io.github.myProject.model.managers;

import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.SubscriptionHandler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Manager responsible for tracking game score and enemy kill statistics during a session.
 * Implements GamePublisher to notify observers of score changes and enemy kills.
 */
public class ScoreManager implements GamePublisher, Serializable {
    private static final long serialVersionUID = 1L;

    private int currentScore;
    private Map<String, Integer> currentSessionKills;
    
    // Core functional Observer subscription pipeline via composition 
    private transient SubscriptionHandler subscriptions;

    public ScoreManager() {
        this.currentScore = 0;
        this.currentSessionKills = new HashMap<>();
    }
    
    private SubscriptionHandler getSubscriptions() {
        if (subscriptions == null) {
            subscriptions = new SubscriptionHandler(this);
        }
        return subscriptions;
    }
    
    @Override
    public void addObserver(GameObserver observer) { getSubscriptions().addObserver(observer); }
    @Override
    public void removeObserver(GameObserver observer) { getSubscriptions().removeObserver(observer); }
    @Override
    public void notifyObservers(String event) { getSubscriptions().notifyObservers(event); }

    /** (ScoreManager.java)
     * Increments the current score by the specified amount and notifies observers.
     * @param points Positive integer amount to add.
     */
    public void addScore(int points) {
        if (points < 0) return;
        this.currentScore += points;
        notifyObservers("SCORE_CHANGED");
    }

    /**
     * Tracks an enemy kill by type and increments score.
     * @param enemyType Simple class name of the enemy.
     * @param points Point value of the enemy.
     */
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

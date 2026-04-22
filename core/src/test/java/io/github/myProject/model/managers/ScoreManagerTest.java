package io.github.myProject.model.managers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.model.managers.ScoreManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for ScoreManager logic.
 * Covers score increments, observer notifications, and enemy kill tracking.
 */
public class ScoreManagerTest {

    private ScoreManager scoreManager;
    private boolean observerNotified;
    private String lastEvent;

    private class TestObserver implements GameObserver {
        @Override
        public void update(GamePublisher publisher, String event) {
            observerNotified = true;
            lastEvent = event;
        }
    }

    @BeforeEach
    public void setUp() {
        scoreManager = new ScoreManager();
        observerNotified = false;
        lastEvent = null;
    }

    /**
     * Verifies that adding score correctly increments the internal total.
     */
    @Test
    public void testScoreIncrement() {
        assertEquals(0, scoreManager.getCurrentScore());

        scoreManager.addScore(100);
        assertEquals(100, scoreManager.getCurrentScore());
    }

    /**
     * Verifies that the score manager correctly notifies observers when the score is changed.
     */
    @Test
    public void testObserverNotificationOnScoreChange() {
        scoreManager.addObserver(new TestObserver());
        scoreManager.addScore(50);
        
        assertTrue(observerNotified);
        assertEquals("SCORE_CHANGED", lastEvent);
    }

    /**
     * Verifies that enemy kills are correctly tracked by type and that observers are notified.
     */
    @Test
    public void testEnemyKillTracking() {
        scoreManager.addObserver(new TestObserver());
        scoreManager.registerKill("Bee", 100);
        scoreManager.registerKill("Bee", 100);
        
        assertEquals(2, scoreManager.getCurrentSessionKills().get("Bee"));
        
        // Assert observer notification was forwarded properly
        assertTrue(observerNotified);
        assertEquals("ENEMY_KILLED:Bee", lastEvent);
    }
}

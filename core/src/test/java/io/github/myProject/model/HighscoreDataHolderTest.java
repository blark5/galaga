package io.github.myProject.model;

import io.github.myProject.model.managers.ScoreManager;
import io.github.myProject.util.events.GamePublisher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation for {@link HighscoreDataHolder}.
 * Ensures that all-time highscores, session records, and kill counts are correctly 
 * accumulated and persisted to binary storage.
 */
class HighscoreDataHolderTest {
    private HighscoreDataHolder holder;
    private final File testFile = new File("stats.dat");

    @BeforeEach
    void setUp() {
        if (testFile.exists()) testFile.delete();
        holder = new HighscoreDataHolder();
    }

    @AfterEach
    void tearDown() {
        if (testFile.exists()) testFile.delete();
    }

    /**
     * Verifies that stats are correctly updated when receiving events from a ScoreManager.
     */
    @Test
    void testScoreAndKillUpdates() {
        ScoreManager mockSM = mock(ScoreManager.class);
        when(mockSM.getCurrentScore()).thenReturn(500);
        when(mockSM.getCurrentSessionKills()).thenReturn(new HashMap<>());
        
        // 1. Score update
        holder.update(mockSM, "SCORE_CHANGED");
        assertEquals(500, holder.getHighestScore());
        
        // 2. Total kill update
        holder.update(mockSM, "ENEMY_KILLED:Bee");
        assertEquals(1, holder.getTotalKills().get("Bee"));
        
        // 3. Session record update
        Map<String, Integer> sessionKills = new HashMap<>();
        sessionKills.put("Bee", 10);
        when(mockSM.getCurrentSessionKills()).thenReturn(sessionKills);
        holder.update(mockSM, "ENEMY_KILLED:Bee");
        assertEquals(10, holder.getRecordSessionKills().get("Bee"));
    }

    /**
     * Verifies that updates are correctly ignored when parameters are malformed or 
     * the publisher is of an unexpected type.
     */
    @Test
    void testBranchCoverageForUpdate() {
        GamePublisher dummyPublisher = mock(GamePublisher.class);
        
        // Publisher check failure
        holder.update(dummyPublisher, "SCORE_CHANGED");
        assertEquals(0, holder.getHighestScore());
        
        ScoreManager mockSM = mock(ScoreManager.class);
        // Null event string
        holder.update(mockSM, null);
        assertTrue(holder.getTotalKills().isEmpty());
        
        // Random event string
        holder.update(mockSM, "RANDOM_EVENT");
        assertTrue(holder.getTotalKills().isEmpty());
    }

    /**
     * Verifies that stats can be saved and restored from disk.
     */
    @Test
    void testPersistence() {
        holder.save();
        assertTrue(testFile.exists());
        
        HighscoreDataHolder loaded = HighscoreDataHolder.load();
        assertNotNull(loaded);
        
        // Cleanup and test load without file
        testFile.delete();
        HighscoreDataHolder fresh = HighscoreDataHolder.load();
        assertNotNull(fresh);
        assertEquals(0, fresh.getHighestScore());
    }
}

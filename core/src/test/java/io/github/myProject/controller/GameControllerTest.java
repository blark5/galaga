package io.github.myProject.controller;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import io.github.myProject.model.HighscoreDataHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * validation for {@link GameController}.
 * Focuses on life management and game states using minimal mocks.
 */
class GameControllerTest {
    private GameController gameController;

    @BeforeEach
    void setUp() {
        // 1. Setup minimal Gdx environment
        Gdx.files = mock(Files.class);
        FileHandle mockHandle = mock(FileHandle.class);
        when(mockHandle.exists()).thenReturn(true);
        when(mockHandle.readString()).thenReturn("LEVEL:1\n1: Bee,1\n");
        when(Gdx.files.internal(anyString())).thenReturn(mockHandle);
        
        HighscoreDataHolder realStats = new HighscoreDataHolder();
        gameController = new GameController("dummy.txt", realStats);
    }

    @Test
    void testDeathAndRespawn() {
        gameController.getPlayer().takeDamage(1000); 
        
        // After 1 second, nothing should have changed yet (5 second timer)
        gameController.update(1.0f);
        assertEquals(2, gameController.getLives());
        
        // Jump forward in time
        gameController.update(4.1f);
        
        // Lives should decrement and a new ship should spawn
        assertEquals(1, gameController.getLives());
        assertTrue(gameController.getPlayer().isAlive());
    }

    @Test
    void testGameOver() {
        // Kill the player 3 times manually
        for (int i = 0; i < 3; i++) {
            gameController.getPlayer().takeDamage(1000);
            gameController.update(6.0f); // Force respawn trigger
        }
    
        assertEquals(0, gameController.getLives());
    }

    /**
     * Verifies that all core managers are accessible via getters.
     */
    @Test
    void testGetters() {
        assertNotNull(gameController.getScoreManager());
        assertNotNull(gameController.getHighscoreDataHolder());
        assertNotNull(gameController.getEntityManager());
        assertNotNull(gameController.getCollisionManager());
        assertNotNull(gameController.getLevelManager());
         assertNotNull(gameController.getPlayer());
    }
}

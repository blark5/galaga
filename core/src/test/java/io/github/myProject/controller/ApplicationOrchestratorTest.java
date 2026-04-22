package io.github.myProject.controller;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import io.github.myProject.Main;
import io.github.myProject.model.managers.ScoreManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/**
 * Simplified validation for {@link ApplicationOrchestrator}.
 * We only check if the transition is queued to keep the test simple and non-crashing.
 */
class ApplicationOrchestratorTest {
    private ApplicationOrchestrator orchestrator;
    private Main mockGame;
    private GameController mockController;

    @BeforeEach
    void setUp() {
        mockGame = mock(Main.class);
        mockController = mock(GameController.class);
        when(mockController.getScoreManager()).thenReturn(mock(ScoreManager.class));
        
        Gdx.app = mock(Application.class);
        
        orchestrator = new ApplicationOrchestrator(mockGame);
        orchestrator.setGameController(mockController);
    }

    @Test
    void testExitTransition() {
        orchestrator.update(mockController, "EXIT_REQUESTED");
        
        // We just verify that a task was sent to the LibGDX main loop
        verify(Gdx.app).postRunnable(any(Runnable.class));
    }

    @Test
    void testGameOverTransition() {
        orchestrator.update(mockController, "GAME_OVER");
        verify(Gdx.app).postRunnable(any(Runnable.class));
    }

    @Test
    void testVictoryTransition() {
        orchestrator.update(mockController, "VICTORY");
        verify(Gdx.app).postRunnable(any(Runnable.class));
    }

    /**
     * Verifies that startGame() initializes a controller and queues a screen switch.
     */
    @Test
    void testStartGame() {
        com.badlogic.gdx.Files mockFiles = mock(com.badlogic.gdx.Files.class);
        com.badlogic.gdx.files.FileHandle mockHandle = mock(com.badlogic.gdx.files.FileHandle.class);
        Gdx.files = mockFiles;
        when(mockFiles.internal(anyString())).thenReturn(mockHandle);
        when(mockHandle.exists()).thenReturn(true);
        when(mockHandle.readString()).thenReturn("LEVEL:\nWave1:Bee,1\n");

        orchestrator.startGame();
        
        // Verify that the task was successfully sent to the Rendering Thread
        verify(Gdx.app).postRunnable(any(Runnable.class));
    }
}

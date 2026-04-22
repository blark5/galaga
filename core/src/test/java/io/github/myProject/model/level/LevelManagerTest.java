package io.github.myProject.model.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.physics.CollisionMediator;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.exceptions.LevelLoadException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation suite for the {@link LevelManager}.
 * Mocks the LibGDX file system and internal managers to verify progression logic.
 */
class LevelManagerTest {
    private EntityManager entityManager;
    private FormationManager formationManager;
    private CollisionMediator mediator;
    private LevelManager levelManager;
    private MockedStatic<Gdx> mockedGdx;
    private Files mockedFiles;
    private FileHandle mockedFileHandle;

    @BeforeEach
    void setUp() {
        entityManager = mock(EntityManager.class);
        formationManager = mock(FormationManager.class);
        mediator = mock(CollisionMediator.class);
        
        // Ensure formation manager returns tiles
        when(formationManager.getAvailableTile(anyString())).thenAnswer(invocation -> 
            new FormationTile(0, 0, invocation.getArgument(0)));

        mockedGdx = mockStatic(Gdx.class);
        mockedFiles = mock(Files.class);
        mockedFileHandle = mock(FileHandle.class);
        
        Gdx.files = mockedFiles;
        when(mockedFiles.internal(anyString())).thenReturn(mockedFileHandle);
        when(mockedFileHandle.exists()).thenReturn(true);
        when(mockedFileHandle.readString()).thenReturn("LEVEL:\n1:Bee,1;Butterfly,1\nLEVEL:\n2:Boss,1");
        
        levelManager = new LevelManager(entityManager, formationManager, "levels.txt", mediator);
    }

    @AfterEach
    void tearDown() {
        mockedGdx.close();
    }

    /**
     * Verifies that the manager correctly identifies the starting level after load.
     */
    @Test
    void testLoadLevelsSuccessful() {
        assertEquals(1, levelManager.getCurrentLevel());
    }

    /**
     * Verifies that attempting to load a non-existent level file throws a LevelLoadException.
     */
    @Test
    void testLoadMissingFileThrowsException() {
        when(mockedFileHandle.exists()).thenReturn(false);
        assertThrows(LevelLoadException.class, () -> {
            new LevelManager(entityManager, formationManager, "missing.txt", mediator);
        });
    }

    /**
     * Verifies the core game loop progression: when enemies are cleared, a delay is triggered
     * before spawning the next wave of enemies from the queue.
     */
    @Test
    void testUpdateTransitionsWaves() {
        // Mock active enemies as empty to trigger next wave
        doAnswer(invocation -> {
            Array<EnemyShip> array = invocation.getArgument(1);
            array.clear(); 
            return null;
        }).when(entityManager).getEntitiesByType(eq(EnemyShip.class), any());

        levelManager.update(0.1f); // Should set isWaiting = true
        levelManager.update(2.0f); // Should trigger spawnWave
        
        verify(entityManager, atLeastOnce()).addEntity(any());
        verify(formationManager, atLeastOnce()).getAvailableTile(anyString());
    }

    /**
     * Verifies that the LevelManager correctly publishes lifecycle events (LEVEL_COMPLETED, VICTORY)
     * as the user progresses through all available level definitions.
     */
    @Test
    void testVictoryCondition() {
        GameObserver observer = mock(GameObserver.class);
        levelManager.addObserver(observer);

        // Mock empty enemies to simulate clear screen
        doAnswer(invocation -> {
            Array<EnemyShip> array = invocation.getArgument(1);
            array.clear(); 
            return null;
        }).when(entityManager).getEntitiesByType(eq(EnemyShip.class), any());

        // Level 1 Wave 1 spawns
        levelManager.update(0.1f); levelManager.update(2.1f); 
        
        // Level 1 finishes -> starts Level 2 transition
        levelManager.update(0.1f); 
        verify(observer).update(any(), eq("LEVEL_COMPLETED"));
        
        // Level 2 Wave 1 spawns
        levelManager.update(4.1f); 
        
        // Level 2 finishes -> VICTORY declared
        levelManager.update(0.1f);
        verify(observer).update(any(), eq("VICTORY"));
    }

    /**
     * Verifies that a malformed level string (incorrect parts or syntax) 
     * results in a LevelLoadException during parsing.
     */
    @Test
    void testMalformedLevelThrowsException() {
        when(mockedFileHandle.readString()).thenReturn("LEVEL:\nGARBAGE_LINE");
        assertThrows(LevelLoadException.class, () -> {
            new LevelManager(entityManager, formationManager, "bad.txt", mediator);
        });
    }
}

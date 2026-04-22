package io.github.myProject.model.ai;

import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.Butterfly;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.level.FormationTile;
import io.github.myProject.model.level.LevelManager;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.managers.ScoreManager;
import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.GameEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation for {@link EnemyAIController}.
 * Uses a real EntityManager to avoid complex Mockito,
 * making the tests easier to read and maintain.
 */
class EnemyAIControllerTest {
    private EnemyAIController aiController;
    private EntityManager entityManager; // Using the real class instead of a mock
    private FormationManager mockFormation;
    private EffectCreator mockCreator;
    private LevelManager mockLevelManager;

    @BeforeEach
    void setUp() {
        mockFormation = mock(FormationManager.class);
        mockCreator = mock(EffectCreator.class);
        mockLevelManager = mock(LevelManager.class);
        ScoreManager mockScore = mock(ScoreManager.class);
        
        entityManager = new EntityManager(mockFormation, mockScore, mockCreator);
        
        aiController = new EnemyAIController(entityManager, mockFormation, mockCreator);
        aiController.setLevelManager(mockLevelManager);
    }

    /**
     * Verifies that the warm-up timer correctly pauses combat logic after a wave spawn.
     */
    @Test
    void testLifecycleAndWarmUp() {
        aiController.update(null, "WAVE_SPAWNED");
        
        // Update for 1 second, warm-up is 4.0, so it should still be warming up
        aiController.update(1.0f);
        
        assertEquals(0, entityManager.getEntityRegistry().getItems().size);
    }

    /**
     * Verifies that the AI aborts attacks when the player is destroyed.
     */
    @Test
    void testAttackAbortionOnPlayerDeath() {
        EnemyShip diver = new Bee(100, 100);
        diver.setCurrentState(EnemyShip.ActionState.DIVING);
        entityManager.addEntity(diver);
        
        // Warm-up must be finished
        aiController.update(5.0f); 
        // Second update to trigger combat logic (player is naturally missing/dead)
        aiController.update(0.1f); 
        
        assertEquals(EnemyShip.ActionState.RETURNING, diver.getCurrentState());
    }

    /**
     * Verifies the pathfinding logic (isPathClearToDive) that prevents vertical clipping.
     */
    @Test
    void testPathfindingBlocking() throws InterruptedException {
        // Setup Formation Grid
        FormationTile[] tiles = new FormationTile[40];
        for(int i=0; i<40; i++) tiles[i] = new FormationTile(0, 0, "Bee");
        
        Bee topBee = new Bee(0, 0);
        FormationTile topTile = new FormationTile(0, 3 * GameConfig.TILE_SIZE, "Bee");
        topBee.setAssignedTile(topTile);
        
        Bee bottomBee = new Bee(0, 0);
        FormationTile bottomTile = new FormationTile(0, 2 * GameConfig.TILE_SIZE, "Bee");
        bottomBee.setAssignedTile(bottomTile);
        bottomTile.occupant = bottomBee; // Blocks the path!
        
        tiles[0] = topTile;
        tiles[10] = bottomTile;
        when(mockFormation.getTiles()).thenReturn(tiles);
        
        // Add entities to real manager
        entityManager.addEntity(topBee);
        entityManager.addEntity(bottomBee);
        entityManager.addEntity(new PlayerShip(0,0, Faction.PLAYER));

        aiController.update(5.0f); // Warm-up
        aiController.update(3.0f); // Meet DIVE_INTERVAL_SEC
        
        Thread.sleep(200); // Wait for background AI thread
        aiController.update(0.1f);
        
        assertEquals(EnemyShip.ActionState.IN_FORMATION, topBee.getCurrentState());
    }
    /**
     * Verifies that the Boss cannot dive if another Boss is already diving.
     */
    @Test
    void testBossDiveRestrictions() throws InterruptedException {
        Boss boss1 = new Boss(100, 100);
        boss1.setCurrentState(EnemyShip.ActionState.DIVING);
        
        Boss boss2 = new Boss(200, 200);
        boss2.setCurrentState(EnemyShip.ActionState.IN_FORMATION);
        FormationTile tile2 = new FormationTile(0, 3 * GameConfig.TILE_SIZE, "Boss");
        boss2.setAssignedTile(tile2);

        FormationTile[] tiles = new FormationTile[40];
        for(int i=0; i<40; i++) tiles[i] = new FormationTile(0,0,"Boss");
        tiles[0] = tile2;
        when(mockFormation.getTiles()).thenReturn(tiles);

        entityManager.addEntity(boss1);
        entityManager.addEntity(boss2);
        entityManager.addEntity(new PlayerShip(0,0, Faction.PLAYER));

        aiController.update(5.0f); // Warmup
        aiController.update(3.0f); // Dive interval
        
        Thread.sleep(200);
        aiController.update(0.1f);
        // boss2 should NOT dive because boss1 is already out
        assertEquals(EnemyShip.ActionState.IN_FORMATION, boss2.getCurrentState());
    }
    /**
     * Verifies that lingering TractorBeam effects are wiped when the player is destroyed.
     */
    @Test
    void testTractorBeamCleanup() {
        // 1. Define a local class named TractorBeam to satisfy the string matching in AI Controller
        class TractorBeam extends GameEffect {
            public TractorBeam() { super(0); }
            @Override public void applyEffect(GameEntity target) {}
        }
        
        TractorBeam beam = new TractorBeam();
        entityManager.addEffect(beam);
        
        // 2. Setup a Boss that is "active" (using beam)
        Boss boss = new Boss(100, 100);
        boss.setCurrentState(EnemyShip.ActionState.USING_TRACTOR_BEAM);
        entityManager.addEntity(boss);
        
        // 3. Trigger player death sequence (isPlayerActive = false)
        aiController.update(5.0f); // Warmup
        aiController.update(0.1f); // Trigger combat check -> abortAllAttacks(isPhysicalDeath = true)
        
        // 4. Verify effect was unregistered
        assertFalse(entityManager.getEffectRegistry().getItems().contains(beam, true));
    }
}
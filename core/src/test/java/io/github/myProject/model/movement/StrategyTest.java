package io.github.myProject.model.movement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.util.Faction;

import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.level.FormationTile;

import io.github.myProject.util.GameConfig;
import io.github.myProject.util.Registry;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.math.Vector2;

/**
 * Unit tests for enemy movement strategies (Dive, Return, BossAttack).
 * Validates pathfinding math, target snapping, and phase-based event triggers.
 */
public class StrategyTest {
    
    private EffectCreator mockEffectCreator;
    private EntityManager mockEntityManager;

    @BeforeEach
    public void setUp() {
        mockEffectCreator = mock(EffectCreator.class);
        mockEntityManager = mock(EntityManager.class);
    }

    /**
     * Verifies that the BossAttackStrategy correctly sequences its movement phases
     * and triggers specialized firing (Tractor Beam) at the correct stage.
     */
    @Test
    public void testBossAttackStrategyPacingAndFiring() {
        BossAttackStrategy strategy = new BossAttackStrategy(mockEffectCreator, mockEntityManager);
        Boss boss = new Boss(100, 500);
        
        GameEffect mockBeam = mock(GameEffect.class);
        when(mockEffectCreator.create(eq("TractorBeam"), anyFloat(), anyFloat())).thenReturn(mockBeam);
        
        // Execute movement a few times to trigger beam
        // The Boss Strategy fires at stage index 1
        for (int i = 0; i < 100; i++) {
            strategy.update(boss, 0.16f); // simulate 60fps frame cycles
        }
        
        // It should have shifted its position and requested a Tractor Beam creation
        verify(mockEffectCreator, atLeastOnce()).create(eq("TractorBeam"), anyFloat(), anyFloat());
        verify(mockEntityManager, atLeastOnce()).addEffect(mockBeam);
    }

    /**
     * Verifies that the ReturnStrategy successfully pulls an entity back toward its origin 
     * and snaps it into position when close enough.
     */
    @Test
    public void testReturnStrategyReachingTarget() {
        FormationManager mockManager = mock(FormationManager.class);
        FormationTile mockTile = mock(FormationTile.class);
        
        doAnswer(invocation -> {
            Vector2 vec = invocation.getArgument(1);
            vec.set(200f, 200f);
            return null;
        }).when(mockManager).getTileWorldPosition(eq(mockTile), any(Vector2.class));

        ReturnStrategy strategy = new ReturnStrategy(mockManager, mockTile);
        Bee bee = new Bee(100, 800); // started far away
        
        // Strategy should pull bee towards origin
        strategy.update(bee, 1.0f);
        assertTrue(bee.getPosition().y < 800); // Should move down towards 200
        
        // Set it extremely close to target
        bee.getPosition().set(201, 201);
        strategy.update(bee, 1.0f); // this frame should snap it
        
        assertEquals(200f, bee.getPosition().x, 0.1f);
        assertEquals(200f, bee.getPosition().y, 0.1f);
    }

    /**
     * Verifies that the FormationStrategy correctly snaps the enemy position 
     * to the designated tile's world coordinate.
     */
    @Test
    public void testFormationStrategy() {
        FormationManager mockManager = mock(FormationManager.class);
        FormationTile mockTile = mock(FormationTile.class);
        Vector2 tilePos = new Vector2(400, 300);
        
        doAnswer(invocation -> {
            Vector2 vec = invocation.getArgument(1);
            vec.set(tilePos);
            return null;
        }).when(mockManager).getTileWorldPosition(eq(mockTile), any(Vector2.class));
        
        FormationStrategy strategy = new FormationStrategy(mockManager, mockTile);
        Bee bee = new Bee(0, 0);
        
        strategy.update(bee, 0.1f);
        assertEquals(tilePos.x, bee.getPosition().x);
        assertEquals(tilePos.y, bee.getPosition().y);
    }

    /**
     * Verifies that the DiveStrategy moves the entity downwards and 
     * resets it to the top after passing the bottom boundary.
     */
    @Test
    public void testDiveStrategy() {
        DiveStrategy strategy = new DiveStrategy();
        Bee bee = new Bee(100, 100);
        bee.setSpeed(100f); // effective drop 150f
        
        strategy.update(bee, 0.1f);
        assertTrue(bee.getPosition().y < 100, "Should move downwards");
        
        // Force off-screen bottom
        bee.getPosition().y = -150f;
        strategy.update(bee, 0.1f);
        
        assertEquals(GameConfig.WORLD_HEIGHT + 100f, bee.getPosition().y, "Should reset to top");
    }

    /**
     * Verifies the full abduction dragging flow in BossAttackStrategy, 
     * including off-screen dragging and beam cleanup.
     */
    @Test
    public void testBossAttackAbductionFlow() {
        BossAttackStrategy strategy = new BossAttackStrategy(mockEffectCreator, mockEntityManager);
        Boss boss = new Boss(100, 100); 
        boss.getPosition().y = 150f; // Below beam threshold (180)
        
        GameEffect mockBeam = mock(GameEffect.class);
        Registry<GameEffect> mockRegistry = mock(Registry.class);
        when(mockEffectCreator.create(anyString(), anyFloat(), anyFloat())).thenReturn(mockBeam);
        when(mockEntityManager.getEffectRegistry()).thenReturn(mockRegistry);
        
        // 1. Deploy beam
        strategy.update(boss, 0.1f);
        verify(mockEntityManager).addEffect(mockBeam);
        
        // 2. Capture player and finish dragging (Simulate manual snapping)
        PlayerShip mockPlayer = new PlayerShip(100, 100, Faction.PLAYER);
        boss.setCapturedPrize(mockPlayer);
        // Boss internal logic for snapping is tested in BossTest, here we test the Strategy's reaction
        
        // 3. Update strategy while prize is dragging - should eventually cleanup beam
        // We set boss to finished dragging state
        mockPlayer.getPosition().set(boss.getPosition().x, boss.getPosition().y - 40f); 
        // Force snap check success inside Boss.update or just mock behavior?
        // Strategy checks boss.hasFinishedDragging()
        
        // Let's call update until dragging finishes
        for(int i=0; i<50; i++) strategy.update(boss, 0.1f); 
        
        // verify beam removal once dragged off or finished
        // (HasFinishedDragging is true if prize != null && !isDragging)
        // Let's reflectively or via state triggers force completion
        boss.setCapturedPrize(mockPlayer);
        // Finish dragging manually
        for(int i=0; i<100; i++) boss.update(0.1f);
        
        strategy.update(boss, 0.1f);
        verify(mockRegistry, atLeastOnce()).unregister(mockBeam);
        verify(mockEntityManager, atLeastOnce()).notifyObservers(contains("EFFECT_DESTROYED"));
    }

    /**
     * Verifies that the BossAttackStrategy resets to RETURNING if no capture 
     * occurs within the 3-second timeout.
     */
    @Test
    public void testBossAttackTimeout() {
        BossAttackStrategy strategy = new BossAttackStrategy(mockEffectCreator, mockEntityManager);
        Boss boss = new Boss(100, 100);
        boss.getPosition().y = 150f; 
        
        // Deploy beam
        strategy.update(boss, 0.1f);
        
        // Wait 4 seconds
        strategy.update(boss, 4.0f);
        
        assertEquals(EnemyShip.ActionState.RETURNING, boss.getCurrentState());
    }

    /**
     * Verifies that BossAttackStrategy safely handles non-Boss entities by 
     * immediately returning them to formation.
     */
    @Test
    public void testBossAttackInvalidEntity() {
        BossAttackStrategy strategy = new BossAttackStrategy(mockEffectCreator, mockEntityManager);
        Bee bee = new Bee(100, 100);
        
        strategy.update(bee, 0.1f);
        assertEquals(EnemyShip.ActionState.RETURNING, bee.getCurrentState());
    }
}

package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;
import io.github.myProject.model.physics.CollisionMediator;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation suite for the {@link Boss} enemy entity.
 * Specifically targets the complex abduction dragging logic and position management.
 */
class BossTest {
    private Boss boss;
    private CollisionMediator mockMediator;
    private PlayerShip mockPlayer;

    @BeforeEach
    void setUp() {
        boss = new Boss(100, 100);
        mockMediator = mock(CollisionMediator.class);
        boss.setMediator(mockMediator);
        
        mockPlayer = new PlayerShip(0, 0, Faction.PLAYER);
        mockPlayer.setPosition(new Vector2(0, 0));
    }

    /**
     * Verifies base initialization stats and point value.
     */
    @Test
    void testInitialization() {
        assertEquals(75, boss.getHealth());
        assertEquals(1000, boss.getPointValue());
        assertEquals(GameConfig.TILE_SIZE, boss.getHitBox().width);
    }

    /**
     * Verifies simple capture assignment and null handling.
     */
    @Test
    void testSetCapturedPrize() {
        boss.setCapturedPrize(mockPlayer);
        assertEquals(mockPlayer, boss.getCapturedPrize());
        
        boss.setCapturedPrize(null);
        assertNull(boss.getCapturedPrize());
    }

    /**
     * Tests the complex 'dragging' logic in the update method.
     * Exercises all movement branches (Left, Right, Up, Down) and completion snapping.
     */
    @Test
    void testDraggingSequence() {
        // Boss at (100, 100). Target for prize is (100, 100 - TILE_SIZE[40]) = (100, 60).
        
        // 1. Move prize to the left and below of target to trigger RIGHT and UP logic
        mockPlayer.getPosition().set(80, 40); 
        boss.setCapturedPrize(mockPlayer);
        
        // Update to move prize toward target
        // moveSpeed = 150 * delta. For delta=0.1, moveSpeed=15.
        boss.update(0.1f);
        
        // px was 80, targetX is 100. Should increase.
        assertTrue(mockPlayer.getPosition().x > 80);
        // py was 40, targetY is 60. Should increase.
        assertTrue(mockPlayer.getPosition().y > 40);
        
        // 2. Move prize to the right and above of target to trigger LEFT and DOWN logic
        mockPlayer.getPosition().set(120, 80);
        boss.setCapturedPrize(mockPlayer); // Reset dragging state
        boss.update(0.1f);
        
        // px was 120, targetX is 100. Should decrease.
        assertTrue(mockPlayer.getPosition().x < 120);
        // py was 80, targetY is 60. Should decrease.
        assertTrue(mockPlayer.getPosition().y < 80);
        
        // 3. Trigger Snapping and Completion
        // Place prize very close to target (100, 60)
        mockPlayer.getPosition().set(100.5f, 60.5f);
        boss.setCapturedPrize(mockPlayer);
        
        boss.update(0.01f);
        
        // Should be snapped
        assertEquals(100f, mockPlayer.getPosition().x);
        assertEquals(60f, mockPlayer.getPosition().y);
        assertTrue(boss.hasFinishedDragging());
        verify(mockMediator).notify(eq(boss), eq("CAPTURE_DRAG_COMPLETE"), eq(mockPlayer));
    }

    /**
     * Verifies prize positioning behavior after the dragging phase is complete.
     * Logic differs based on whether the boss is returning/in-formation vs diving.
     */
    @Test
    void testPostDraggingPositioning() {
        boss.setCapturedPrize(mockPlayer);
        // Manual finish dragging by placing at target and updating
        mockPlayer.getPosition().set(100, 100 - GameConfig.TILE_SIZE);
        boss.update(0.01f); 
        assertTrue(boss.hasFinishedDragging());
        
        // CASE A: IN_FORMATION (should be at y + TILE_SIZE)
        boss.setCurrentState(EnemyShip.ActionState.IN_FORMATION);
        boss.update(0.1f);
        assertEquals(boss.getPosition().y + GameConfig.TILE_SIZE, mockPlayer.getPosition().y);
        
        // CASE B: RETURNING (should be at y + TILE_SIZE)
        boss.setCurrentState(EnemyShip.ActionState.RETURNING);
        boss.update(0.1f);
        assertEquals(boss.getPosition().y + GameConfig.TILE_SIZE, mockPlayer.getPosition().y);
        
        // CASE C: DIVING (should be at y - TILE_SIZE)
        boss.setCurrentState(EnemyShip.ActionState.DIVING);
        boss.update(0.1f);
        assertEquals(boss.getPosition().y - GameConfig.TILE_SIZE, mockPlayer.getPosition().y);
    }
}

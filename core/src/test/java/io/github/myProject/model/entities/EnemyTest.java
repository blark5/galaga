package io.github.myProject.model.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.github.myProject.util.Faction;
import io.github.myProject.model.movement.MoveStrategy;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Enemy entities (Boss, Bee, etc.).
 * Validates initialization, state transitions, and special capture mechanics.
 */
public class EnemyTest {

    private Boss boss;
    private Bee bee;

    @BeforeEach
    public void setUp() {
        boss = new Boss(0, 0);
        bee = new Bee(0, 0);
    }

    /**
     * Verifies that enemies are correctly initialized*/
    @Test
    public void testEnemyBaseInitialization() {
        assertTrue(boss.isAlive());
        assertTrue(bee.isAlive());
        assertEquals(Faction.ENEMY, boss.getFaction());
        
        // Initial state should be IN_FORMATION
        assertEquals(EnemyShip.ActionState.IN_FORMATION, boss.getCurrentState());
    }

    /**
     * Verifies the Boss-specific ability to "capture" a prize (PlayerShip) and hold the reference.
     */
    @Test
    public void testBossPrizeCapture() {
        PlayerShip fakePrize = new PlayerShip(0, 0, Faction.PLAYER);
        
        // Boss should have no prize initially
        assertNull(boss.getCapturedPrize());
        
        boss.setCapturedPrize(fakePrize);
        assertNotNull(boss.getCapturedPrize());
        assertEquals(fakePrize, boss.getCapturedPrize());
        
        // When boss is killed, prize should be dropped/cleared from the capture reference
        boss.takeDamage(1000, false);
        assertFalse(boss.isAlive()); 
    }

    /**
     * Verifies that enemy ActionState transitions (Diving, Returning) are correctly tracked.
     */
    @Test
    public void testStateTransitions() {
        bee.setCurrentState(EnemyShip.ActionState.DIVING);
        assertEquals(EnemyShip.ActionState.DIVING, bee.getCurrentState());

        bee.setCurrentState(EnemyShip.ActionState.RETURNING);
        assertEquals(EnemyShip.ActionState.RETURNING, bee.getCurrentState());
    }

    /**
     * Verifies that enemies are destroyed upon collision with standard entities.
     */
    @Test
    public void testEnemyCollisionLogic() {
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        bee.onCollision(player);
        assertFalse(bee.isAlive(), "Enemy should die on collision with player");
    }

    /**
     * Verifies that enemies ignore collisions with players who are currently 
     * in the middle of a capture sequence.
     */
    @Test
    public void testEnemyCollisionWithCapturedPlayer() {
        PlayerShip capturedPlayer = mock(PlayerShip.class);
        when(capturedPlayer.isInState("BEING_CAPTURED")).thenReturn(true);
        
        bee.onCollision(capturedPlayer);
        assertTrue(bee.isAlive(), "Enemy should not die if player is being captured");
        
        when(capturedPlayer.isInState("BEING_CAPTURED")).thenReturn(false);
        when(capturedPlayer.isInState("CAPTURED")).thenReturn(true);
        bee.onCollision(capturedPlayer);
        assertTrue(bee.isAlive(), "Enemy should not die if player is captured");
    }

    /**
     * Verifies that the enemy ship's update method correctly delegates 
     * movement logic to the assigned strategy.
     */
    @Test
    public void testUpdateLogic() {
        MoveStrategy mockStrategy = mock(MoveStrategy.class);
        bee.setMoveStrategy(mockStrategy);
        
        bee.update(0.1f);
        verify(mockStrategy).update(eq(bee), eq(0.1f));
        assertEquals(bee.getPosition().x, bee.getHitBox().x);
        assertEquals(bee.getPosition().y, bee.getHitBox().y);
    }
}

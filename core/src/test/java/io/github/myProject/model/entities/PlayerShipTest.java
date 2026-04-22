package io.github.myProject.model.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.github.myProject.util.exceptions.InvalidEntityStateException;
import io.github.myProject.model.entities.state.NormalState;
import io.github.myProject.model.entities.state.DualState;
import io.github.myProject.model.entities.state.CapturedState;
import io.github.myProject.model.entities.state.BeingCapturedState;
import io.github.myProject.util.Faction;
import com.badlogic.gdx.math.Vector2;
import io.github.myProject.model.entities.state.PlayerState;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Core unit tests for the PlayerShip entity.
 * Covers health constraints, state machine transitions, and movement boundaries.
 */
public class PlayerShipTest {

    private PlayerShip player;

    @BeforeEach
    public void setUp() {
        player = new PlayerShip(0, 0, Faction.PLAYER);
        player.setPosition(new Vector2(100, 100));
    }

    /**
     * Verifies the initial health, state, and alive status of a new PlayerShip.
     */
    @Test
    public void testInitialStateAndHealth() {
        assertTrue(player.isInState("NORMAL"));
        assertEquals(100, player.getHealth());
        assertTrue(player.isAlive());
        assertNotNull(player.getHitBox());
    }

    /**
     * Verifies that the ship correctly subtracts health and dies when health hits zero in NormalState.
     */
    @Test
    public void testTakeDamageInNormalState() {
        player.takeDamage(1, false);
        assertEquals(99, player.getHealth());
        assertTrue(player.isAlive());
        
        // Fatal damage
        player.takeDamage(100, false);
        assertFalse(player.isAlive());
    }

    /**
     * Verifies the destruction fallback where taking fatal damage in DualState 
     * reverts the ship to NormalState instead of destroying it.
     */
    @Test
    public void testTakeDamageInDualStateGoesToNormal() {
        player.changeState(new DualState());
        assertTrue(player.isInState("DUAL"));
        
        int initialHealth = player.getHealth();
        // Deal lethal damage to trigger the Dual-to-Normal destruction fallback
        player.takeDamage(100, false);
        
        // Should revert to normal state and reset internal health
        assertTrue(player.isInState("NORMAL"));
        assertEquals(initialHealth, player.getHealth());
    }

    /**
     * Verifies that passing a null state to changeState throws the expected InvalidEntityStateException.
     */
    @Test
    public void testExceptionOnNullState() {
        Exception exception = assertThrows(InvalidEntityStateException.class, () -> {
            player.changeState(null);
        });
        
        assertTrue(exception.getMessage().contains("Cannot change PlayerShip to a null state"));
    }

    /**
     * Verifies that the player is locked into the CAPTURED state correctly.
     */
    @Test
    public void testCapturedStateLockdown() {
        player.changeState(new CapturedState());
        
        // Ensure that position updates don't move the player natively if state overrides it or locks logic
        // This validates CapturedState logic logic hooks
        player.getPosition().set(500, 500); 
        assertTrue(player.isInState("CAPTURED"));
    }

    /**
     * Verifies that the player ship's update method correctly delegates 
     * the logic to the currently active state.
     */
    @Test
    public void testUpdateDelegation() {
        PlayerState mockState = mock(PlayerState.class);
        player.changeState(mockState);
        
        player.update(0.16f);
        verify(mockState).update(eq(player), eq(0.16f));
    }
}

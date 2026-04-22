package io.github.myProject.model.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

import io.github.myProject.util.Faction;
import io.github.myProject.model.entities.state.*;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.effects.GameEffect;

import io.github.myProject.model.effects.Projectile;
import io.github.myProject.model.physics.CollisionMediator;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.util.GameConfig;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Exhaustive tests for PlayerShip state logic.
 * Covers Normal, Dual, Captured, and BeingCaptured states using Mockito for dependencies.
 */
public class StateTest {

    private PlayerShip player;
    private EffectCreator mockEffectCreator;
    private EntityManager mockEntityManager;
    private GameEffect mockEffect;

    @BeforeEach
    public void setUp() {
        player = new PlayerShip(100, 100, Faction.PLAYER);
        mockEffectCreator = mock(EffectCreator.class);
        mockEntityManager = mock(EntityManager.class);
        mockEffect = mock(GameEffect.class);
        when(mockEffectCreator.create(anyString(), anyFloat(), anyFloat())).thenReturn(mockEffect);
    }

    /**
     * Verifies that NormalState allows firing single projectiles and handles boundary movement.
     */
    @Test
    public void testNormalStateLogic() {
        assertTrue(player.isInState("NORMAL"));
        
        // Move bounds checking
        player.move(-1, 20.0f); // Fast move left, should clamp to 0
        assertEquals(0f, player.getPosition().x, 10.0f);
        
        // Fire logic
        player.fire(mockEffectCreator, mockEntityManager, "PlasmaBolt", 0, 0);
        verify(mockEffectCreator).create(eq("PlasmaBolt"), anyFloat(), anyFloat());
        verify(mockEntityManager).addEffect(mockEffect);
    }

    /**
     * Verifies that DualState triggers two simultaneous firing calls.
     */
    @Test
    public void testDualStateLogic() {
        player.changeState(new DualState());
        assertTrue(player.isInState("DUAL"));
        
        // Fire logic for dual shoots 2 lasers
        player.fire(mockEffectCreator, mockEntityManager, "PlasmaBolt", 0, 0);
        verify(mockEffectCreator, times(2)).create(anyString(), anyFloat(), anyFloat());
        verify(mockEntityManager, times(2)).addEffect(mockEffect);
    }

    /**
     * Verifies that CapturedState disables firing and makes the ship invulnerable to damage.
     */
    @Test
    public void testCapturedStateLogic() {
        player.changeState(new CapturedState());
        
        // Captured state firing does absolutely nothing
        player.fire(mockEffectCreator, mockEntityManager, "PlasmaBolt", 0, 0);
        verify(mockEffectCreator, never()).create(anyString(), anyFloat(), anyFloat());
        verify(mockEntityManager, never()).addEffect(any());

        // Captured state taking damage should apply the destruction natively... wait! It's invulnerable!
        player.takeDamage(100);
        assertTrue(player.isAlive());
        assertEquals(100, player.getHealth());

        // move should do nothing
        float x = player.getPosition().x;
        player.move(1.0f, 0.1f);
        assertEquals(x, player.getPosition().x);

        // collision should do nothing
        player.onCollision(mock(GameEntity.class));

        assertEquals("CAPTURED", player.getStateType());
    }

    /**
     * Verifies that BeingCapturedState disables player-controlled movement and firing.
     */
    @Test
    public void testBeingCapturedStateLogic() {
        player.changeState(new BeingCapturedState());
        
        // Moving should do nothing internally, it relies on Tractor beam pulling it
        float originalX = player.getPosition().x;
        player.move(1, 10.0f);
        assertEquals(originalX, player.getPosition().x);
        
        // Firing should do nothing
        player.fire(mockEffectCreator, mockEntityManager, "PlasmaBolt", 0, 0);
        verify(mockEffectCreator, never()).create(anyString(), anyFloat(), anyFloat());
    }

    /**
     * Verifies that all states correctly synchronize the ship's position and 
     * hitbox dimensions (specifically testing the wider Dual hitbox).
     */
    @Test
    public void testSpatialSync() {
        // Normal State
        player.update(0.1f);
        assertEquals(GameConfig.PLAYER_WIDTH, player.getHitBox().width);
        
        // Dual State (Double Width)
        player.changeState(new DualState());
        player.update(0.1f);
        assertEquals(GameConfig.PLAYER_WIDTH * 2, player.getHitBox().width);
        
        // Being Captured / Captured (Normal Width)
        player.changeState(new BeingCapturedState());
        player.update(0.1f);
        assertEquals(GameConfig.PLAYER_WIDTH, player.getHitBox().width);
    }

    /**
     * Verifies damage branching logic, including negative value rejection 
     * and DualState extra-life logic.
     */
    @Test
    public void testDamageLogicBranches() {
        // 1. Negative damage (NormalState)
        player.takeDamage(-50);
        assertEquals(100, player.getHealth());
        
        // 2. Fatal damage in DualState (Should revert to Normal)
        player.changeState(new DualState());
        player.takeDamage(500); 
        assertTrue(player.isInState("NORMAL"));
        assertEquals(100, player.getHealth());
        assertTrue(player.isAlive());
        
        // 3. Fatal damage in NormalState (Should die)
        player.takeDamage(500);
        assertFalse(player.isAlive());
    }

    /**
     * Verifies that Normal and Dual states correctly notify the mediator 
     * about physical impacts with enemies.
     */
    @Test
    public void testCollisionMediation() {
        CollisionMediator mockMediator = mock(CollisionMediator.class);
        player.setMediator(mockMediator);
        EnemyShip mockEnemy = mock(EnemyShip.class);
        
        // Normal collision
        player.onCollision(mockEnemy);
        verify(mockMediator).notify(player, "PHYSICAL_IMPACT", mockEnemy);
        
        // Dual collision
        player.changeState(new DualState());
        player.onCollision(mockEnemy);
        verify(mockMediator, times(2)).notify(eq(player), eq("PHYSICAL_IMPACT"), eq(mockEnemy));
    }

    /**
     * Verifies that fire() correctly sets the owner faction on effects that 
     * implement the Projectile interface.
     */
    @Test
    public void testFiringFactionSync() {
        Projectile mockProjectile = mock(Projectile.class);
        // mockEffectCreator is already mocked to return mockEffect. 
        // Let's override it to return our mockProjectile.
        when(mockEffectCreator.create(anyString(), anyFloat(), anyFloat())).thenReturn((GameEffect)mockProjectile);
        
        player.fire(mockEffectCreator, mockEntityManager, "PlasmaBolt", 0, 0);
        verify(mockProjectile).setOwnerFaction(player.getFaction());
        
        // Dual firing
        player.changeState(new DualState());
        player.fire(mockEffectCreator, mockEntityManager, "PlasmaBolt", 0, 0);
        verify(mockProjectile, times(3)).setOwnerFaction(player.getFaction()); // 1 (Normal) + 2 (Dual)
    }

    /**
     * Verifies that movement clamping correctly adjusts for the wider dual footprint.
     */
    @Test
    public void testComplexMoveClamping() {
        player.changeState(new DualState());
        // Move far right. Range should be [0, WORLD_WIDTH - 2*PLAYER_WIDTH]
        player.move(1.0f, 10.0f); // Fast move right
        
        float maxExpectedX = GameConfig.WORLD_WIDTH - (GameConfig.PLAYER_WIDTH * 2);
        assertEquals(maxExpectedX, player.getPosition().x, 1.0f);
    }
}

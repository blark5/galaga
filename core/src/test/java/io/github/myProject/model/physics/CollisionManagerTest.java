package io.github.myProject.model.physics;

import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.effects.AreaEffect;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.util.Registry;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.state.NormalState;
import io.github.myProject.util.Faction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation for {@link CollisionManager}.
 * Covers mediator notifications and spatial resolution for projectiles and entities.
 */
class CollisionManagerTest {
    private CollisionManager collisionManager;
    private Registry<GameEntity> entities;
    private Registry<GameEffect> effects;

    @BeforeEach
    void setUp() {
        collisionManager = new CollisionManager();
        entities = new Registry<>();
        effects = new Registry<>();
    }

    /**
     * Verifies that DEAL_DAMAGE events correctly apply damage to spaceships.
     */
    @Test
    void testNotifyDealDamage() {
        // Mock a projectile with 10 damage and a crit
        Projectile mockProj = mock(Projectile.class);
        when(mockProj.getDamage()).thenReturn(10f);
        when(mockProj.isCritical()).thenReturn(true);
        
        PlayerShip mockPlayer = mock(PlayerShip.class);
        
        collisionManager.notify(mockProj, "DEAL_DAMAGE", mockPlayer);
        
        // Player should take 10 damage with crit enabled
        verify(mockPlayer).takeDamage(10, true);
    }

    /**
     * Verifies that PHYSICAL_IMPACT handles flat player damage.
     */
    @Test
    void testNotifyPhysicalImpact() {
        PlayerShip player = mock(PlayerShip.class);
        Bee bee = new Bee(0, 0);
        
        collisionManager.notify(player, "PHYSICAL_IMPACT", bee);
        
        // Player should take standard impact damage (50)
        verify(player).takeDamage(50);
    }

    /**
     * Verifies the Tractor Beam sequence: state change and prize assignment.
     */
    @Test
    void testNotifyTractorBeam() {
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        player.changeState(new NormalState());
        
        Boss boss = new Boss(0, 0);
        GameEffect beamEffect = mock(GameEffect.class);
        when(beamEffect.getOwnerEntity()).thenReturn(boss);
        
        collisionManager.notify(beamEffect, "TRACTOR_BEAM_HIT", player);
        
        // Player should be transitioning to BEING_CAPTURED
        assertTrue(player.isInState("BEING_CAPTURED"));
        // Boss should have the player as his prize
        assertEquals(player, boss.getCapturedPrize());
    }

    /**
     * Verifies that projectiles resolve hits correctly and unregister on impact.
     */
    @Test
    void testResolveProjectileCollision() {
        // 1. Setup an overlapping projectile and enemy
        class MockProjectile extends Projectile {
            public MockProjectile() { super(100, 100, 10); }
            @Override public void applyEffect(GameEntity target) {}
            @Override public void move(float delta) {}
        }
        MockProjectile proj = new MockProjectile();
        proj.setOwnerFaction(Faction.PLAYER);
        proj.getHitBox().set(100, 100, 10, 10);
        
        Bee target = new Bee(100, 100);
        target.getHitBox().set(100, 100, 10, 10);
        
        effects.register(proj);
        entities.register(target);
        
        // 2. Resolve
        collisionManager.resolve(entities, effects);
        
        // 3. Projectile should be unregistered (not piercing)
        assertFalse(effects.getItems().contains(proj, true));
        assertTrue(proj.hasHit(target));
    }

    /**
     * Verifies AreaEffect resolution.
     */
    @Test
    void testResolveAreaEffect() {
        AreaEffect mockAE = mock(AreaEffect.class);
        when(mockAE.getOwnerFaction()).thenReturn(Faction.PLAYER);
        
        Bee enemy = new Bee(0, 0);
        when(mockAE.isInside(enemy)).thenReturn(true);
        
        effects.register((GameEffect) mockAE);
        entities.register(enemy);
        
        collisionManager.resolve(entities, effects);
        
        verify(mockAE).applyEffect(enemy);
    }

    /**
     * Verifies that captured players are excluded from physical impacts to prevent "jitter".
     */
    @Test
    void testResolveAbductionProtection() {
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        player.changeState(new io.github.myProject.model.entities.state.BeingCapturedState());
        player.getHitBox().set(0, 0, 10, 10);
        
        Bee enemy = new Bee(0, 0);
        enemy.getHitBox().set(0, 0, 10, 10);
        
        entities.register(player);
        entities.register(enemy);
        
        collisionManager.resolve(entities, effects);
        
        // If logic is correct, the ships should NOT have hit each other because player is BEING_CAPTURED
        // We check this by verifying no entity_hit event was fired (CollisionManager is a publisher)
        // Wait, easiest way is to mock an observer
        io.github.myProject.util.events.GameObserver mockObserver = mock(io.github.myProject.util.events.GameObserver.class);
        collisionManager.addObserver(mockObserver);
        
        collisionManager.resolve(entities, effects);
        verify(mockObserver, never()).update(any(), anyString());
    }

    /**
     * Verifies the CAPTURE_DRAG_COMPLETE event.
     */
    @Test
    void testNotifyDragComplete() {
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        player.changeState(new io.github.myProject.model.entities.state.BeingCapturedState());
        
        collisionManager.notify(null, "CAPTURE_DRAG_COMPLETE", player);
        
        assertTrue(player.isInState("CAPTURED"));
    }
}

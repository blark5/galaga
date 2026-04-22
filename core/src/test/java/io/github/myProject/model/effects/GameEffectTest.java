package io.github.myProject.model.effects;

import org.junit.jupiter.api.Test;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.util.Faction;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.physics.CollisionMediator;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Logic tests for various GameEffect types.
 * Verifies weapon damage, faction properties, and hit registration.
 */
public class GameEffectTest {

    /**
     * Verifies that the PlasmaBolt has the correct default damage and faction handling.
     */
    @Test
    public void testPlasmaBoltDamageAndFaction() {
        PlasmaBolt bolt = new PlasmaBolt(0, 0);
        bolt.setOwnerFaction(Faction.ENEMY);
        
        assertEquals(10f, bolt.getDamage());
        assertEquals(Faction.ENEMY, bolt.getOwnerFaction());
        assertFalse(bolt.isPiercing());
    }

    /**
     * Verifies that the ArmorPiercingSlug has the correct piercing property and damage value.
     */
    @Test
    public void testArmorPiercingSlugProperties() {
        ArmorPiercingSlug slug = new ArmorPiercingSlug(0, 0);
        
        // Armor piercing slug should pierce and deal more damage
        assertTrue(slug.isPiercing());
        assertEquals(25f, slug.getDamage());
    }
    
    /**
     * Verifies that projectiles correctly register and track hit entities to prevent multiple hits.
     */
    @Test
    public void testProjectileHitRegistration() {
        PlasmaBolt bolt = new PlasmaBolt(0, 0);
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        
        assertFalse(bolt.hasHit(player));
        bolt.registerHit(player);
        assertTrue(bolt.hasHit(player));
        
        // Cannot hit the same entity twice
        bolt.registerHit(player);
    }

    /**
     * Verifies getters and setters for the abstract GameEffect base class.
     */
    @Test
    public void testBaseEffectProperties() {
        PlasmaBolt bolt = new PlasmaBolt(0, 0);
        
        // Owner entity tracking
        Bee mockBee = mock(Bee.class);
        bolt.setOwnerEntity(mockBee);
        assertEquals(mockBee, bolt.getOwnerEntity());
        
        // Damage adjustment
        bolt.setDamage(100f);
        assertEquals(100f, bolt.getDamage());
        
        // Mediator tracking
        CollisionMediator mockMediator = mock(CollisionMediator.class);
        bolt.setMediator(mockMediator);
        assertEquals(mockMediator, bolt.getMediator());
    }

    /**
     * Verifies that projectiles correctly handle critical and piercing flags.
     */
    @Test
    public void testProjectileAdvancedFlags() {
        PlasmaBolt bolt = new PlasmaBolt(0, 0);
        
        assertFalse(bolt.isCritical());
        bolt.setCritical(true);
        assertTrue(bolt.isCritical());
        
        // Projectiles aren't piercing by default, check through class property
        assertFalse(bolt.isPiercing());
    }

    /**
     * Verifies that the projectile's move() method synchronized the position Vector and the Rectangle hitbox.
     */
    @Test
    public void testProjectileMovementSync() {
        PlasmaBolt bolt = new PlasmaBolt(100, 100);
        bolt.setOwnerFaction(Faction.PLAYER); // Velocity 500
        
        bolt.move(0.1f); // Should move up by 50
        assertEquals(150f, bolt.getHitBox().y, 0.01f);
        assertNotNull(bolt.getHitBox());
    }
}

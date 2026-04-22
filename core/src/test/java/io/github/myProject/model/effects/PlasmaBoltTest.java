package io.github.myProject.model.effects;

import io.github.myProject.model.effects.PlasmaBolt;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.util.Faction;
import io.github.myProject.model.physics.CollisionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for PlasmaBolt-specific projectile logic.
 * Validates damage values, faction-based velocity, and movement logic.
 */
public class PlasmaBoltTest {

    private PlasmaBolt plasmaBolt;

    @BeforeEach
    public void setUp() {
        plasmaBolt = new PlasmaBolt(0, 0);
    }

    /**
     * Verifies that the PlasmaBolt correctly applies its base 10 damage via a mediator.
     */
    @Test
    public void testApplyingDamage() {
        PlayerShip target = new PlayerShip(0, 0, Faction.PLAYER);
        CollisionManager mediator = new CollisionManager();
        plasmaBolt.setMediator(mediator);
        int initialHealth = target.getHealth();
        
        plasmaBolt.applyEffect(target);
        
        assertEquals(initialHealth - 10, target.getHealth(), "PlasmaBolt should apply 10 damage to the target.");
    }

    /**
     * Verifies that the projectile moves upwards correctly when owned by the Player faction.
     */
    @Test
    public void testSettingOwnerFactionPlayerCheckingVelocity() {
        plasmaBolt.setOwnerFaction(Faction.PLAYER);
        plasmaBolt.move(1.0f); 
        
        assertEquals(500.0f, plasmaBolt.getHitBox().y, 0.01f, "Velocity for PLAYER faction should be 500f.");
    }

    /**
     * Verifies that the projectile moves downwards correctly when owned by the Enemy faction.
     */
    @Test
    public void testSettingOwnerFactionEnemyCheckingVelocity() {
        plasmaBolt.setOwnerFaction(Faction.ENEMY);
        plasmaBolt.move(1.0f); 
        
        assertEquals(-300.0f, plasmaBolt.getHitBox().y, 0.01f, "Velocity for ENEMY faction should be -300f.");
    }
}

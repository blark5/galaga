package io.github.myProject.tests;

import io.github.myProject.model.effects.PlasmaBolt;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.util.Faction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlasmaBoltTest {

    private PlasmaBolt plasmaBolt;

    @BeforeEach
    public void setUp() {
        plasmaBolt = new PlasmaBolt(0, 0);
    }

    @Test
    public void testApplyingDamage() {
        PlayerShip target = new PlayerShip(0, 0, Faction.PLAYER);
        int initialHealth = target.getHealth();
        
        plasmaBolt.applyEffect(target);
        
        assertEquals(initialHealth - 10, target.getHealth(), "PlasmaBolt should apply 10 damage to the target.");
    }

    @Test
    public void testSettingOwnerFactionPlayerCheckingVelocity() {
        plasmaBolt.setOwnerFaction(Faction.PLAYER);
        plasmaBolt.move(1.0f); 
        
        assertEquals(500.0f, plasmaBolt.getHitBox().y, 0.01f, "Velocity for PLAYER faction should be 500f.");
    }

    @Test
    public void testSettingOwnerFactionEnemyCheckingVelocity() {
        plasmaBolt.setOwnerFaction(Faction.ENEMY);
        plasmaBolt.move(1.0f); 
        
        assertEquals(-300.0f, plasmaBolt.getHitBox().y, 0.01f, "Velocity for ENEMY faction should be -300f.");
    }
}

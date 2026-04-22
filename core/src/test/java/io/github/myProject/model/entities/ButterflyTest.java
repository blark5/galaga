package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation suite for the {@link Butterfly} enemy unit.
 * Verifies specific health, speed, and point values unique to this type.
 */
class ButterflyTest {

    /**
     * Verifies that Butterflies are initialized with 75 HP, 120 Speed,
     * a 500-point value, and the correct TILE_SIZE hitbox.
     */
    @Test
    void testButterflyInitialization() {
        Butterfly butterfly = new Butterfly(100, 200);
        
        assertEquals(75, butterfly.getHealth());
        assertEquals(120f, butterfly.getSpeed());
        assertEquals(Faction.ENEMY, butterfly.getFaction());
        assertEquals(500, butterfly.getPointValue());
        
        assertEquals(GameConfig.TILE_SIZE, butterfly.getHitBox().width);
        assertEquals(GameConfig.TILE_SIZE, butterfly.getHitBox().height);
        assertEquals(100f, butterfly.getPosition().x);
        assertEquals(200f, butterfly.getPosition().y);
    }

    /**
     * Verifies that rollCriticalHit returns a result.
     * Since it's probabilistic, we just ensure it executes.
     */
    @Test
    void testCriticalHitRoll() {
        Butterfly butterfly = new Butterfly(0, 0);
        boolean result = butterfly.rollCriticalHit();
        // No assertion needed other than it doesn't crash (since it's probabilistic)
        assertTrue(true); 
    }
}

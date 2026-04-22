package io.github.myProject.model.physics;

import org.junit.jupiter.api.Test;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.util.Faction;
import com.badlogic.gdx.math.Vector2;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for collision detection math using Rectangle-based hitboxes.
 * Verifies overlap detection between player and enemy entities.
 */
public class HitBoxTest {

    /**
     * Verifies that overlapping HitBoxes correctly trigger a positive intersection.
     */
    @Test
    public void testHitBoxOverlap() {
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        player.setPosition(new Vector2(100, 100));
        // Force update the hitbox bounds natively to be sure
        player.getHitBox().set(100, 100, 32, 32); 

        Bee bee = new Bee(0, 0);
        bee.setPosition(new Vector2(110, 110));
        bee.getHitBox().set(110, 110, 32, 32);

        // They are overlapping
        assertTrue(player.getHitBox().overlaps(bee.getHitBox()));
    }

    /**
     * Verifies that hitboxes correctly detect when they are NOT overlapping.
     */
    @Test
    public void testHitBoxNoOverlap() {
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        player.setPosition(new Vector2(100, 100));
        player.getHitBox().set(100, 100, 32, 32); 

        Bee bee = new Bee(0, 0);
        bee.setPosition(new Vector2(500, 500));
        bee.getHitBox().set(500, 500, 32, 32);

        // They are not overlapping
        assertFalse(player.getHitBox().overlaps(bee.getHitBox()));
    }
}

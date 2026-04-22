package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import org.junit.jupiter.api.Test;
import io.github.myProject.model.physics.CollisionMediator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import com.badlogic.gdx.math.Vector2;

/**
 * Validation for the base {@link SpaceShip} class using a concrete anonymous subclass.
 * Covers shared combat logic like damage processing and status tracking.
 */
class SpaceShipTest {
    /**
     * Verifies that the takeDamage method correctly reduces health, handles critical hits, 
     * and manages the death state of the ship.
     */
    @Test
    void testDamageProcessing() {
        SpaceShip ship = new SpaceShip(0, 0, Faction.PLAYER, 100, 200f) {
            @Override public void update(float delta) {}
        };

        // Test normal damage
        ship.takeDamage(30);
        assertEquals(70, ship.getHealth());
        assertTrue(ship.isAlive());

        // Test critical damage (overload)
        ship.takeDamage(20, true); // 20 * 2 = 40
        assertEquals(30, ship.getHealth());
        
        // Test negative damage (should be ignored)
        ship.takeDamage(-50);
        assertEquals(30, ship.getHealth());

        // Test fatal damage
        ship.takeDamage(100);
        assertEquals(0, ship.getHealth());
        assertFalse(ship.isAlive());
    }
    /**
     * Verifies that the setters and getters for health and speed function correctly.
     */
    @Test
    void testSettersAndGetters() {
        SpaceShip ship = new SpaceShip(0, 0, Faction.ENEMY, 10, 10f) {
            @Override public void update(float delta) {}
        };
        ship.setHealth(50);
        ship.setSpeed(150f);
        assertEquals(50, ship.getHealth());
        assertEquals(150f, ship.getSpeed());
    }
}

/**
 * Validation for the root {@link GameEntity} class.
 * Ensures spatial tracking and mediator registration work correctly for all entities.
 */
class GameEntityTest {
    @Test
    void testBaseFunctionality() {
        GameEntity entity = new GameEntity(10, 20, Faction.ENEMY) {
            @Override public void update(float delta) {}
        };
        
        assertEquals(10, entity.getPosition().x);
        assertEquals(Faction.ENEMY, entity.getFaction());
        
        CollisionMediator mockMediator =   mock(CollisionMediator.class);
        entity.setMediator(mockMediator);
        assertEquals(mockMediator, entity.getMediator());
        
        Vector2 newPos = new Vector2(100, 200);
        entity.setPosition(newPos);
        assertEquals(newPos, entity.getPosition());
    }
}

package io.github.myProject.tests;

import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.util.Faction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerShipTest {

    private PlayerShip playerShip;

    @BeforeEach
    public void setUp() {
        // Initial health is 100
        playerShip = new PlayerShip(0, 0, Faction.PLAYER);
    }

    @Test
    public void testTakingDamage() {
        int initialHealth = playerShip.getHealth();
        int damage = 30;
        
        playerShip.takeDamage(damage);
        
        assertEquals(initialHealth - damage, playerShip.getHealth(), "Health should be correctly subtracted");
        assertTrue(playerShip.isAlive(), "Player should be alive, after taking little damage");
    }

    @Test
    public void testTakingLethalDamageAndDied() {
        playerShip.takeDamage(60);
        assertTrue(playerShip.isAlive(), "PlayerShip should be alive after first hit");
        
        // 2nd taking damage that is lethal
        playerShip.takeDamage(460 );
        
        assertEquals(0, playerShip.getHealth(), "Health should not drop below 0");
        assertFalse(playerShip.isAlive(), "PlayerShip should be dead after health drops to 0 or below");
    }
}

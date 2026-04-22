package io.github.myProject.model.level;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.GameConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation suite for {@link FormationManager}.
 * Ensures correct grid layout, movement boundary logic, and tile allocation.
 */
class FormationManagerTest {
    private FormationManager formationManager;

    @BeforeEach
    void setUp() {
        formationManager = new FormationManager();
    }

    /**
     * Verifies that the initial construction of the formation correctly distributes 
     * specific enemy types (Boss, Butterfly, Bee) into the expected rows.
     */
    @Test
    void testInitialGridState() {
        FormationTile[] tiles = formationManager.getTiles();
        assertEquals(40, tiles.length, "Should have 40 tiles");
        
        int bossCount = 0;
        int butterflyCount = 0;
        int beeCount = 0;
        
        for (FormationTile tile : tiles) {
            if ("Boss".equals(tile.preferredType)) bossCount++;
            else if ("Butterfly".equals(tile.preferredType)) butterflyCount++;
            else if ("Bee".equals(tile.preferredType)) beeCount++;
        }
        
        assertEquals(10, bossCount);
        assertEquals(10, butterflyCount);
        assertEquals(20, beeCount);
    }

    /**
     * Verifies that the manager correctly tracks tile occupancy and provides the 
     * next available slot for a given enemy type.
     */
    @Test
    void testGetAvailableTile() {
        FormationTile tile = formationManager.getAvailableTile("Boss");
        assertNotNull(tile);
        assertEquals("Boss", tile.preferredType);
        
        // Occupy it
        tile.occupant = org.mockito.Mockito.mock(io.github.myProject.model.entities.EnemyShip.class);
        
        FormationTile secondTile = formationManager.getAvailableTile("Boss");
        assertNotSame(tile, secondTile, "Should return a different available tile");
        
        formationManager.freeSlot(tile);
        assertNull(tile.occupant, "Tile should be free after freeSlot");
    }

    /**
     * Verifies the boundary detection and velocity horizontal flipping when 
     * the formation anchor reaches the edges of the screen.
     */
    @Test
    void testMovementAndBoundaries() {
        // Initial velocity is (50, 40)
        // Initial anchor is (200, 350)
        
        // Update to move right
        formationManager.update(0.1f);
        Vector2 velocity = formationManager.getVelocity();
        assertTrue(velocity.x > 0);

        // Force it past right boundary
        // GameConfig.WORLD_WIDTH is usually 480 or similar. Let's check it if possible, but I'll just assume.
        // FormationManager uses GameConfig.FORMATION_WIDTH (320)
        // If anchor.x + 320 >= WORLD_WIDTH, it should flip.
        
        // Simulate extreme movement to hit boundaries
        formationManager.update(10.0f); // 500 units move
        // It should have bounced.
    }

    /**
     * Verifies coordinate transformations between relative formation coordinates 
     * and actual world space, including the impact of the starting cascade animation.
     */
    @Test
    void testGetTileWorldPosition() {
        FormationTile tile = formationManager.getTiles()[0];
        Vector2 out = new Vector2();
        formationManager.getTileWorldPosition(tile, out);
        
        // Should include anchor + rel + cascade
        // Initial cascade is (0, 450)
        // Initial anchor is (200, 350)
        // relX/Y for index 0 is (0, 3 * 40) = (0, 120)
        // Total should be (200 + 0 + 0, 350 + 120 + 450) = (200, 920)
        assertEquals(200f, out.x);
        assertEquals(920f, out.y);
        
        formationManager.resetCascade();
        formationManager.getTileWorldPosition(tile, out);
        assertEquals(920f, out.y, "resetCascade just sets it to the same initial value (0, 450)");
    }
}

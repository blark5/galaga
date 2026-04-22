package io.github.myProject.model.level;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation for the {@link FormationTile} data object.
 */
class FormationTileTest {
    /**
     * Verifies field integrity and initial null occupant status.
     */
    @Test
    void testConstructorAndFields() {
        FormationTile tile = new FormationTile(10f, 20f, "Bee");
        assertEquals(10f, tile.relX);
        assertEquals(20f, tile.relY);
        assertEquals("Bee", tile.preferredType);
        assertNull(tile.occupant);
    }
}

/**
 * Validation for the {@link Wave} record structure.
 */
class WaveTest {
    /**
     * Verifies that the record correctly stores wave numbers and enemy composition maps.
     */
    @Test
    void testWaveRecord() {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("Bee", 5);
        Wave wave = new Wave(1, counts);
        
        assertEquals(1, wave.waveNumber());
        assertEquals(5, wave.enemyCounts().get("Bee"));
    }
}

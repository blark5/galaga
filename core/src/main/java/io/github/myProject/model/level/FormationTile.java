package io.github.myProject.model.level;

import io.github.myProject.model.entities.EnemyShip;

/**
 * Represents a designated slot in the enemy formation grid.
 * Positions are defined relative to the formation's anchor point.
 */
public class FormationTile {
    /** Horizontal offset from the formation anchor */
    public final float relX; 
    
    /** Vertical offset from the formation anchor */
    public final float relY;
    
    /** The class name of the enemy type intended for this slot */
    public final String preferredType;
    
    /** The specific EnemyShip currently assigned or moving to this tile. 
     * Can be null if the slot is currently available. */
    public EnemyShip occupant;

    /**
     * Constructs a tile with fixed relative coordinates.
     * @param relX Offset X.
     * @param relY Offset Y.
     * @param type Required enemy type name.
     */
    public FormationTile(float relX, float relY, String type) {
        this.relX = relX;
        this.relY = relY;
        this.preferredType = type;
    }
}
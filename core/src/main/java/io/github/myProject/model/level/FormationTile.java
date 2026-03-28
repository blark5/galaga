// io/github/myProject/model/entities/FormationTile.java
package io.github.myProject.model.level;

import io.github.myProject.model.entities.EnemyShip;

/**
 * Specific slot in the formation grid, the position is  relative to the anchor point.
 */
public class FormationTile {
    public final float relX, relY;
    public final String preferredType;
    public EnemyShip occupant;

    public FormationTile(float relX, float relY, String type) {
        this.relX = relX;
        this.relY = relY;
        this.preferredType = type;
    }
}
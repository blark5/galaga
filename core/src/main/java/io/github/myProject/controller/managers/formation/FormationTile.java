// io/github/myProject/model/entities/FormationTile.java
package io.github.myProject.controller.managers.formation;

import io.github.myProject.model.entities.EnemyShip;

/**
 * Represents a specific slot in the formation grid.
 * The position is defined relative to the FormationManager's anchor point.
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
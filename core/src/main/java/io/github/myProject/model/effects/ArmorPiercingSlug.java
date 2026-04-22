package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import java.util.HashSet;
import java.util.Set;

/**
 * A heavy-duty projectile that travels faster and deals more damage than a PlasmaBolt.
 * Marked as piercing, meaning it can hit multiple targets in its path without 
 * being destroyed on the first impact.
 */
public class ArmorPiercingSlug extends Projectile {
    /** Internal set to prevent the same entity being hit multiple times by one piercing slug. */
    private final Set<GameEntity> hitEntities = new HashSet<>();

    /**
     * Constructs an armor-piercing slug.
     * Base damage is set to 25.
     * @param x Spawn horizontal coordinate.
     * @param y Spawn vertical coordinate.
     */
    public ArmorPiercingSlug(float x, float y) {
        super(x, y, 25f);
        this.isPiercing = true;
    }
    
    @Override
    public void setOwnerFaction(io.github.myProject.util.Faction faction) {
        super.setOwnerFaction(faction);
        this.velocityY = (faction == io.github.myProject.util.Faction.PLAYER) ? 800f : -700f; // Much faster
    }

    /**
     * Applies damage to a target if it has not already been struck by this projectile instance.
     * Required override to support piercing multi-hit logic.
     * @param target The entity in the slug's path.
     */
    @Override
    public void applyEffect(GameEntity target){
        if (!hitEntities.contains(target)) {
            if (this.mediator != null) {
                this.mediator.notify(this, "DEAL_DAMAGE", target);
            }
            hitEntities.add(target);
        }
    }
}

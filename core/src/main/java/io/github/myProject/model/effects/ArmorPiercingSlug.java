package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import java.util.HashSet;
import java.util.Set;

public class ArmorPiercingSlug extends Projectile {
    private final Set<GameEntity> hitEntities = new HashSet<>();

    public ArmorPiercingSlug(float x, float y) {
        super(x, y, 25f);
        this.isPiercing = true;
    }
    
    @Override
    public void setOwnerFaction(io.github.myProject.util.Faction faction) {
        super.setOwnerFaction(faction);
        this.velocityY = (faction == io.github.myProject.util.Faction.PLAYER) ? 800f : -700f; // Much faster
    }

    @Override
    public void applyEffect(GameEntity target){
        if (!hitEntities.contains(target)) {
            if (target instanceof io.github.myProject.model.entities.SpaceShip) {
                ((io.github.myProject.model.entities.SpaceShip) target).takeDamage((int) this.damage, this.isCritical);
            }
            hitEntities.add(target);
        }
    }
}

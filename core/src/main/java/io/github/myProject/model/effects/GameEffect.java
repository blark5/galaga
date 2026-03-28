package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.util.Faction;

public abstract class GameEffect {
    protected float damage;
    protected Faction ownerFaction;

    public GameEffect(float damage) {
        this.damage = damage;
    }

    public void setOwnerFaction(Faction ownerFaction) {
        this.ownerFaction = ownerFaction;
    }

    public Faction getOwnerFaction() {
        return ownerFaction;
    }

    public abstract void applyEffect(GameEntity target);
}

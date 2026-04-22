package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.physics.CollisionMediator;
import io.github.myProject.util.Faction;

public abstract class GameEffect {
    protected float damage;
    protected Faction ownerFaction;
    protected GameEntity ownerEntity;
    protected CollisionMediator mediator;

    public GameEffect(float damage) {
        this.damage = damage;
    }

    public void setOwnerEntity(GameEntity entity) {
        this.ownerEntity = entity;
    }

    public GameEntity getOwnerEntity() {
        return ownerEntity;
    }

    public void setMediator(CollisionMediator mediator) {
        this.mediator = mediator;
    }

    public CollisionMediator getMediator() {
        return this.mediator;
    }

    public void setOwnerFaction(Faction ownerFaction) {
        this.ownerFaction = ownerFaction;
    }

    public Faction getOwnerFaction() {
        return ownerFaction;
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public abstract void applyEffect(GameEntity target);
}

package io.github.myProject.model.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.Faction;

public abstract class GameEntity {
    protected Faction faction;
    protected Vector2 position;
    protected Rectangle hitBox;
    private boolean isAlive;
    protected io.github.myProject.controller.managers.CollisionMediator mediator;

    public GameEntity(float x, float y, Faction faction) {
        this.position = new Vector2(x, y);
        this.hitBox = new Rectangle(x, y, 0, 0); // Size redefined by concrete subclass
        this.isAlive = true;
        this.faction = faction;
    }

    public void setMediator(io.github.myProject.controller.managers.CollisionMediator mediator) {
        this.mediator = mediator;
    }

    public io.github.myProject.controller.managers.CollisionMediator getMediator() {
        return this.mediator;
    }

    public abstract void update(float delta);

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public Vector2 getPosition() {
        return position;
    }

    public Rectangle getHitBox() {
        return hitBox;
    }
    public Faction getFaction(){
        return faction;
    }
    public void setPosition(Vector2 position) {
        this.position = position;
    }
}
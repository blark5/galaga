package io.github.myProject.model.effects;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.Faction;

import io.github.myProject.model.entities.GameEntity;
import java.util.Set;
import java.util.HashSet;

public abstract class Projectile extends GameEffect {
    protected float velocityY;
    protected Vector2 position;
    protected Rectangle hitBox;
    protected boolean isCritical = false;
    protected boolean isPiercing = false;
    protected Set<GameEntity> hitTargets = new HashSet<>();

    public Projectile(float x, float y, float damage) {
        super(damage);
        this.position = new Vector2(x, y);
        this.hitBox = new Rectangle(x, y, 16, 32);
    }
    
    public boolean hasHit(GameEntity target) { return hitTargets.contains(target); }
    public void registerHit(GameEntity target) { hitTargets.add(target); }
    
    public boolean isPiercing() {
        return isPiercing;
    }

    public void setCritical(boolean critical) {
        this.isCritical = critical;
    }

    public boolean isCritical() {
        return this.isCritical;
    }

    @Override
    public void setOwnerFaction(Faction faction) {
        super.setOwnerFaction(faction);
        this.velocityY = (faction == Faction.PLAYER) ? 500f : -300f;
    }

    public void move(float delta) {
        this.position.y += this.velocityY * delta;
        this.hitBox.setPosition(position.x, position.y);
    }
    
    public Rectangle getHitBox() {
        return hitBox;
    }
}

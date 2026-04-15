package io.github.myProject.model.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.physics.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;

import static io.github.myProject.util.GameConfig.PLAYER_HEIGHT;
import static io.github.myProject.util.GameConfig.PLAYER_WIDTH;

public class PlayerShip extends SpaceShip implements Collidable {
    public enum State {
        NORMAL, BEING_CAPTURED, CAPTURED, DUAL
    }
    
    private State state = State.NORMAL;

    public PlayerShip(float x, float y, Faction faction) {
        super(x, y, faction, 500, GameConfig.PLAYER_SPEED);
        this.hitBox = new Rectangle(x, y, PLAYER_WIDTH, PLAYER_HEIGHT);
    }

    @Override
    public void update(float delta) {
        if (state == State.DUAL) {
            this.hitBox.setSize(PLAYER_WIDTH * 2, PLAYER_HEIGHT);
        } else {
            this.hitBox.setSize(PLAYER_WIDTH, PLAYER_HEIGHT);
        }
        this.hitBox.setPosition(position.x, position.y);
    }

    public State getState() { return state; }
    public void setState(State state) { this.state = state; }

    @Override
    public void takeDamage(int amount) {
        if (state == State.DUAL) {
            this.state = State.NORMAL; // Just lose the second ship instead of dying
        } else {
            super.takeDamage(amount);
        }
    }


    @Override
    public Rectangle getHitBox() {
        return hitBox;
    }

    @Override
    public void onCollision(GameEntity other) {
        if (other instanceof EnemyShip) {
            this.takeDamage(50); 
        }
    }
    public void move (float direction, float delta) {
        if (state == State.CAPTURED || state == State.BEING_CAPTURED) return; // Locked out
        
        float nextX = this.position.x + (direction * GameConfig.PLAYER_SPEED * delta);
        float limitWidth = (state == State.DUAL) ? PLAYER_WIDTH * 2 : PLAYER_WIDTH;
        
        this.position.x = MathUtils.clamp( // so that we don't get ouside the borders
                nextX,
                0,
                GameConfig.WORLD_WIDTH - limitWidth
        );
    }
}
package io.github.myProject.model.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.physics.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;

import static io.github.myProject.util.GameConfig.PLAYER_HEIGHT;
import static io.github.myProject.util.GameConfig.PLAYER_WIDTH;

public class PlayerShip extends SpaceShip implements Collidable {

    public PlayerShip(float x, float y, Faction faction) {
        super(x, y, faction, 100, GameConfig.PLAYER_SPEED);
        this.hitBox = new Rectangle(x, y, PLAYER_WIDTH, PLAYER_HEIGHT);
    }

    @Override
    public void update(float delta) {
        this.hitBox.setPosition(position.x, position.y);
    }


    @Override
    public Rectangle getHitBox() {
        return hitBox;
    }

    @Override
    public void onCollision(GameEntity other) {
        // Logic for taking damage from enemies or projectiles
        if (other instanceof EnemyShip) {
            this.takeDamage(50);
        }
    }
    public void move (float direction, float delta) {
        float nextX = this.position.x + (direction * GameConfig.PLAYER_SPEED * delta);
        this.position.x = MathUtils.clamp( // so that we don't get ouside the borders
                nextX,
                0,
                GameConfig.WORLD_WIDTH - PLAYER_WIDTH
        );
    }
}
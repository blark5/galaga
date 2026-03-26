package io.github.myProject.model.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.myProject.model.Collidable;

public class Butterfly extends EnemyShip implements Collidable {
    private Texture texture;

    public Butterfly(float x, float y, Texture texture) {
        super(x, y, 75, 120f); // More health, faster speed than Bee
        this.texture = texture;
    }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y);
    }

    @Override
    public void fire() {
    }

    @Override
    public void onCollision(GameEntity other) {
        //sth
    }
}

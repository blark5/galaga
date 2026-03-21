package io.github.myProject.controller.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.entities.GameEntity;

public class EntityManager {
    private final Array<GameEntity> entities;
    public EntityManager() {
        this.entities = new Array<>();
    }
    public void update(float delta) {
        for (int i = entities.size - 1; i >= 0; i--) {
            GameEntity entity = entities.get(i);

            // Logic upd
            entity.update(delta);

            if (!entity.isAlive()) {
                entities.removeIndex(i);
            }
        }
    }
    public void render(SpriteBatch batch) {
        for (GameEntity entity : entities) {
            entity.render(batch);
        }
    }
    public void addEntity(GameEntity entity) {
        entities.add(entity);
    }



}

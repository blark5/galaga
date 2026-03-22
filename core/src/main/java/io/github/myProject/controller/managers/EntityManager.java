package io.github.myProject.controller.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.GameEntity;

import java.util.function.Predicate;

/**
 * Controller responsible for the lifecycle and coordination of all game objects.
 * Uses a reverse-loop strategy to ensure thread-safe removal of expired entities.
 */
public class EntityManager {
    //add logger later

    private final Array<GameEntity> entities;
    private final Array<GameEffect> effects;

    public EntityManager() {
        this.entities = new Array<>();
        this.effects = new Array<>();
    }

    /**
     * Updates all active entities and effects.
     * @param delta Time passed since last frame.
     */
    public void update(float delta) {
        // Update and safely remove expired entities
        for (int i = entities.size - 1; i >= 0; i--) {
            GameEntity entity = entities.get(i);
            entity.update(delta);

            if (!entity.isAlive()) {
                entities.removeIndex(i);
            }
        }

        //Update effects (after i add isFinished())
        //rn, we update them; we'll add removal logic once effects have a lifecycle
        for (GameEffect effect : effects) {
            // effect.update(delta);
        }
    }

    /**
     * Renders all active entities.
     * @param batch The SpriteBatch provided by the View layer.
     */
    public void render(SpriteBatch batch) {
        for (GameEntity entity : entities) {
            entity.render(batch);
        }
    }

    public void addEntity(GameEntity entity) {
        entities.add(entity);
    }

    /**
     * Lambda-based filtering for finding specific entities.
     * Example: entityManager.findEntities(e -> e instanceof Bee)
     */
    public Array<GameEntity> findEntities(Predicate<GameEntity> criteria) {
        Array<GameEntity> result = new Array<>();
        for (GameEntity e : entities) {
            if (criteria.test(e)) {
                result.add(e);
            }
        }
        return result;
    }

    public Array<GameEntity> getEntities() {
        return entities;
    }
}
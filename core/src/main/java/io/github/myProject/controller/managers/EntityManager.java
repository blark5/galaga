package io.github.myProject.controller.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.myProject.controller.managers.formation.FormationManager;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.util.Registry;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class EntityManager {

    private final Registry<GameEntity> entityRegistry;
    private final Registry<GameEffect> effectRegistry;
    private final FormationManager formationManager; // Added reference!

    // Pass FormationManager into the constructor
    public EntityManager(FormationManager formationManager) {
        this.entityRegistry = new Registry<>();
        this.effectRegistry = new Registry<>();
        this.formationManager = formationManager;
    }

    public void update(float delta) {
        entityRegistry.updateAll(e -> {
            e.update(delta);
            if (!e.isAlive()) {
                // FIXED: Clear the parking spot before deleting the ship!
                if (e instanceof EnemyShip) {
                    EnemyShip ship = (EnemyShip) e;
                    formationManager.freeSlot(ship.getAssignedTile());
                }
                entityRegistry.unregister(e);
            }
        });

        effectRegistry.updateAll(fx -> {
            // Effect logic
        });
    }

    public void render(SpriteBatch batch, io.github.myProject.view.renderers.EntityRenderer renderer) {
        for (GameEntity e : entityRegistry.getItems()) {
            renderer.render(e, batch);
        }
    }

    // FIXED: Using standard Java Stream API
    public <T extends GameEntity> List<T> getEntitiesByType(Class<T> type) {
        return entityRegistry.getItems().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toList());
    }

    // FIXED: Using standard Java Stream API
    public Iterable<GameEntity> filterEntities(Predicate<GameEntity> criteria) {
        return entityRegistry.getItems().stream()
                .filter(criteria)
                .collect(Collectors.toList());
    }

    public void addEntity(GameEntity entity) { entityRegistry.register(entity); }
    public void addEffect(GameEffect effect) { effectRegistry.register(effect); }
    public Registry<GameEntity> getEntityRegistry() { return entityRegistry; }
    public Registry<GameEffect> getEffectRegistry() { return effectRegistry; }
}
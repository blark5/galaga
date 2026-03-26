// File: io.github.myProject.controller.managers.EntityManager.java
package io.github.myProject.controller.managers;

import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.util.Registry;
import io.github.myProject.util.RegistryListener;

public class EntityManager {
    // Two registries = Two hierarchies (Points for Generics!)
    private final Registry<GameEntity> entityRegistry;
    private final Registry<GameEffect> effectRegistry;

    public EntityManager() {
        this.entityRegistry = new Registry<>();
        this.effectRegistry = new Registry<>();

        entityRegistry.addListener(new RegistryListener<GameEntity>() {
            @Override
            public void onRegistered(GameEntity item) {
                System.out.println("System: " + item.getClass().getSimpleName() + " spawned.");
            }
            @Override
            public void onUnregistered(GameEntity item) {
                System.out.println("System: " + item.getClass().getSimpleName() + " destroyed.");
            }
        });
    }

    public void addEntity(GameEntity e) { entityRegistry.register(e); }
    public void addEffect(GameEffect e) { effectRegistry.register(e); }

    public void update(float delta) {
        // 1. Update Entities (Using Lambdas - Point #6)
        entityRegistry.updateAll(e -> e.update(delta));

        // 2. Update Effects (Tractor beams, explosions, etc.)
        effectRegistry.updateAll(fx -> fx.update(delta));

        // 3. Collision Detection (Logic would go here)
        // checkCollisions();

        // 4. Cleanup dead objects
        cleanup();
    }

    private void cleanup() {
        // Safely remove entities that are no longer alive
        entityRegistry.getItems().begin();
        for (int i = 0; i < entityRegistry.getItems().size; i++) {
            GameEntity e = entityRegistry.getItems().get(i);
            if (!e.isAlive()) {
                entityRegistry.unregister(e);
            }
        }
        entityRegistry.getItems().end();

        // Repeat for effects if they have a 'finished' state
    }
}
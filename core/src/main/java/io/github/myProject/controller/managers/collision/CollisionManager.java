package io.github.myProject.controller.managers.collision;

import io.github.myProject.model.Collidable;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.util.Registry;

/**
 * Controller: Manages spatial interactions between Entities and Effects.
 * Uses Factions to prevent friendly fire and safe array iteration to prevent crashes.
 */
public class CollisionManager {
    public void resolve(Registry<GameEntity> entityRegistry, Registry<GameEffect> effectRegistry) {
        // --- 1. PROJECTILE VS ENTITY COLLISIONS ---
        effectRegistry.getItems().begin();
        for (GameEffect effect : effectRegistry.getItems()) {
            if (effect instanceof Projectile) {
                Projectile p = (Projectile) effect;

                for (GameEntity e : entityRegistry.getItems()) {
                    if (e instanceof Collidable && e.isAlive() && p.getOwnerFaction() != e.getFaction()) {
                        if (p.getHitBox().overlaps(((Collidable) e).getHitBox())) {
                            resolveProjectileHit(p, (Collidable) e, effectRegistry);
                            break; // Stop checking this projectile once it hits
                        }
                    }
                }
            }
        }
        effectRegistry.getItems().end();

        // --- 2. ENTITY VS ENTITY COLLISIONS ---
        entityRegistry.getItems().begin();
        for (int i = 0; i < entityRegistry.getItems().size; i++) {
            for (int j = i + 1; j < entityRegistry.getItems().size; j++) {
                GameEntity e1 = entityRegistry.getItems().get(i);
                GameEntity e2 = entityRegistry.getItems().get(j);

                // Only collide if they are on different factions
                if (e1 instanceof Collidable && e2 instanceof Collidable && e1.getFaction() != e2.getFaction()) {
                    if (((Collidable) e1).getHitBox().overlaps(((Collidable) e2).getHitBox())) {
                        ((Collidable) e1).onCollision(e2);
                        ((Collidable) e2).onCollision(e1);
                    }
                }
            }
        }
        entityRegistry.getItems().end();
    }

    private void resolveProjectileHit(Projectile p, Collidable target, Registry<GameEffect> registry) {
        // Apply effect logic
        p.applyEffect((GameEntity) target);

        // Remove projectile safely
        registry.unregister((GameEffect) p);
    }
}
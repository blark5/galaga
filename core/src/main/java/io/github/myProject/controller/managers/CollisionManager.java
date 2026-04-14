package io.github.myProject.controller.managers;

import io.github.myProject.model.physics.Collidable;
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
        // ---PROJECTILE VS ENTITY COLLISIONS---
        var effects = effectRegistry.getItems();
        var entities = entityRegistry.getItems();

        effects.begin();
        for (int i = 0; i < effects.size; i++) {
            GameEffect effect = effects.get(i);
            if (effect instanceof Projectile) {
                Projectile p = (Projectile) effect;

                for (int j = 0; j < entities.size; j++) {
                    GameEntity e = entities.get(j);
                    if (e instanceof Collidable && e.isAlive() && p.getOwnerFaction() != e.getFaction()) {
                        if (p.getHitBox().overlaps(((Collidable) e).getHitBox())) {
                            resolveProjectileHit(p, (Collidable) e, effectRegistry);
                            break; // Stop checking this projectile once it hits
                        }
                    }
                }
            } else if (effect instanceof io.github.myProject.model.effects.AreaEffect) {
                io.github.myProject.model.effects.AreaEffect ae = (io.github.myProject.model.effects.AreaEffect) effect;
                for (int j = 0; j < entities.size; j++) {
                    GameEntity e = entities.get(j);
                    if (e.isAlive() && ae.getOwnerFaction() != e.getFaction()) {
                        if (ae.isInside(e)) {
                            ae.applyEffect(e);
                        }
                    }
                }
            }
        }
        effects.end();

        // --- ENTITY VS ENTITY COLLISIONS ---
        entityRegistry.getItems().begin();
        for (int i = 0; i < entityRegistry.getItems().size; i++) {
            for (int j = i + 1; j < entityRegistry.getItems().size; j++) {
                GameEntity e1 = entityRegistry.getItems().get(i);
                GameEntity e2 = entityRegistry.getItems().get(j);

                // only collide if they are on different factions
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
        if (!p.isPiercing()) {
            registry.unregister((GameEffect) p);
        }
    }
}
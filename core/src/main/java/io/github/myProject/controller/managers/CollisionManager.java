package io.github.myProject.controller.managers;

import io.github.myProject.model.physics.Collidable;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.util.Registry;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.SubscriptionHandler;

/**
 * Controller: Manages spatial interactions between Entities and Effects.
 * Uses Factions to prevent friendly fire and safe array iteration to prevent crashes.
 */
public class CollisionManager implements GamePublisher, CollisionMediator {
    
    // Core functional Observer subscription pipeline via composition 
    private final SubscriptionHandler subscriptions = new SubscriptionHandler(this);
    
    @Override
    public void addObserver(GameObserver observer) { subscriptions.addObserver(observer); }
    @Override
    public void removeObserver(GameObserver observer) { subscriptions.removeObserver(observer); }
    @Override
    public void notifyObservers(String event) { subscriptions.notifyObservers(event); }

    @Override
    public void notify(Object sender, String event, Object... context) {
        if ("DEAL_DAMAGE".equals(event)) {
             float damage = ((GameEffect) sender).getDamage();
             boolean crit = false;
             if (sender instanceof Projectile) {
                 crit = ((Projectile) sender).isCritical();
             }
             GameEntity target = (GameEntity) context[0];
             if (target instanceof io.github.myProject.model.entities.SpaceShip) {
                  ((io.github.myProject.model.entities.SpaceShip) target).takeDamage((int) damage, crit);
             }
        } else if ("PHYSICAL_IMPACT".equals(event)) {
             GameEntity e1 = (GameEntity) sender;
             GameEntity e2 = (GameEntity) context[0];
             // In Galaga, physical collisions deal flat 50 damage
             if (e1 instanceof io.github.myProject.model.entities.SpaceShip) {
                 if (e1 instanceof io.github.myProject.model.entities.PlayerShip) {
                     ((io.github.myProject.model.entities.PlayerShip) e1).takeDamage(50);
                 }
             }
        } else if ("TRACTOR_BEAM_HIT".equals(event)) {
             GameEntity target = (GameEntity) context[0];
             if (target instanceof io.github.myProject.model.entities.PlayerShip) {
                 io.github.myProject.model.entities.PlayerShip player = (io.github.myProject.model.entities.PlayerShip) target;
                 if (player.isInState("NORMAL")) {
                     player.changeState(new io.github.myProject.model.entities.state.BeingCapturedState());
                     
                     // Securely trace the firing effect back to its parent Boss and assign the generic prize
                     GameEffect beam = (GameEffect) sender;
                     if (beam.getOwnerEntity() instanceof io.github.myProject.model.entities.Boss) {
                         ((io.github.myProject.model.entities.Boss) beam.getOwnerEntity()).setCapturedPrize(target);
                     }
                 }
             }
        } else if ("CAPTURE_DRAG_COMPLETE".equals(event)) {
             GameEntity payload = (GameEntity) context[0];
             if (payload instanceof io.github.myProject.model.entities.PlayerShip) {
                 ((io.github.myProject.model.entities.PlayerShip) payload).changeState(new io.github.myProject.model.entities.state.CapturedState());
             }
        }
    }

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
                        if (!p.hasHit(e) && p.getHitBox().overlaps(((Collidable) e).getHitBox())) {
                            
                            p.registerHit(e); // Tag it mathematically to block 60fps recurring hits
                            resolveProjectileHit(p, (Collidable) e, effectRegistry);
                            
                            if (!p.isPiercing()) break; // Non-piercing shots die and stop checking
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
                    
                    // Prevent hit spam if player is currently disabled/dragged during tractor beam
                    boolean e1IsCaptured = (e1 instanceof io.github.myProject.model.entities.PlayerShip) && 
                            (((io.github.myProject.model.entities.PlayerShip)e1).isInState("BEING_CAPTURED") || ((io.github.myProject.model.entities.PlayerShip)e1).isInState("CAPTURED"));
                    boolean e2IsCaptured = (e2 instanceof io.github.myProject.model.entities.PlayerShip) && 
                            (((io.github.myProject.model.entities.PlayerShip)e2).isInState("BEING_CAPTURED") || ((io.github.myProject.model.entities.PlayerShip)e2).isInState("CAPTURED"));
                    
                    if (!e1IsCaptured && !e2IsCaptured) {
                        if (((Collidable) e1).getHitBox().overlaps(((Collidable) e2).getHitBox())) {
                            ((Collidable) e1).onCollision(e2);
                            ((Collidable) e2).onCollision(e1);
                            
                            notifyObservers("ENTITY_HIT:" + e1.getClass().getSimpleName());
                            notifyObservers("ENTITY_HIT:" + e2.getClass().getSimpleName());
                        }
                    }
                }
            }
        }
        entityRegistry.getItems().end();
    }

    private void resolveProjectileHit(Projectile p, Collidable target, Registry<GameEffect> registry) {
        // Apply effect logic natively, let the bullet notify the mediator internally
        p.applyEffect((GameEntity) target);

        notifyObservers("ENTITY_HIT:" + target.getClass().getSimpleName());

        // Remove projectile safely
        if (!p.isPiercing()) {
            registry.unregister((GameEffect) p);
        }
    }
}
package io.github.myProject.model.physics;

import io.github.myProject.model.physics.Collidable;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.util.Registry;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.SubscriptionHandler;
import io.github.myProject.model.entities.SpaceShip;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.state.BeingCapturedState;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.state.CapturedState;
import io.github.myProject.model.effects.AreaEffect;

/**
 * Orchestrates spatial interactions between entities and effects in the game world.
 * Avoids concurrent modification while processing complex collisions (e.g., projectiles destroying entities).
 * 
 * Functions as a {@link CollisionMediator} to decouple physical detection from 
 * logical impact (damage, capture, etc.).
 */
public class CollisionManager implements GamePublisher, CollisionMediator {
    
    private final SubscriptionHandler subscriptions = new SubscriptionHandler(this);
    
    @Override
    public void addObserver(GameObserver observer) { subscriptions.addObserver(observer); }
    @Override
    public void removeObserver(GameObserver observer) { subscriptions.removeObserver(observer); }
    @Override
    public void notifyObservers(String event) { subscriptions.notifyObservers(event); }

    /** (CollisionManager.java)
     * Responds to logical collision events triggered by entities or effects.
     * @param sender The object that triggered the event.
     * @param event The type of interaction (e.g., "DEAL_DAMAGE", "TRACTOR_BEAM_HIT").
     * @param context Additional payload (usually the target of the collision).
     */
    @Override
    public void notify(Object sender, String event, Object... context) {
        if ("DEAL_DAMAGE".equals(event)) {
             float damage = ((GameEffect) sender).getDamage();
             boolean crit = false;
             if (sender instanceof Projectile) {
                 crit = ((Projectile) sender).isCritical();
             }
             GameEntity target = (GameEntity) context[0];
             if (target instanceof SpaceShip) {
                //Apply damage with critical hit chance 
                  ((SpaceShip) target).takeDamage((int) damage, crit);
             }
        } else if ("PHYSICAL_IMPACT".equals(event)) {
             GameEntity e1 = (GameEntity) sender;
             GameEntity e2 = (GameEntity) context[0];
             // Physical impact (explosion) deals fixed damage of 50 points
             if (e1 instanceof SpaceShip) {
                 if (e1 instanceof PlayerShip) {
                     ((PlayerShip) e1).takeDamage(50);
                 }
             }
        } else if ("TRACTOR_BEAM_HIT".equals(event)) {
             GameEntity target = (GameEntity) context[0];
             if (target instanceof PlayerShip) {
                 PlayerShip player = (PlayerShip) target;
                 if (player.isInState("NORMAL")) {
                     player.changeState(new BeingCapturedState());
                     
                     // Securely trace the firing effect back to its parent Boss and assign the generic prize
                     GameEffect beam = (GameEffect) sender;
                     if (beam.getOwnerEntity() instanceof Boss) {
                         ((Boss) beam.getOwnerEntity()).setCapturedPrize(target);
                     }
                 }
             }
        } else if ("CAPTURE_DRAG_COMPLETE".equals(event)) {
             GameEntity payload = (GameEntity) context[0];
             if (payload instanceof PlayerShip) {
                 ((PlayerShip) payload).changeState(new CapturedState());
             }
        }
    }

    /**
     * Executes a full spatial sweep of all active entities and effects.
     * Perfroms three specialized passes:
     * 1. Projectiles vs Entities (including piercing logic)
     * 2. Area Effects vs Entities
     * 3. Physical Entity-to-Entity impacts (suppressed for captured players)
     * 
     * @param entityRegistry Registry containing all physical game objects.
     * @param effectRegistry Registry containing all active projectiles and area effects.
     */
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
            } else if (effect instanceof AreaEffect) {
                AreaEffect ae = (AreaEffect) effect;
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
                    boolean e1IsCaptured = (e1 instanceof PlayerShip) && 
                            (((PlayerShip)e1).isInState("BEING_CAPTURED") || ((PlayerShip)e1).isInState("CAPTURED"));
                    boolean e2IsCaptured = (e2 instanceof PlayerShip) && 
                            (((PlayerShip)e2).isInState("BEING_CAPTURED") || ((PlayerShip)e2).isInState("CAPTURED"));
                    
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
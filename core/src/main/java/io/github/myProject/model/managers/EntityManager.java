package io.github.myProject.model.managers;

import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.util.Registry;


import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.state.NormalState;
import io.github.myProject.model.entities.state.DualState;
import io.github.myProject.util.GameConfig;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.SubscriptionHandler;
import io.github.myProject.model.managers.ScoreManager;
import io.github.myProject.model.level.FormationManager;

public class EntityManager implements GamePublisher {
    private final Registry<GameEntity> entityRegistry;
    private final Registry<GameEffect> effectRegistry;
    private final FormationManager formationManager;
    private final ScoreManager scoreManager;
    private final io.github.myProject.model.factory.EffectCreator effectCreator;

    public EntityManager(FormationManager formationManager, ScoreManager scoreManager, io.github.myProject.model.factory.EffectCreator effectCreator) {
        this.entityRegistry = new Registry<>();
        this.effectRegistry = new Registry<>();
        this.formationManager = formationManager;
        this.scoreManager = scoreManager;
        this.effectCreator = effectCreator;
    }
//EntityManager.java
    public void update(float delta) {
        entityRegistry.updateAll(e -> {
            e.update(delta);
            if (!e.isAlive()) {
                notifyObservers("ENTITY_DIED:" + e.getClass().getSimpleName());
                
                if (e instanceof EnemyShip) {
                    EnemyShip ship = (EnemyShip) e;
                    formationManager.freeSlot(ship.getAssignedTile());
                    scoreManager.registerKill(ship.getClass().getSimpleName(), ship.getPointValue());
                    effectRegistry.register(effectCreator.create("Explosion", e.getPosition().x, e.getPosition().y - 15f));
                    
                    if (e instanceof Boss) {
                        Boss boss = (Boss) e;
                        // Explicitly wipe orphaned beams immediately!
                        effectRegistry.updateAll(fx -> {
                            if (fx.getClass().getSimpleName().equals("TractorBeam")) {
                                effectRegistry.unregister(fx);
                                notifyObservers("EFFECT_DESTROYED:TractorBeam");
                            }
                        });
                        
                        if (boss.getCapturedPrize() != null) {
                            GameEntity prize = boss.getCapturedPrize();
                            if (prize instanceof PlayerShip) {
                                PlayerShip captured = (PlayerShip) prize;
                                if (captured.isInState("BEING_CAPTURED")) {
                                    captured.changeState(new NormalState()); // Free them immediately!
                                    boss.setCapturedPrize(null);
                                } else {
                                    Array<PlayerShip> players = new Array<>();
                                    getEntitiesByType(PlayerShip.class, players);
                                    for (PlayerShip p : players) {
                                        if (p.isAlive() && p.isInState("NORMAL")) {
                                            p.changeState(new DualState());
                                            p.setHealth(GameConfig.PLAYER_HEALTH);
                                            // free the captured ship entirely
                                            entityRegistry.unregister(captured);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (e instanceof PlayerShip) {
                    effectRegistry.register(effectCreator.create("PlayerExplosion", e.getPosition().x, e.getPosition().y - 15f));
                }
                entityRegistry.unregister(e);
            }
        });

        effectRegistry.updateAll(fx -> {
            if (fx instanceof io.github.myProject.model.effects.Projectile) {
                ((io.github.myProject.model.effects.Projectile) fx).move(delta);
            } else if (fx instanceof io.github.myProject.model.effects.AreaEffect) {
                io.github.myProject.model.effects.AreaEffect ae = (io.github.myProject.model.effects.AreaEffect) fx;
                ae.update(delta);
                if (ae.isFinished()) {
                    effectRegistry.unregister(ae);
                    notifyObservers("EFFECT_DESTROYED:" + ae.getClass().getSimpleName());
                }
            }
        });
    }

    /**
     * Fills the provided array with entities matching the type.
     * no memory allocation.
     *
     * @param type     The class type to filter by.
     * @param outArray The LibGDX Array to clear and populate.
     */
    public <T extends GameEntity> void getEntitiesByType(Class<T> type, Array<T> outArray) {
        outArray.clear();
        Array<GameEntity> items = entityRegistry.getItems();
        for (int i = 0; i < items.size; i++) {
            GameEntity e = items.get(i);
            if (type.isInstance(e)) {
                outArray.add(type.cast(e));
            }
        }
    }

    // GAME PUBLISHER IMPL
    private transient SubscriptionHandler subscriptions;
    private SubscriptionHandler getSubscriptions() {
        if (subscriptions == null) subscriptions = new SubscriptionHandler(this);
        return subscriptions;
    }
    @Override
    public void addObserver(GameObserver observer) { getSubscriptions().addObserver(observer); }
    @Override
    public void removeObserver(GameObserver observer) { getSubscriptions().removeObserver(observer); }
    @Override
    public void notifyObservers(String event) { getSubscriptions().notifyObservers(event); }


    public void addEntity(GameEntity entity) { entityRegistry.register(entity); }
    public void addEffect(GameEffect effect) { 
        effectRegistry.register(effect); 
        notifyObservers("EFFECT_CREATED:" + effect.getClass().getSimpleName());
    }
    
    public Registry<GameEntity> getEntityRegistry() { return entityRegistry; }
    public Registry<GameEffect> getEffectRegistry() { return effectRegistry; }
}
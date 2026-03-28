package io.github.myProject.controller.managers;

import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.util.Registry;


public class EntityManager {

    private final Registry<GameEntity> entityRegistry;
    private final Registry<GameEffect> effectRegistry;
    private final FormationManager formationManager;

    public EntityManager(FormationManager formationManager) {
        this.entityRegistry = new Registry<>();
        this.effectRegistry = new Registry<>();
        this.formationManager = formationManager;
    }

    public void update(float delta) {
        entityRegistry.updateAll(e -> {
            e.update(delta);
            if (!e.isAlive()) {
                if (e instanceof EnemyShip) {
                    EnemyShip ship = (EnemyShip) e;
                    formationManager.freeSlot(ship.getAssignedTile());
                }
                entityRegistry.unregister(e);
            }
        });

        effectRegistry.updateAll(fx -> {
            if (fx instanceof io.github.myProject.model.effects.Projectile) {
                ((io.github.myProject.model.effects.Projectile) fx).move(delta);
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

    public void addEntity(GameEntity entity) { entityRegistry.register(entity); }
    public void addEffect(GameEffect effect) { effectRegistry.register(effect); }
    public Registry<GameEntity> getEntityRegistry() { return entityRegistry; }
    public Registry<GameEffect> getEffectRegistry() { return effectRegistry; }
}
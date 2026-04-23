package io.github.myProject.model.factory;

import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.physics.CollisionMediator;
import java.lang.reflect.Constructor;

/**
 * Factory implementation for creating game entities (primarily enemies).
 * Utilizes Java Reflection to instantiate entity classes by name from the 
 * internal entities package. 
 */
public class EnemyCreator extends EntityCreator<GameEntity> {
    /** Base package path where entity classes are located. */
    private static final String PACKAGE = "io.github.myProject.model.entities.";
    
    /** mediator injected into all created entities for collision resolution. */
    private CollisionMediator mediator;

    /**
     * Initializes the factory with a shared mediator.
     * @param mediator The mediator to assign to spawned entities.
     */
    public EnemyCreator(CollisionMediator mediator) {
        this.mediator = mediator;
    }

    /** (EnemyCreator.java)
     * Dynamic instantiation of a GameEntity subclass.
     * Requires the class to have a (float, float) constructor.
     *
     * @param type The simple class name (e.g., "Bee", "Butterfly", "Boss").
     * @param x    The world X spawn coordinate.
     * @param y    The world Y spawn coordinate.
     * @return A fully initialized GameEntity instance.
     * @throws RuntimeException If instantiation fails due to missing class or constructor.
     */
    @Override
    public GameEntity create(String type, float x, float y) {
        try {
            Class<?> clazz = Class.forName(PACKAGE + type);
            Constructor<?> constructor = clazz.getConstructor(float.class, float.class);
            GameEntity entity = (GameEntity) constructor.newInstance(x, y);
            entity.setMediator(this.mediator);
            return entity;
        } catch (Exception e) {
            throw new RuntimeException("Could not create enemy: " + type, e);
        }
    }
}
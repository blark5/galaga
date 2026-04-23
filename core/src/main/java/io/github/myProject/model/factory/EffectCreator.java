package io.github.myProject.model.factory;

import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.physics.CollisionMediator;
import java.lang.reflect.Constructor;

/**
 * Factory implementation for creating visual and area-of-effect components.
 * Utilizes Java Reflection to instantiate effect classes by name from the 
 * internal effects package.
 */
public class EffectCreator extends EntityCreator<GameEffect>{
    /** Base package path where effect classes are located. */
    private static final String PACKAGE = "io.github.myProject.model.effects.";
    
    /** mediator injected into all created effects for event callbacks. */
    private CollisionMediator mediator;

    /**
     * Initializes the factory with a shared mediator.
     * @param mediator The mediator to assign to spawned effects.
     */
    public EffectCreator(CollisionMediator mediator) {
        this.mediator = mediator;
    }

    /** (EffectCreator.java)
     * Dynamic instantiation of a GameEffect subclass.
     * Requires the class to have a (float, float) constructor.
     *
     * @param type The simple class name (e.g., "Explosion", "TractorBeam").
     * @param x    The world X coordinate for the effect center.
     * @param y    The world Y coordinate for the effect center.
     * @return A fully initialized GameEffect instance.
     * @throws RuntimeException If instantiation fails due to missing class or constructor.
     */
    @Override
    public GameEffect create(String type, float x, float y) {
        try {
            Class<?> clazz = Class.forName(PACKAGE + type);
            Constructor<?> constructor = clazz.getConstructor(float.class, float.class);
            GameEffect effect = (GameEffect) constructor.newInstance(x, y);
            effect.setMediator(this.mediator);
            return effect;
        } catch (Exception e) {
            throw new RuntimeException("Could not create effect: " + type + e);
        }
    }
}
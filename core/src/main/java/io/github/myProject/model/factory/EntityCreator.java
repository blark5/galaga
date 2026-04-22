package io.github.myProject.model.factory;

import io.github.myProject.model.entities.GameEntity;

/**
 * Abstract base class for factories that instantiate game objects using a generic type.
 * Uses the Factory Method pattern to decouple object creation from its usage.
 *
 * @param <T> The type of object created by the factory (e.g., GameEntity or GameEffect).
 */
public abstract class EntityCreator<T> {
    /**
     * Creates an instance of a specific type at the given world coordinates.
     *
     * @param type The simple class name of the object to instantiate.
     * @param x    The horizontal spawn position.
     * @param y    The vertical spawn position.
     * @return A new instance of type T.
     */
    public abstract T create(String type, float x, float y);
}
package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.entities.GameEntity;

/**
 * Abstract Creator: Defines the factory method interface.
 */
public abstract class EntityCreator {
    // The factory method
    public abstract GameEntity create(String type, float x, float y);
}
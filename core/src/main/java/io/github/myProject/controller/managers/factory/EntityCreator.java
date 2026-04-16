package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.entities.GameEntity;

public abstract class EntityCreator<T> {
    // The factory method
    public abstract T create(String type, float x, float y);
}
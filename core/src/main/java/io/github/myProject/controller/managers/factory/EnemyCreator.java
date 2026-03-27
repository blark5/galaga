package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.entities.GameEntity;
import java.lang.reflect.Constructor;

public class EnemyCreator extends EntityCreator {
    private static final String PACKAGE = "io.github.myProject.model.entities.";

    @Override
    public GameEntity create(String type, float x, float y) {
        try {
            // Using reflection to dynamically instantiate based on the type parameter
            Class<?> clazz = Class.forName(PACKAGE + type);
            Constructor<?> constructor = clazz.getConstructor(float.class, float.class);
            return (GameEntity) constructor.newInstance(x, y);
        } catch (Exception e) {
            throw new RuntimeException("Could not create enemy: " + type, e);
        }
    }
}
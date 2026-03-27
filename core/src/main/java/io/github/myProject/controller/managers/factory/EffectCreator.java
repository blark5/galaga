package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.entities.GameEntity;
import java.lang.reflect.Constructor;

public class EffectCreator extends EntityCreator {
    private static final String PACKAGE = "io.github.myProject.model.effects.";

    @Override
    public GameEntity create(String type, float x, float y) {
        try {
            Class<?> clazz = Class.forName(PACKAGE + type);
            // Projectiles need an ownerID, so we assume a 3-arg constructor
            Constructor<?> constructor = clazz.getConstructor(float.class, float.class, String.class);
            return (GameEntity) constructor.newInstance(x, y, "PLAYER");
        } catch (Exception e) {
            throw new RuntimeException("Could not create effect: " + type, e); //maybe change it and make levelmanager deal with the exception?
        }
    }
}
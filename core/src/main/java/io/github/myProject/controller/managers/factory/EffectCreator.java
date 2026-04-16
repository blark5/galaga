package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.effects.GameEffect;
import java.lang.reflect.Constructor;

public class EffectCreator extends EntityCreator<GameEffect>{
    private static final String PACKAGE = "io.github.myProject.model.effects.";

    public GameEffect create(String type, float x, float y) {
        try {
            Class<?> clazz = Class.forName(PACKAGE + type);
            Constructor<?> constructor = clazz.getConstructor(float.class, float.class);
            return (GameEffect) constructor.newInstance(x, y);
        } catch (Exception e) {
            throw new RuntimeException("Could not create effect: " + type + e);
        }
    }
}
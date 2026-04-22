package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.effects.GameEffect;
import java.lang.reflect.Constructor;

public class EffectCreator extends EntityCreator<GameEffect>{
    private static final String PACKAGE = "io.github.myProject.model.effects.";
    private io.github.myProject.controller.managers.CollisionMediator mediator;

    public EffectCreator(io.github.myProject.controller.managers.CollisionMediator mediator) {
        this.mediator = mediator;
    }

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
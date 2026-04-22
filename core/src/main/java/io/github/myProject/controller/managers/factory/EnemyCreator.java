package io.github.myProject.controller.managers.factory;

import io.github.myProject.model.entities.GameEntity;
import java.lang.reflect.Constructor;

public class EnemyCreator extends EntityCreator<GameEntity> {
    private static final String PACKAGE = "io.github.myProject.model.entities.";
    private io.github.myProject.controller.managers.CollisionMediator mediator;

    public EnemyCreator(io.github.myProject.controller.managers.CollisionMediator mediator) {
        this.mediator = mediator;
    }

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
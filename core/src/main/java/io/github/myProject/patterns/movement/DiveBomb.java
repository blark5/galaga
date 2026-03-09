package io.github.myProject.patterns.movement;

import io.github.myProject.entities.GameEntity;

public class DiveBombMove implements MoveStrategy {
    private final float diveSpeed;

    public DiveBombMove(float diveSpeed) {
        this.diveSpeed = diveSpeed;
    }

    @Override
    public void move(float delta, GameEntity entity) {
        // Accelerate downwards only
        entity.getPosition().y -= diveSpeed * delta;
    }
}

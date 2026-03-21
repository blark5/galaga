package io.github.myProject.model.patterns.movement;

import com.badlogic.gdx.math.MathUtils;
import io.github.myProject.model.entities.GameEntity;

public class SineWaveMove implements MoveStrategy {
    private float elapsedTime = 0;
    private final float amplitude; // How wide the wave is
    private final float speed;     // How fast it moves down

    public SineWaveMove(float amplitude, float speed) {
        this.amplitude = amplitude;
        this.speed = speed;
    }

    @Override
    public void move(float delta, GameEntity entity) {
        elapsedTime += delta;
        // MathUtils.sin oscillates between -1 and 1
        float offsetX = MathUtils.sin(elapsedTime * 3f) * amplitude;

        entity.getPosition().x += offsetX * delta * 10;
        entity.getPosition().y -= speed * delta;
    }
}

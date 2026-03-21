package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

/**
 * An area-based effect that captures targets within a specific radius.
 */
public class TractorBeam extends AreaEffect {
    private boolean capturing;

    public TractorBeam(float damage, String ownerID, float radius, float duration) {
        super(damage, ownerID, radius, duration);
        this.capturing = false;
    }

    @Override
    public void applyEffect(GameEntity target) {
        // Logic: If target is PlayerShip, switch state to CapturedState
    }

    @Override
    public boolean isInside(GameEntity e) {
        // Logic: Calculate distance between entity position and beam center
        return false;
    }
}

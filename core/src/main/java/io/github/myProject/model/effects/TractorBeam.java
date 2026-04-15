package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.state.BeingCapturedState;

public class TractorBeam extends AreaEffect {
    public TractorBeam(float x, float y) {
        super(x, y, 0f, 60f, 3.0f); 
    }

    @Override
    public void applyEffect(GameEntity target) {
        if (target instanceof PlayerShip) {
            PlayerShip player = (PlayerShip) target;
            if (player.isInState("NORMAL")) {
                player.changeState(new BeingCapturedState());
            }
        }
    }

    @Override
    public boolean isInside(GameEntity e) {
        if (e instanceof PlayerShip) {
            // Check if player is caught in the beam. (Simplified: just distance)
            return e.getPosition().dst(this.x, this.y) < this.radius * 2;
        }
        return false;
    }
}

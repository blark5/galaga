package io.github.myProject.model.effects;

/**
 * Specialized explosion variant used specifically when the Player's ship is destroyed.
 * Currently uses standard explosion parameters, but serves as a hook for 
 * player-specific visual or logic overrides.
 */
public class PlayerExplosion extends Explosion {
    /**
     * Constructs a player-specific death explosion.
     * @param x Center horizontal position.
     * @param y Center vertical position.
     */
    public PlayerExplosion(float x, float y) {
        super(x, y); 
    }
}

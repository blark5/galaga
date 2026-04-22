package io.github.myProject.controller.input;

import com.badlogic.gdx.utils.TimeUtils;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.util.GameConfig;
/**
 * Command to trigger the player ship's weapon system.
 * Implements a time-based cooldown to prevent spam and handles 
 * randomized projectile selection (Plasma vs Armor Piercing).
 */
public class FireCommand implements Command {
    private final PlayerShip player;
    private final EffectCreator effectCreator;
    private final EntityManager entityManager;

    private long lastFireTime = 0;
    private static final long COOLDOWN_MS = 250; 

    /**
     * @param player The ship instance that will fire.
     * @param effectCreator Factory for spawning projectiles.
     * @param entityManager World manager for registration.
     */
    public FireCommand(PlayerShip player, EffectCreator effectCreator, EntityManager entityManager) {
        this.player = player;
        this.effectCreator = effectCreator;
        this.entityManager = entityManager;
    }

    /**
     * Checks cooldown and triggers ship firing logic if eligible.
     * @param delta Seconds elapsed (not used for this specific time-based logic).
     */
    @Override
    public void execute(float delta) {
        if (player.isAlive() && TimeUtils.millis() - lastFireTime > COOLDOWN_MS) {
            float spawnX = player.getPosition().x + (GameConfig.PLAYER_WIDTH / 2f) - 8f;
            float spawnY = player.getPosition().y + GameConfig.PLAYER_HEIGHT;

            // 20% chance for a buffed shot
            String effectType = Math.random() < 0.2 ? "ArmorPiercingSlug" : "PlasmaBolt";
            
            player.fire(effectCreator, entityManager, effectType, spawnX, spawnY);
            lastFireTime = TimeUtils.millis();
        }
    }
}

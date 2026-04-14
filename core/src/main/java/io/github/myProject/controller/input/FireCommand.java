package io.github.myProject.controller.input;

import com.badlogic.gdx.utils.TimeUtils;
import io.github.myProject.controller.managers.EntityManager;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.PlayerShip;

public class FireCommand implements Command {
    private final PlayerShip player;
    private final EffectCreator effectCreator;
    private final EntityManager entityManager;

    private long lastFireTime = 0;
    private static final long COOLDOWN_MS = 250; // 4 shots per second

    public FireCommand(PlayerShip player, EffectCreator effectCreator, EntityManager entityManager) {
        this.player = player;
        this.effectCreator = effectCreator;
        this.entityManager = entityManager;
    }

    @Override
    public void execute(float delta) {
        if (player.isAlive() && TimeUtils.millis() - lastFireTime > COOLDOWN_MS) {
            
            float spawnX = player.getPosition().x + (io.github.myProject.util.GameConfig.PLAYER_WIDTH / 2f) - 8f;
            float spawnY = player.getPosition().y + io.github.myProject.util.GameConfig.PLAYER_HEIGHT;

            String effectType = Math.random() < 0.2 ? "ArmorPiercingSlug" : "PlasmaBolt";
            GameEffect laser = (GameEffect) effectCreator.create(effectType, spawnX, spawnY);
            
            if (laser != null) {
                if (laser instanceof io.github.myProject.model.effects.Projectile) {
                    ((io.github.myProject.model.effects.Projectile) laser).setOwnerFaction(player.getFaction());
                }

                entityManager.addEffect(laser);
                lastFireTime = TimeUtils.millis();
            }
        }
    }
}

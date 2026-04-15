package io.github.myProject.view.renderers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.myProject.controller.managers.GameController;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.entities.Butterfly;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.util.Faction;

/**
 * rendering
 */
public class WorldRenderer {
    private final GameController gameController;
    private final SpriteBatch batch;
    private final Viewport viewport;
    private final TextureManager textures;
    private final StarfieldBackground starfield;
    
    // syncs all entity wings
    private float stateTime = 0f;

    public WorldRenderer(GameController gameController, Viewport viewport) {
        this.gameController = gameController;
        this.viewport = viewport;
        this.batch = new SpriteBatch(); 
        this.textures = new TextureManager();
        this.starfield = new StarfieldBackground(viewport, 200);
    }

    public void render(float delta) {
        stateTime += delta;
        
        // starfield
        starfield.render(delta);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // 1. Draw Player
        PlayerShip player = gameController.getPlayer();
        if (player.isAlive() && player.getState() != PlayerShip.State.CAPTURED) {
            TextureRegion currentFrame = textures.playerIdle.getKeyFrame(stateTime);
            if (player.getState() == PlayerShip.State.DUAL) {
                batch.draw(currentFrame, player.getPosition().x, player.getPosition().y, io.github.myProject.util.GameConfig.PLAYER_WIDTH, player.getHitBox().height);
                batch.draw(currentFrame, player.getPosition().x + io.github.myProject.util.GameConfig.PLAYER_WIDTH, player.getPosition().y, io.github.myProject.util.GameConfig.PLAYER_WIDTH, player.getHitBox().height);
            } else {
                batch.draw(currentFrame, player.getPosition().x, player.getPosition().y, player.getHitBox().width, player.getHitBox().height);
            }
        }

        // 2. Draw Enemy Fleet Array
        var entities = gameController.getEntityManager().getEntityRegistry().getItems();
        for (int i = 0; i < entities.size; i++) {
            GameEntity entity = entities.get(i);
            if (!entity.isAlive()) continue;

            TextureRegion frame = null;
            if (entity instanceof Bee) {
                frame = textures.beeFlapping.getKeyFrame(stateTime);
            } else if (entity instanceof Butterfly) {
                frame = textures.butterflyFlapping.getKeyFrame(stateTime);
            } else if (entity instanceof io.github.myProject.model.entities.Boss) {
                frame = textures.bossFlapping.getKeyFrame(stateTime);
            }
            
            if (frame != null) {
                batch.draw(frame, entity.getPosition().x, entity.getPosition().y, 
                    entity.getHitBox().width, entity.getHitBox().height);
            }
            
            // Draw Captured ship on boss if it exists
            if (entity instanceof io.github.myProject.model.entities.Boss) {
                io.github.myProject.model.entities.Boss b = (io.github.myProject.model.entities.Boss) entity;
                if (b.getCapturedPrize() != null) {
                    TextureRegion pFrame = textures.playerIdle.getKeyFrame(stateTime);
                    PlayerShip cp = b.getCapturedPrize();
                    batch.setColor(1f, 0.3f, 0.3f, 1f); // Red tint for captured
                    batch.draw(pFrame, cp.getPosition().x, cp.getPosition().y, io.github.myProject.util.GameConfig.PLAYER_WIDTH, io.github.myProject.util.GameConfig.PLAYER_HEIGHT);
                    batch.setColor(com.badlogic.gdx.graphics.Color.WHITE);
                }
            }
        }

        // 3. Draw Effects (Projectiles and AreaEffects)
        var effects = gameController.getEntityManager().getEffectRegistry().getItems();
        for (int i = 0; i < effects.size; i++) {
            GameEffect effect = effects.get(i);
            if (effect instanceof Projectile) {
                Projectile p = (Projectile) effect;
                TextureRegion bulletTex = (p.getOwnerFaction() == Faction.PLAYER) 
                                        ? textures.playerBullet : textures.enemyBullet;
                
                if (p instanceof io.github.myProject.model.effects.ArmorPiercingSlug) {
                    batch.setColor(1.0f, 0.4f, 0.0f, 1.0f); // Bright fast orange tint
                    batch.draw(bulletTex, p.getHitBox().x, p.getHitBox().y, 
                        p.getHitBox().width, p.getHitBox().height * 1.5f); // Visually elongated
                    batch.setColor(com.badlogic.gdx.graphics.Color.WHITE); // Reset
                } else {
                    batch.draw(bulletTex, p.getHitBox().x, p.getHitBox().y, 
                        p.getHitBox().width, p.getHitBox().height);
                }
            } else if (effect instanceof io.github.myProject.model.effects.AreaEffect) {
                io.github.myProject.model.effects.AreaEffect ae = (io.github.myProject.model.effects.AreaEffect) effect;
                if (ae instanceof io.github.myProject.model.effects.Explosion) {
                    TextureRegion frame;
                    if (ae instanceof io.github.myProject.model.effects.PlayerExplosion) {
                        frame = textures.playerExplosion.getKeyFrame(ae.getStateTime());
                    } else {
                        frame = textures.enemyExplosion.getKeyFrame(ae.getStateTime());
                    }
                    
                    if (frame != null) {
                        float size = ae.getRadius() * 2;
                        batch.draw(frame, ae.getX() - ae.getRadius(), ae.getY() - ae.getRadius(), size, size);
                    }
                } else if (ae instanceof io.github.myProject.model.effects.TractorBeam) {
                    TextureRegion frame = textures.tractorBeam.getKeyFrame(ae.getStateTime());
                    if (frame != null) {
                        batch.draw(frame, ae.getX() - ae.getRadius(), ae.getY() - ae.getRadius(), ae.getRadius()*2, ae.getRadius()*2);
                    }
                }
            }
        }

        batch.end();
    }

    public void dispose() {
        batch.dispose();
        textures.dispose();
    }
}

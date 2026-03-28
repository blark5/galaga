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
        if (player.isAlive()) {
            TextureRegion currentFrame = textures.playerIdle.getKeyFrame(stateTime);
            batch.draw(currentFrame, player.getPosition().x, player.getPosition().y, 
                player.getHitBox().width, player.getHitBox().height);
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
            } 
            
            if (frame != null) {
                batch.draw(frame, entity.getPosition().x, entity.getPosition().y, 
                    entity.getHitBox().width, entity.getHitBox().height);
            }
        }

        // 3. Draw Projectiles
        var effects = gameController.getEntityManager().getEffectRegistry().getItems();
        for (int i = 0; i < effects.size; i++) {
            GameEffect effect = effects.get(i);
            if (effect instanceof Projectile) {
                Projectile p = (Projectile) effect;
                TextureRegion bulletTex = (p.getOwnerFaction() == Faction.PLAYER) 
                                        ? textures.playerBullet : textures.enemyBullet;
                
                batch.draw(bulletTex, p.getHitBox().x, p.getHitBox().y, 
                    p.getHitBox().width, p.getHitBox().height);
            }
        }

        batch.end();
    }

    public void dispose() {
        batch.dispose();
        textures.dispose();
    }
}

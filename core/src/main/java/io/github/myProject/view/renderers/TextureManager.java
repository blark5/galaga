package io.github.myProject.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.HashMap;
import java.util.Map;


public class TextureManager {
    private final Map<String, Texture> rawTextures = new HashMap<>();

    public final Animation<TextureRegion> playerIdle;
    public final Animation<TextureRegion> beeFlapping;
    public final Animation<TextureRegion> butterflyFlapping;
    public final Animation<TextureRegion> bossFlapping;
    public final Animation<TextureRegion> enemyExplosion;
    public final Animation<TextureRegion> playerExplosion;
    public final Animation<TextureRegion> tractorBeam;
    
    public final TextureRegion playerBullet;
    public final TextureRegion enemyBullet;

    public TextureManager() {
        // Player single fram looping
        playerIdle = buildLoop("player.png", "player.png", 1f);
        
        // Enemies 2-frame flapping loops, 0.4 seconds per frame
        beeFlapping = buildLoop("bee.png", "bee_flapping.png", 0.4f);
        butterflyFlapping = buildLoop("butterfly.png", "butterfly_flapping.png", 0.4f);
        bossFlapping = buildLoop("boss.png", "boss_flapping.png", 0.4f);
        
        // static textures
        playerBullet = loadFilteredRegion("player_bullet.png");
        enemyBullet = loadFilteredRegion("enemy_bullet.png");
        
        // Effects & Explosions
        tractorBeam = new Animation<>(0.1f, 
                loadFilteredRegion("tractor_beam_1.png"), loadFilteredRegion("tractor_beam_2.png"),
                loadFilteredRegion("tractor_beam_3.png"));
        tractorBeam.setPlayMode(Animation.PlayMode.LOOP);
        
        enemyExplosion = new Animation<>(0.08f, 
                loadFilteredRegion("explosion_1.png"), loadFilteredRegion("explosion_2.png"),
                loadFilteredRegion("explosion_3.png"), loadFilteredRegion("explosion_4.png"),
                loadFilteredRegion("explosion_5.png"));
        enemyExplosion.setPlayMode(Animation.PlayMode.NORMAL);

        playerExplosion = new Animation<>(0.08f, 
                loadFilteredRegion("player_explosion_1.png"), loadFilteredRegion("player_explosion_2.png"),
                loadFilteredRegion("player_explosion_3.png"), loadFilteredRegion("player_explosion_4.png"));
        playerExplosion.setPlayMode(Animation.PlayMode.NORMAL);
    }

    private TextureRegion loadFilteredRegion(String filename) {
        if (!rawTextures.containsKey(filename)) {
            Texture t = new Texture(Gdx.files.internal("Textures/" + filename));
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            rawTextures.put(filename, t);
        }
        return new TextureRegion(rawTextures.get(filename));
    }

    private Animation<TextureRegion> buildLoop(String file1, String file2, float frameDuration) {
        TextureRegion r1 = loadFilteredRegion(file1);
        TextureRegion r2 = loadFilteredRegion(file2);
        Animation<TextureRegion> anim = new Animation<>(frameDuration, r1, r2);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    public void dispose() {
        for (Texture t : rawTextures.values()) {
            t.dispose();
        }
        rawTextures.clear();
    }
}

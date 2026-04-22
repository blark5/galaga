package io.github.myProject.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;

public class SoundRenderer implements GameObserver, Disposable {
    
    private Sound explosionSound;
    private Sound shootSound;
    private Sound hitSound;
    private Sound tractorBeamSound;
    
    private long tractorBeamSoundId = -1;

    public SoundRenderer() {
        explosionSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/Boom.wav"));
        shootSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/Shoot.wav"));
        hitSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/Hit.wav"));
        tractorBeamSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/Tractor_beam.wav"));
    }

    @Override
    public void update(GamePublisher publisher, String event) {
        if (event == null) return;
        
        // Always process cleanup events in case SFX is disabled while sounds are already looping
        if (event.startsWith("EFFECT_DESTROYED:")) {
            String effectType = event.split(":")[1];
            if (effectType.equals("TractorBeam")) {
                if (tractorBeamSoundId != -1) {
                    tractorBeamSound.stop(tractorBeamSoundId);
                    tractorBeamSoundId = -1;
                }
            }
        }
        
        if (!io.github.myProject.util.GameConfig.SFX_ENABLED) return;
        
        if (event.startsWith("ENTITY_DIED:")) {
            explosionSound.play(0.5f);
        } 
        else if (event.startsWith("EFFECT_CREATED:")) {
            String effectType = event.split(":")[1];
            if (effectType.contains("Projectile") || effectType.contains("Slug") || effectType.contains("Bolt")) {
                shootSound.play(0.3f);
            } else if (effectType.equals("TractorBeam")) {
                if (tractorBeamSoundId == -1) {
                    tractorBeamSoundId = tractorBeamSound.loop(0.4f);
                }
            }
        }
        else if (event.startsWith("ENTITY_HIT:")) {
            hitSound.play(0.4f);
        }
    }

    @Override
    public void dispose() {
        explosionSound.dispose();
        shootSound.dispose();
        hitSound.dispose();
        tractorBeamSound.dispose();
    }
}

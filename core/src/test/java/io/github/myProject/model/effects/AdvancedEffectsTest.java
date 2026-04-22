package io.github.myProject.model.effects;

import org.junit.jupiter.api.Test;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.util.Faction;
import io.github.myProject.model.physics.CollisionMediator;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for specialized game effects like Explosions and TractorBeams.
 * Verifies timing-based lifecycle management and area logic.
 */
public class AdvancedEffectsTest {

    /**
     * Verifies that an explosion finishing its animation cycle is correctly marked as finished.
     */
    @Test
    public void testExplosionTimerLogic() {
        Explosion expl = new Explosion(0, 0);
        
        assertFalse(expl.isFinished());
        
        // Simulating the passing of time past the 0.5f duration
        expl.update(0.6f);
        assertTrue(expl.isFinished());
    }

    /**
     * Verifies that PlayerExplosion follows the same basic lifecycle management as normal explosions.
     */
    @Test
    public void testPlayerExplosionProperties() {
        PlayerExplosion expl = new PlayerExplosion(0, 0);
        
        // Player explosions just stay slightly longer visually usually, verify base mechanics
        assertFalse(expl.isFinished());
        expl.update(2.0f);
        assertTrue(expl.isFinished());
    }

    /**
     * Verifies that the TractorBeam correctly tracks its lifespan and finishes after the timeout.
     */
    @Test
    public void testTractorBeamUpdateAndPull() {
        TractorBeam beam = new TractorBeam(100f, 500f);
        
        PlayerShip target = new PlayerShip(100, 100, Faction.PLAYER);
        
        // Tractor beam attaches to player automatically on hit, let's verify life bounds
        assertFalse(beam.isFinished());
        beam.update(3.5f); // Tractor beam lives max 3 seconds usually
        assertTrue(beam.isFinished());
    }

    /**
     * Verifies basic AreaEffect logic (tested via Explosion child) including point-in-bounds checking.
     */
    @Test
    public void testAreaEffectLogic() {
        // Since AreaEffect is abstract, we test its child Explosion
        Explosion expl = new Explosion(0, 0);
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        
        assertTrue(expl.isInside(player));
        
        // Mediator is handled internally, applyEffect natively checks for null
        expl.applyEffect(player); 
    }

    /**
     * Verifies that the explosion correctly notifies the mediator to deal damage 
     * and tracks hit entities to prevent multiple damage applications.
     */
    @Test
    public void testExplosionMediation() {
        Explosion expl = new Explosion(0, 0);
        CollisionMediator mockMediator = mock(CollisionMediator.class);
        expl.setMediator(mockMediator);
        
        PlayerShip player = new PlayerShip(0, 0, Faction.PLAYER);
        
        // First hit
        expl.applyEffect(player);
        verify(mockMediator).notify(eq(expl), eq("DEAL_DAMAGE"), eq(player));
        
        // Second hit (should be ignored by internal Set)
        expl.applyEffect(player);
        verify(mockMediator, times(1)).notify(any(), anyString(), any());
    }

    /**
     * Verifies that the TractorBeam correctly notifies the mediator when a hit occurs.
     */
    @Test
    public void testTractorBeamMediation() {
        TractorBeam beam = new TractorBeam(100, 100);
        CollisionMediator mockMediator = mock(CollisionMediator.class);
        beam.setMediator(mockMediator);
        
        PlayerShip player = new PlayerShip(100, 100, Faction.PLAYER);
        beam.applyEffect(player);
        
        verify(mockMediator).notify(eq(beam), eq("TRACTOR_BEAM_HIT"), eq(player));
    }

    /**
     * Verifies the TractorBeam's unique spatial check which uses twice its radius.
     */
    @Test
    public void testTractorBeamRange() {
        // Radius is 60, so effective range should be 120
        TractorBeam beam = new TractorBeam(0, 0);
        PlayerShip player = new PlayerShip(110, 0, Faction.PLAYER); // Within 120
        
        assertTrue(beam.isInside(player), "Player within double radius should be inside");
        
        player.getPosition().set(130, 0); // Outside 120
        assertFalse(beam.isInside(player), "Player outside double radius should be outside");
    }

    /**
     * Verifies coverage for various AreaEffect base class getters.
     */
    @Test
    public void testAreaEffectGetters() {
        Explosion expl = new Explosion(10, 20);
        assertEquals(10f, expl.getX());
        assertEquals(20f, expl.getY());
        assertEquals(40f, expl.getRadius());
        assertEquals(0f, expl.getStateTime());
    }
}

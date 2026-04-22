package io.github.myProject.model.factory;

import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Explosion;
import io.github.myProject.model.physics.CollisionMediator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class EffectCreatorTest {
    private CollisionMediator mediator;
    private EffectCreator effectCreator;

    @BeforeEach
    void setUp() {
        mediator = mock(CollisionMediator.class);
        effectCreator = new EffectCreator(mediator);
    }
    /**
     * Test case for creating a valid effect.
     */
    @Test
    void testCreateValidEffect() {
        GameEffect effect = effectCreator.create("Explosion", 100f, 200f);
        
        assertNotNull(effect, "Effect should not be null");
        assertTrue(effect instanceof Explosion, "Effect should be an instance of Explosion");
        assertEquals(mediator, effect.getMediator(), "Mediator should be correctly assigned to the effect");
    }
    /**
     * Test case for creating an invalid effect.
     */
    @Test
    void testCreateInvalidEffectThrowsException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            effectCreator.create("InvalidEffectName", 0f, 0f);
        });
        
        assertTrue(exception.getMessage().contains("Could not create effect"), "Exception message should indicate creation failure");
    }
}

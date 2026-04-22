package io.github.myProject.controller.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Gdx;
import io.github.myProject.controller.GameController;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.util.Faction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * validation for input systems.
 * Uses real player and command objects where possible.
 */
class InputTest {
    private InputInvoker inputInvoker;
    private PlayerShip player;
    private com.badlogic.gdx.Input mockInput;

    @BeforeEach
    void setUp() {

        player = new PlayerShip(300, 50, Faction.PLAYER);
        
        mockInput = mock(com.badlogic.gdx.Input.class);
        Gdx.input = mockInput;
        
        EffectCreator mockCreator = mock(EffectCreator.class);
        EntityManager mockEM = mock(EntityManager.class);
        GameController mockGC = mock(GameController.class);
        
        inputInvoker = new InputInvoker(player, mockCreator, mockEM, mockGC);
    }

    @Test
    void testMovement() {
        float initialX = player.getPosition().x;
        
        // Simulate LEFT key press
        when(mockInput.isKeyPressed(Input.Keys.LEFT)).thenReturn(true);
        inputInvoker.handleInput(0.1f);
        
        // Assert that the real player position changed
        assertTrue(player.getPosition().x < initialX);
    }

    @Test
    void testCommandIsolation() {
        GameController mockGC = mock(GameController.class);
        ExitCommand exit = new ExitCommand(mockGC);
        
        exit.execute(0f);
        
        // Verify the signal reached the controller
        verify(mockGC).requestExit();
    }
}

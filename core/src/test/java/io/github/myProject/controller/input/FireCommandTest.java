package io.github.myProject.controller.input;

import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.managers.ScoreManager;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.physics.CollisionManager;
import io.github.myProject.util.Faction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validates FireCommand behavior
 */
class FireCommandTest {

    @Test
    void testFireAddsProjectileToWorld() {
        CollisionManager cm = new CollisionManager();
        ScoreManager sm = new ScoreManager();
        FormationManager fm = new FormationManager();
        EffectCreator ec = new EffectCreator(cm);
        EntityManager em = new EntityManager(fm, sm, ec);
        
        PlayerShip player = new PlayerShip(300, 50, Faction.PLAYER);
        player.setMediator(cm);
        
        FireCommand command = new FireCommand(player, ec, em);
        
        // 2. Capture initial state
        int initialCount = em.getEffectRegistry().getItems().size;
        
        // 3. Execute fire (triggers real spawn logic)
        command.execute(0.1f);
        
        // 4. Verify the registry was physically updated
        int finalCount = em.getEffectRegistry().getItems().size;
        assertEquals(initialCount + 1, finalCount, "A real projectile should now exist in the EntityManager");
    }
}

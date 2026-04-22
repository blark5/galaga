package io.github.myProject.model.factory;

import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.physics.CollisionMediator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class EnemyCreatorTest {
    private CollisionMediator mediator;
    private EnemyCreator enemyCreator;

    @BeforeEach
    void setUp() {
        mediator = mock(CollisionMediator.class);
        enemyCreator = new EnemyCreator(mediator);
    }
    /**
     * Test case for creating a valid enemy.
     */
    @Test
    void testCreateValidEnemy() {
        GameEntity entity = enemyCreator.create("Bee", 300f, 400f);
        
        assertNotNull(entity, "Entity should not be null");
        assertTrue(entity instanceof Bee, "Entity should be an instance of Bee");
        assertEquals(mediator, entity.getMediator(), "Mediator should be correctly assigned to the entity");
    }
    /**
     * Test case for creating an invalid enemy.
     */
    @Test
    void testCreateInvalidEnemyThrowsException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            enemyCreator.create("NonExistentEnemy", 0f, 0f);
        });
        
        assertTrue(exception.getMessage().contains("Could not create enemy"), "Exception message should indicate creation failure");
    }
}

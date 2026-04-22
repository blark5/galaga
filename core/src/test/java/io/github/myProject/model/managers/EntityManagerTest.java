package io.github.myProject.model.managers;

import com.badlogic.gdx.utils.Array;
import io.github.myProject.model.effects.AreaEffect;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.model.entities.Bee;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.state.BeingCapturedState;
import io.github.myProject.model.entities.state.NormalState;
import io.github.myProject.model.entities.state.CapturedState;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.util.Faction;
import io.github.myProject.util.events.GameObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation for {@link EntityManager}.
 * Covers core entity coordination, specialized Boss rescue mechanics, 
 * and effect lifecycle automation.
 */
class EntityManagerTest {
    private EntityManager entityManager;
    private FormationManager mockFormation;
    private ScoreManager mockScore;
    private EffectCreator mockCreator;

    @BeforeEach
    void setUp() {
        mockFormation = mock(FormationManager.class);
        mockScore = mock(ScoreManager.class);
        mockCreator = mock(EffectCreator.class);
        entityManager = new EntityManager(mockFormation, mockScore, mockCreator);
        
        GameEffect mockEffect = mock(GameEffect.class);
        when(mockCreator.create(anyString(), anyFloat(), anyFloat())).thenReturn(mockEffect);
    }

    /**
     * Verifies that living entities and effects receive their update signals.
     */
    @Test
    void testStandardUpdate() {
        PlayerShip mockPlayer = mock(PlayerShip.class);
        when(mockPlayer.isAlive()).thenReturn(true);
        when(mockPlayer.getPosition()).thenReturn(new com.badlogic.gdx.math.Vector2());
        
        entityManager.addEntity(mockPlayer);
        entityManager.update(0.1f);
        
        verify(mockPlayer).update(0.1f);
    }

    /**
     * Verifies that killing an EnemyShip triggers formation release and score updates.
     */
    @Test
    void testEnemyDeathHandling() {
        Bee bee = new Bee(100, 100);
        bee.setAlive(false);

        entityManager.addEntity(bee);
        entityManager.update(0.1f);

        verify(mockFormation).freeSlot(any());
        verify(mockScore).registerKill(eq("Bee"), anyInt());
        // Verify explosion was added to the effect registry
        assertEquals(1, entityManager.getEffectRegistry().getItems().size);
    }

    /**
     * Verifies specialized Boss death logic, including TractorBeam cleanup.
     */
    @Test
    void testBossDeathCleanup() {
        Boss boss = new Boss(100, 100);
        boss.setAlive(false);
        
        // Define a named static class to ensure getSimpleName() works as expected
        class TractorBeam extends GameEffect {
            public TractorBeam() { super(0.0f); }
            @Override public void applyEffect(GameEntity target) {}
        }
        TractorBeam realBeam = new TractorBeam();
        entityManager.addEffect(realBeam);

        entityManager.addEntity(boss);
        entityManager.update(0.1f);

        // Beam should be gone
        assertFalse(entityManager.getEffectRegistry().getItems().contains(realBeam, true));
    }

    /**
     * Verifies the "Rescue" mechanics where a captured ship is freed or re-merged.
     */
    @Test
    void testPlayerRescueFlow() {
        // Scenario A: Freeing from BeingCaptured
        Boss bossA = new Boss(100, 100);
        bossA.setAlive(false);
        PlayerShip capturedA = new PlayerShip(100, 100, Faction.PLAYER);
        capturedA.changeState(new BeingCapturedState());
        bossA.setCapturedPrize(capturedA);

        entityManager.addEntity(bossA);
        entityManager.addEntity(capturedA);
        entityManager.update(0.1f);
        assertTrue(capturedA.isInState("NORMAL"));
        
        // Scenario B: Re-merging into DualState
        // Use a fresh manager to avoid interference from Scenario A's rescued ship
        EntityManager managerB = new EntityManager(mockFormation, mockScore, mockCreator);
        
        Boss bossB = new Boss(200, 200);
        bossB.setAlive(false);
        
        PlayerShip activePlayer = new PlayerShip(300, 300, Faction.PLAYER);
        activePlayer.changeState(new NormalState());
        
        PlayerShip rescued = new PlayerShip(400, 400, Faction.PLAYER);
        rescued.changeState(new CapturedState());
        bossB.setCapturedPrize(rescued);

        managerB.addEntity(activePlayer);
        managerB.addEntity(rescued);
        managerB.addEntity(bossB);
        
        managerB.update(0.1f);
        
        assertTrue(activePlayer.isInState("DUAL"), "Active player should have merged into DUAL state");
        assertFalse(managerB.getEntityRegistry().getItems().contains(rescued, true), "Rescued ship should be removed");
    }

    /**
     * Verifies lifecycle management for Projectiles and AreaEffects.
     */
    @Test
    void testEffectLifecycles() {
        Projectile mockProj = mock(Projectile.class);
        entityManager.addEffect((GameEffect)mockProj);
        
        AreaEffect mockAE = mock(AreaEffect.class);
        when(mockAE.isFinished()).thenReturn(true);
        entityManager.addEffect((GameEffect)mockAE);
        
        entityManager.update(0.1f);
        
        verify(mockProj).move(0.1f);
        verify(mockAE).update(0.1f);
        assertFalse(entityManager.getEffectRegistry().getItems().contains((GameEffect)mockAE, true));
    }

    /**
     * Verifies filtering and notification logic.
     */
    @Test
    void testUtilities() {
        GameObserver mockObserver = mock(GameObserver.class);
        entityManager.addObserver(mockObserver);
        
        Bee bee = new Bee(0,0);
        bee.setAlive(false);
        entityManager.addEntity(bee);
        
        entityManager.update(0.1f);
        verify(mockObserver, atLeastOnce()).update(eq(entityManager), contains("ENTITY_DIED:Bee"));

        Array<Bee> bees = new Array<>();
        entityManager.getEntitiesByType(Bee.class, bees);
        assertTrue(bees.isEmpty());
        
        PlayerShip player = new PlayerShip(0,0, Faction.PLAYER);
        entityManager.addEntity(player);
        Array<PlayerShip> players = new Array<>();
        entityManager.getEntitiesByType(PlayerShip.class, players);
        assertEquals(1, players.size);
    }
}

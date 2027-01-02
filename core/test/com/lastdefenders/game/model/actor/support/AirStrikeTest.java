package com.lastdefenders.game.model.actor.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.utils.Array;
import com.lastdefenders.game.model.actor.groups.EnemyGroup;
import com.lastdefenders.game.model.actor.interfaces.Attacker;
import com.lastdefenders.game.model.actor.projectile.Rocket;
import com.lastdefenders.game.model.actor.combat.enemy.EnemyTank;
import com.lastdefenders.game.model.command.CommandPointConfig.SupportConfig;
import testutil.TestUtil;
import com.lastdefenders.game.model.actor.support.AirStrike.AirStrikeLocation;
import com.lastdefenders.game.service.factory.ProjectileFactory;
import com.lastdefenders.game.service.factory.SupportActorFactory.SupportActorPool;
import com.lastdefenders.sound.SoundPlayer;
import com.lastdefenders.util.Resources;
import com.lastdefenders.util.datastructures.Dimension;
import com.lastdefenders.util.datastructures.pool.LDVector2;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import testutil.ResourcesMock;

/**
 * Created by Eric on 5/22/2017.
 */

public class AirStrikeTest {

    private static Application previousApp;
    private static Audio previousAudio;
    private static Files previousFiles;

    @SuppressWarnings("unchecked")
    private SupportActorPool<AirStrike> poolMock = mock(SupportActorPool.class);
    private Rocket rocketMock = mock(Rocket.class);
    private Resources resourcesMock = ResourcesMock.create();

    @BeforeAll
    public static void initAirStrikeTest() {

        // Initialize the headless application before saving its globals.
        TestUtil.getResources();
        previousApp = Gdx.app;
        previousAudio = Gdx.audio;
        previousFiles = Gdx.files;
        Gdx.app = mock(Application.class);
        Gdx.audio = mock(Audio.class);
        Gdx.files = mock(Files.class);
    }

    @AfterAll
    public static void restoreGdx() {
        Gdx.app = previousApp;
        Gdx.audio = previousAudio;
        Gdx.files = previousFiles;
    }
    public AirStrike createAirStrike() {

        ProjectileFactory projectileFactoryMock = mock(ProjectileFactory.class);
        doReturn(rocketMock).when(projectileFactoryMock).loadProjectile(Rocket.class);


        SoundPlayer soundPlayerMock = mock(SoundPlayer.class);
        Array<AirStrikeLocation> locations = getAirStrikeLocations(AirStrike.MAX_AIRSTRIKES);
        SupportConfig config = new SupportConfig();
        config.range = 82;
        config.attack = 10;
        config.stripArmor = true;
        config.controlDurationSeconds = 0.75f;
        config.movementScale = 0;
        AirStrike airStrike =  new AirStrike(poolMock, new EnemyGroup(), projectileFactoryMock,
            resourcesMock.getTexture(""), resourcesMock.getTexture(""),locations, soundPlayerMock,
            config);

        AirStrike airStrikeSpy = spy(airStrike);
        doReturn(new Group()).when(airStrikeSpy).getParent();

        return airStrikeSpy;
    }

    private Array<AirStrikeLocation> getAirStrikeLocations(int count){
        Array<AirStrikeLocation> locations = new Array<>();
        for(int i = 0; i < count; i++){
            AirStrikeLocation location = new AirStrikeLocation(mock(TextureRegion.class));
            locations.add(location);
        }

        return locations;
    }

    @Test
    public void airStrikeTest1() {

        AirStrike airStrike = createAirStrike();
        LDVector2 airStrikeLocation1 = new LDVector2(100,100);
        LDVector2 airStrikeLocation2 = new LDVector2(200,200);
        LDVector2 airStrikeLocation3 = new LDVector2(300,300);

        airStrike.initialize();
        assertFalse(airStrike.isReadyToBegin());
        airStrike.setPlacement(airStrikeLocation1);

        Batch batch = mock(Batch.class);
        airStrike.getParent().getChildren().first().draw(batch, 1f);
        verify(batch).draw(any(TextureRegion.class),
            anyFloat(), anyFloat(), anyFloat(), anyFloat(), eq(164f), eq(164f),
            eq(1f), eq(1f), eq(0f));
        airStrike.setPlacement(airStrikeLocation2);
        assertFalse(airStrike.isReadyToBegin());
        airStrike.setPlacement(airStrikeLocation3);
        assertTrue(airStrike.isReadyToBegin());

        assertFalse(airStrike.isActive());

        airStrike.ready();

        assertTrue(airStrike.isActive());
        assertEquals(new LDVector2(-airStrike.getWidth() / 2, Resources.VIRTUAL_HEIGHT / 2),
            airStrike.getPositionCenter());

        verify(rocketMock, times(3))
            .initialize(any(Attacker.class), any(LDVector2.class), any(Dimension.class),
                eq(82f));

        airStrike.act(AirStrike.AIRSTRIKE_DURATION / 2);
        verify(poolMock, never()).free(airStrike);
        airStrike.act(AirStrike.AIRSTRIKE_DURATION / 2);
        // Act a second time so that the FreeActorAction is called
        airStrike.act(0.0001f);
        verify(poolMock, times(1)).free(airStrike);

    }

    @Test
    public void explosionStripsArmorAndInterruptsEnemies() {
        AirStrike airStrike = createAirStrike();
        EnemyTank tank = (EnemyTank) TestUtil.createEnemy(EnemyTank.class, true);
        tank.setPositionCenter(100, 100);
        tank.setActive(true);
        tank.setDead(false);
        tank.setHasArmor(true);
        airStrike.getEnemyGroup().addActor(tank);

        airStrike.onExplosion(new com.badlogic.gdx.math.Vector2(100, 100), 60);

        assertFalse(tank.hasArmor());
        assertEquals(0f, tank.getMovementScale(), TestUtil.DELTA);
        tank.setPositionCenter(-100, -100);
        tank.act(0.75f);
        assertEquals(1f, tank.getMovementScale(), TestUtil.DELTA);
    }
}

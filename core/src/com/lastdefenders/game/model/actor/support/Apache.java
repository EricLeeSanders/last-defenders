package com.lastdefenders.game.model.actor.support;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.DelayAction;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.badlogic.gdx.scenes.scene2d.actions.SequenceAction;
import com.badlogic.gdx.utils.Align;
import com.lastdefenders.game.model.actor.ai.TowerAI;
import com.lastdefenders.game.model.actor.ai.towerai.ClosestEnemyAI;
import com.lastdefenders.game.model.actor.combat.enemy.Enemy;
import com.lastdefenders.game.model.actor.combat.enemy.EnemyTank;
import com.lastdefenders.game.helper.CollisionDetection;
import com.lastdefenders.game.model.actor.interfaces.ArmorPiercing;
import com.lastdefenders.game.model.command.CommandPointConfig.SupportConfig;
import com.lastdefenders.game.model.actor.groups.EnemyGroup;
import com.lastdefenders.game.model.actor.interfaces.Targetable;
import com.lastdefenders.game.model.actor.projectile.Bullet;
import com.lastdefenders.game.service.factory.ProjectileFactory;
import com.lastdefenders.game.service.factory.SupportActorFactory.SupportActorPool;
import com.lastdefenders.sound.LDSound;
import com.lastdefenders.sound.SoundPlayer;
import com.lastdefenders.util.ActorUtil;
import com.lastdefenders.util.Logger;
import com.lastdefenders.util.Resources;
import com.lastdefenders.util.action.LDOneTimeAction;
import com.lastdefenders.util.datastructures.Dimension;
import com.lastdefenders.util.datastructures.pool.LDVector2;
import com.lastdefenders.util.UtilPool;

public class Apache extends CombatSupportActor implements ArmorPiercing {

    private static final float FRAME_DURATION = 0.05f;
    private static final float ATTACK_SPEED = 0.2f;
    private static final float MOVE_SPEED = 200f;
    private static final Dimension BULLET_SIZE = new Dimension(5, 5);
    private static final Vector2 GUN_POS = UtilPool.getVector2(0, 0);
    private static final Dimension TEXTURE_SIZE = new Dimension(150, 116);

    private boolean readyToAttack;
    private float attackCounter;
    private ProjectileFactory projectileFactory;
    private SoundPlayer soundPlayer;
    private TowerAI ai = new ClosestEnemyAI();
    private Animation<TextureRegion> movementAnimation;
    private float movementAnimationStateTime;
    private final float activeDuration;
    private final boolean prioritizeTanks;

    public Apache(SupportActorPool<Apache> pool, EnemyGroup enemyGroup,
        ProjectileFactory projectileFactory, TextureRegion stationaryTextureRegion,
        TextureRegion[] textureRegions, TextureRegion rangeTexture, SoundPlayer soundPlayer,
        SupportConfig config) {

        super(pool, enemyGroup, stationaryTextureRegion, TEXTURE_SIZE, rangeTexture, config, GUN_POS);
        this.soundPlayer = soundPlayer;
        this.projectileFactory = projectileFactory;

        movementAnimation = new Animation<>(FRAME_DURATION, textureRegions);
        movementAnimation.setPlayMode(Animation.PlayMode.LOOP);
        attackCounter = ATTACK_SPEED;
        activeDuration = config.durationSeconds;
        prioritizeTanks = config.prioritizeTanks;

    }

    @Override
    public void ready() {

        Logger.info("Apache: initializing");
        setShowRange(false);
        LDVector2 placePosition = UtilPool.getVector2(getPositionCenter());
        LDVector2 centerPos = UtilPool.getVector2(-this.getWidth(), Resources.VIRTUAL_HEIGHT / 2);
        setPositionCenter(centerPos);

        LDVector2 destination = UtilPool.getVector2(placePosition);
        setRotation(ActorUtil.calculateRotation(destination, getPositionCenter()));

        createInitialActions(destination);

        UtilPool.freeObjects(centerPos, destination, placePosition);

        soundPlayer.play(LDSound.Type.HELICOPTER_HOVER);
    }

    /**
     * Creates the initial actions.
     * <br>
     * The initial actions are in the following {@link SequenceAction}:
     * <ol>
     *  <li>{@link MoveToAction} - Move to the destination</li>
     *  <li>{@link LDOneTimeAction} - set ready to attack</li>
     *  <li>{@link DelayAction} - Remain on station for the configured duration</li>
     *  <li>{@link LDOneTimeAction} - exit stage</li>
     * </ol>
     *
     * @param destination - the destination to move to
     */
    private void createInitialActions(LDVector2 destination){

        SequenceAction sequenceAction = Actions.sequence();

        float duration = destination.dst(getPositionCenter()) / MOVE_SPEED;
        MoveToAction moveToAction = Actions
            .moveTo(destination.x, destination.y, duration, Interpolation.linear);
        moveToAction.setAlignment(Align.center);

        sequenceAction.addAction(moveToAction);
        sequenceAction.addAction(new LDOneTimeAction(){
            @Override
            public void action() {
                setReadyToAttack(true);
            }
        });
        sequenceAction.addAction(Actions.delay(activeDuration));
        sequenceAction.addAction(new LDOneTimeAction() {
            @Override
            public void action() {
                setReadyToAttack(false);
                exitStage();
            }
        });

        addAction(sequenceAction);
    }

    @Override
    public void reset() {

        Logger.info("Apache: resetting");
        setReadyToAttack(false);
        attackCounter = ATTACK_SPEED;
        super.reset();
    }

    @Override
    public void act(float delta) {

        super.act(delta);
        movementAnimationStateTime += delta;
        setTextureRegion(movementAnimation.getKeyFrame(movementAnimationStateTime, true));

        if (isReadyToAttack()) {
            attackHandler(delta);
        }
    }

    private void attackHandler(float delta) {

        Targetable target = findTarget();
        attackCounter += delta;
        if (target != null && !target.isDead()) {
            setRotation(
                ActorUtil.calculateRotation(target.getPositionCenter(), getPositionCenter()));
            if (attackCounter >= ATTACK_SPEED) {
                attackCounter = 0;
                attackTarget(target);
            }
        }
    }

    private void exitStage() {

        Logger.info("Apache: exiting stage");
        LDVector2 destination = UtilPool.getVector2(-getWidth(), Resources.VIRTUAL_HEIGHT / 2);

        float duration = destination.dst(getPositionCenter()) / MOVE_SPEED;
        MoveToAction moveToAction = Actions
            .moveTo(destination.x, destination.y, duration, Interpolation.linear);
        moveToAction.setAlignment(Align.center);

        addAction(
            Actions.sequence(
                moveToAction,
                new LDOneTimeAction() {
                    @Override
                    public void action() {
                        freeActor();
                    }
                }
            ));

        setRotation(ActorUtil.calculateRotation(destination, getPositionCenter()));
        destination.free();
        setActive(false);

        soundPlayer.play(LDSound.Type.HELICOPTER_HOVER);
    }

    private Targetable findTarget() {
        if (prioritizeTanks) {
            Enemy bestTank = null;
            for (Actor actor : getEnemyGroup().getChildren()) {
                if (!(actor instanceof EnemyTank)) {
                    continue;
                }
                EnemyTank enemy = (EnemyTank) actor;
                if (!enemy.isDead() && enemy.isActive()
                    && CollisionDetection.shapesIntersect(enemy.getBody(), getRangeShape())
                    && (bestTank == null
                    || enemy.getLengthToEnd() < bestTank.getLengthToEnd())) {
                    bestTank = enemy;
                }
            }
            if (bestTank != null) {
                return bestTank;
            }
        }
        return ai.findTarget(this, getEnemyGroup().getChildren());
    }

    private void attackTarget(Targetable target) {

        if (target != null && !target.isDead()) {
            soundPlayer.play(LDSound.Type.MACHINE_GUN_SHOT);
            projectileFactory.loadProjectile(Bullet.class).initialize(this, target, BULLET_SIZE);
        }

    }

    public boolean isReadyToAttack() {

        return readyToAttack;
    }

    private void setReadyToAttack(boolean readyToAttack) {

        this.readyToAttack = readyToAttack;
    }

}

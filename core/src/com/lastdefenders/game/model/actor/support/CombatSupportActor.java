package com.lastdefenders.game.model.actor.support;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;
import com.lastdefenders.game.helper.CollisionDetection;
import com.lastdefenders.game.model.actor.combat.enemy.Enemy;
import com.lastdefenders.game.model.actor.groups.EnemyGroup;
import com.lastdefenders.game.model.actor.interfaces.Attacker;
import com.lastdefenders.game.service.factory.SupportActorFactory.SupportActorPool;
import com.lastdefenders.util.ActorUtil;
import com.lastdefenders.game.model.command.CommandPointConfig.SupportConfig;
import com.lastdefenders.util.datastructures.Dimension;
import com.lastdefenders.util.datastructures.pool.LDVector2;
import com.lastdefenders.util.UtilPool;

public abstract class CombatSupportActor extends SupportActor implements Attacker {

    private final SupportConfig config;
    private Vector2 gunPos;
    private Vector2 rotatedGunPos = UtilPool.getVector2();
    private EnemyGroup enemyGroup;

    CombatSupportActor(SupportActorPool<? extends SupportActor> pool, EnemyGroup enemyGroup, TextureRegion textureRegion,
        Dimension textureSize, TextureRegion rangeTexture, SupportConfig config,
        Vector2 gunPos) {

        super(rangeTexture, textureRegion, textureSize, pool, config.range);
        this.config = config;
        this.gunPos = gunPos;
        this.enemyGroup = enemyGroup;
    }

    public EnemyGroup getEnemyGroup() {

        return enemyGroup;
    }

    @Override
    public Circle getRangeShape() {
        return super.getRangeShape();
    }

    @Override
    public Vector2 getGunPos() {

        Vector2 centerPos = getPositionCenter();
        LDVector2 rotatedCoords = ActorUtil
            .calculateRotatedCoords((getPositionCenter().x + gunPos.x),
                (getPositionCenter().y + gunPos.y), centerPos.x, centerPos.y,
                Math.toRadians(getRotation()));
        rotatedGunPos.set(rotatedCoords.x, rotatedCoords.y);
        rotatedCoords.free();
        return rotatedGunPos;
    }

    @Override
    public float getAttack() {

        return config.attack;
    }

    public void onExplosion(Vector2 position, float radius) {
        Circle area = new Circle(position, radius);
        for (Enemy enemy : enemyGroup.getCastedChildren()) {
            if (!enemy.isDead() && enemy.isActive()
                && CollisionDetection.shapesIntersect(enemy.getBody(), area)) {
                if (config.stripArmor && enemy.hasArmor()) {
                    enemy.setHasArmor(false);
                }
                enemy.applyMovementControl(config.movementScale, config.controlDurationSeconds);
            }
        }
    }

}

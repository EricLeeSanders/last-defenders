package com.lastdefenders.game.model;

import com.badlogic.gdx.utils.SnapshotArray;
import com.lastdefenders.game.model.command.CommandPointConfig;
import com.lastdefenders.game.model.command.CommandPointManager;
import com.lastdefenders.util.Logger;

/**
 * Represents the player
 *
 * @author Eric
 */
public class Player {

    private int money = 350;
    private int lives = 20;
    private int waveCount = 1;
    private CommandPointManager commandPointManager;
    private final SnapshotArray<PlayerObserver> observers = new SnapshotArray<>();

    public void attachObserver(PlayerObserver observer) {

        observers.add(observer);
    }

    private void notifyObservers() {

        Logger.info("Player: notifying observers");
        Object[] objects = observers.begin();
        for (int i = observers.size - 1; i >= 0; i--) {
            PlayerObserver observer = (PlayerObserver) objects[i];
            observer.playerAttributeChange();
        }
        observers.end();
    }

    public int getWavesCompleted() {

        return waveCount - 1;
    }

    public int getWaveCount() {

        return waveCount;
    }

    public void setWaveCount(int waveCount) {

        this.waveCount = waveCount;
        notifyObservers();
    }

    public int getMoney() {

        return money;
    }

    private void setMoney(int money) {

        Logger.info("Player: set money: " + money);
        this.money = money;
        notifyObservers();
    }

    public int getLives() {

        return lives;
    }

    public void enemyReachedEnd() {

        if (lives > 0) {
            lives--;
        }
        notifyObservers();
    }


    public void spendMoney(int amount) {

        setMoney(getMoney() - amount);
    }

    public void giveMoney(int amount) {

        setMoney(getMoney() + amount);
    }

    public boolean hasEnoughMoney(int cost){
        return this.money >= cost;
    }

    public void initializeCommandPoints(CommandPointConfig config) {
        commandPointManager = new CommandPointManager(config, lives);
        notifyObservers();
    }

    public void startCommandPointWave() {
        requireCommandPointManager().startWave(lives);
        notifyObservers();
    }

    public void completeCommandPointWave() {
        requireCommandPointManager().completeWave(lives);
        notifyObservers();
    }

    public void towerDestroyed() {
        requireCommandPointManager().recordTowerDestroyed();
    }

    public void spendCommandPoints(int amount) {
        requireCommandPointManager().spend(amount);
        notifyObservers();
    }

    public boolean hasEnoughCommandPoints(int cost) {
        return requireCommandPointManager().hasEnough(cost);
    }

    public int getCommandPoints() {
        return requireCommandPointManager().getPoints();
    }

    public int getMaximumCommandPoints() {
        return requireCommandPointManager().getMaximumPoints();
    }

    public CommandPointManager getCommandPointManager() {
        return requireCommandPointManager();
    }

    private CommandPointManager requireCommandPointManager() {
        if (commandPointManager == null) {
            throw new IllegalStateException("Command points have not been initialized");
        }
        return commandPointManager;
    }

}

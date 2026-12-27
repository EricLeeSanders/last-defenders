package com.lastdefenders.game.ui.view;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.lastdefenders.game.model.actor.support.AirStrike;
import com.lastdefenders.game.model.actor.support.Apache;
import com.lastdefenders.game.model.actor.support.LandMine;
import com.lastdefenders.game.model.actor.support.SupportActor;
import com.lastdefenders.game.model.actor.support.SupportActorCooldown;
import com.lastdefenders.game.model.actor.support.supplydrop.SupplyDrop;
import com.lastdefenders.game.ui.presenter.SupportPresenter;
import com.lastdefenders.game.ui.view.interfaces.ISupportView;
import com.lastdefenders.game.ui.view.widgets.SupportButton;
import com.lastdefenders.util.Logger;
import com.lastdefenders.util.Resources;
import com.lastdefenders.util.datastructures.pool.LDVector2;
import com.lastdefenders.util.UtilPool;
import java.util.Map;

/**
 * View class for Support. Shows Support window as well as the options to
 * place the various Support actors.
 *
 * @author Eric
 */
public class SupportView extends Group implements ISupportView, InputProcessor {

    private ImageButton btnPlacingCancel;
    private ImageButton btnPlace;
    private SupportPresenter presenter;
    private Group choosingGroup;
    private Label lblSupportPoints;
    private Resources resources;
    private  Map<Class<? extends SupportActor>, SupportActorCooldown> cooldownsMap;

    public SupportView(SupportPresenter presenter, Resources resources, Map<Class<? extends SupportActor>, SupportActorCooldown> cooldownsMap) {

        this.presenter = presenter;
        this.resources = resources;
        this.cooldownsMap = cooldownsMap;
        this.setTransform(false);
    }

    public void init()
    {

        choosingGroup = new Group();
        choosingGroup.setTransform(false);
        addActor(choosingGroup);
        createControls();
    }

    /**
     * Creates the controls
     */
    private void createControls() {

        Logger.info("Support View: creating controls");

        Skin skin = resources.getSkin();

        Table container = new Table();
        container.setTransform(false);
        container.setSize(getStage().getViewport().getWorldWidth(), getStage().getViewport().getWorldHeight());
        choosingGroup.addActor(container);
        Table supportTable = new Table();
        supportTable.setTransform(false);
        // table.debug();

        final ScrollPane scroll = new ScrollPane(supportTable, skin);
        supportTable.defaults().expandX();

        container.add(scroll).expand().fill().colspan(1);
        container.setBackground(skin.getDrawable("main-panel"));

        Label lblTitle = new Label("Support", skin);
        lblTitle.setAlignment(Align.center);
        lblTitle.setFontScale(.9f * resources.getFontScale());
        float lblTitleX = container.getX(Align.center);
        float lblTitleY = container.getY(Align.top) - 30;
        lblTitle.setPosition(lblTitleX, lblTitleY, Align.center);
        choosingGroup.addActor(lblTitle);

        Image imgSupportPoints = new Image(skin.getAtlas().findRegion("support-points"));
        imgSupportPoints.setScaling(Scaling.fit);
        imgSupportPoints.setBounds(100, 20, 28, 32);
        choosingGroup.addActor(imgSupportPoints);

        LabelStyle supportPointStyle = new LabelStyle(skin.get(LabelStyle.class));
        lblSupportPoints = new Label("Support Points: 0/0", supportPointStyle);
        lblSupportPoints.setSize(360, 52);
        lblSupportPoints.setPosition(135, 10);
        lblSupportPoints.setAlignment(Align.left);
        lblSupportPoints.setFontScale(0.5f * resources.getFontScale());
        choosingGroup.addActor(lblSupportPoints);

        SupportButton landmineButton = new SupportButton(skin, "Landmine", LandMine.class,
            presenter.getSupportCost(LandMine.class), resources.getFontScale(),
            cooldownsMap.get(LandMine.class), presenter);
        supportTable.add(landmineButton).size(133, 100).spaceBottom(5);
        setLandmineListener(landmineButton);

        SupportButton supplydropButton = new SupportButton(skin, "Supply Drop", SupplyDrop.class,
            presenter.getSupportCost(SupplyDrop.class), resources.getFontScale(), cooldownsMap.get(SupplyDrop.class), presenter);
        supportTable.add(supplydropButton).size(133, 100).spaceBottom(5);
        setSupplyDropListener(supplydropButton);

        SupportButton airstrikeButton = new SupportButton(skin, "Airstrike", AirStrike.class,
            presenter.getSupportCost(AirStrike.class), resources.getFontScale(),
            cooldownsMap.get(AirStrike.class), presenter);
        supportTable.add(airstrikeButton).size(133, 100).spaceBottom(5);
        setAirStrikeListener(airstrikeButton);

        supportTable.row();

        SupportButton apacheButton = new SupportButton(skin, "Apache", Apache.class,
            presenter.getSupportCost(Apache.class), resources.getFontScale(),
            cooldownsMap.get(Apache.class), presenter);
        supportTable.add(apacheButton).size(133, 100).spaceBottom(5);
        setApacheListener(apacheButton);

        ImageButton btnCancel = new ImageButton(skin, "cancel");
        setCancelListener(btnCancel);
        btnCancel.setSize(64, 64);
        btnCancel.getImageCell().size(35, 36);
        btnCancel.getImage().setScaling(Scaling.stretch);
        btnCancel.setPosition(getStage().getViewport().getWorldWidth() - 75, getStage().getViewport().getWorldHeight() - 75);
        choosingGroup.addActor(btnCancel);

        btnPlace = new ImageButton(skin, "select");
        btnPlace.setSize(50, 50);
        btnPlace.getImageCell().size(30, 23);
        btnPlace.getImage().setScaling(Scaling.stretch);
        btnPlace.setPosition(getStage().getViewport().getWorldWidth() - 60, 10);
        setPlaceListener();
        addActor(btnPlace);

        btnPlacingCancel = new ImageButton(skin, "cancel");
        btnPlacingCancel.setSize(50, 50);
        btnPlacingCancel.getImageCell().size(25, 26);
        btnPlacingCancel.getImage().setScaling(Scaling.stretch);
        btnPlacingCancel.setPosition(getStage().getViewport().getWorldWidth() - 60, btnPlace.getY() + 60);
        setCancelListener(btnPlacingCancel);
        addActor(btnPlacingCancel);

        Logger.info("Support View: controls created");
    }


    private void setLandmineListener(final SupportButton supportButton) {

        supportButton.addListener(new ActorGestureListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {

                super.touchUp(event, x, y, pointer, button);
                presenter.createSupportActor(LandMine.class);
            }
        });

    }

    private void setSupplyDropListener(SupportButton button) {

        button.addListener(new ActorGestureListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {

                super.touchUp(event, x, y, pointer, button);
                presenter.createSupportActor(SupplyDrop.class);
            }
        });
    }

    private void setAirStrikeListener(SupportButton button) {

        button.addListener(new ActorGestureListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {

                super.touchUp(event, x, y, pointer, button);
                presenter.createSupportActor(AirStrike.class);
            }
        });
    }

    private void setApacheListener(final SupportButton supportButton) {

        supportButton.addListener(new ActorGestureListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {

                super.touchUp(event, x, y, pointer, button);
                presenter.createSupportActor(Apache.class);
            }
        });
    }

    private void setPlaceListener() {

        btnPlace.addListener(new ClickListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {

                super.touchUp(event, x, y, pointer, button);
                presenter.finishPlacement();
            }
        });
    }

    private void setCancelListener(Button button) {

        button.addListener(new ClickListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {

                super.touchUp(event, x, y, pointer, button);
                presenter.cancel();
            }
        });
    }

    @Override
    public boolean keyDown(int keycode) {

        return false;
    }

    @Override
    public boolean keyUp(int keycode) {

        return false;
    }

    @Override
    public boolean keyTyped(char character) {

        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        LDVector2 coords = (LDVector2) this.getStage()
            .screenToStageCoordinates(UtilPool.getVector2(screenX, screenY));
        presenter.screenTouch(screenX, screenY, "TouchDown");
        coords.free();
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }
    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {

        LDVector2 coords = (LDVector2) this.getStage()
            .screenToStageCoordinates(UtilPool.getVector2(screenX, screenY));
        presenter.screenTouch(screenX, screenY, "Dragged");
        coords.free();
        return false;

    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {

        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {

        return false;
    }

    @Override
    public void supportState() {

        lblSupportPoints.setText("Support Points: " + presenter.getPlayerCommandPoints() + "/"
            + presenter.getMaximumCommandPoints());
        choosingGroup.setVisible(true);
        btnPlacingCancel.setVisible(false);
        this.setVisible(true);
    }

    @Override
    public void placingSupportState() {

        btnPlacingCancel.setVisible(true);
        choosingGroup.setVisible(false);
    }

    @Override
    public void standByState() {

        btnPlacingCancel.setVisible(false);
        choosingGroup.setVisible(false);
        btnPlace.setVisible(false);
        this.setVisible(false);

    }

    @Override
    public void showBtnPlace() {

        btnPlace.setVisible(true);
    }

}

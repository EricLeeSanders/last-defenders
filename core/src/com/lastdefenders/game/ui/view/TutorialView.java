package com.lastdefenders.game.ui.view;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton.ImageButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.lastdefenders.game.ui.presenter.TutorialPresenter;
import com.lastdefenders.game.ui.view.interfaces.ITutorialView;
import com.lastdefenders.util.Resources;

/**
 * Created by Eric on 5/4/2018.
 */

public class TutorialView extends Group implements ITutorialView, InputProcessor {

    private TextureAtlas tutorialAtlas;
    private TutorialPresenter presenter;
    private Resources resources;

    public TutorialView(TutorialPresenter presenter, TextureAtlas tutorialAtlas, Resources resources){
        this.presenter = presenter;
        this.tutorialAtlas = tutorialAtlas;
        this.resources = resources;
    }

    @Override
    public void showTutorialScreen(ImageButton button, String tutorialScreenName){

        TextureRegion tutorialScreen = tutorialAtlas.findRegion(tutorialScreenName);
        Image screen = new Image(tutorialScreen);
        screen.setSize(getStage().getViewport().getWorldWidth(), getStage().getViewport().getWorldHeight());
        screen.setPosition(0,0);
        addActor(screen);

        if ("support-button".equals(tutorialScreenName)) {
            showSupportDescription(tutorialScreen);
        }

        ImageButton btnCopy = copyButton(button);
        addActor(btnCopy);
    }

    private void showSupportDescription(TextureRegion tutorialScreen) {
        float scaleX = getStage().getViewport().getWorldWidth() / Resources.VIRTUAL_WIDTH;
        float scaleY = getStage().getViewport().getWorldHeight() / Resources.VIRTUAL_HEIGHT;

        // Reuse the original card, heading, continue hint and curved arrow.
        // Replace only the old description with text on the card's solid black fill.
        Image descriptionBackground = new Image(new TextureRegion(tutorialScreen,
            tutorialScreen.getRegionWidth() * 150 / 640,
            tutorialScreen.getRegionHeight() * 120 / 360, 1, 1));
        descriptionBackground.setBounds(153 * scaleX, 186 * scaleY, 335 * scaleX, 54 * scaleY);
        addActor(descriptionBackground);

        Label explanation = new Label(
            "Use Support Points (SP) for help.\n"
                + "Earn SP each wave. Losses add SP.\n"
                + "Wait for cooldowns between calls.", resources.getSkin());
        explanation.setAlignment(Align.topLeft);
        explanation.setFontScale(0.42f * resources.getFontScale() * scaleY);
        explanation.setBounds(158 * scaleX, 186 * scaleY, 325 * scaleX, 54 * scaleY);
        addActor(explanation);

    }

    private ImageButton copyButton(ImageButton original){

        ImageButtonStyle style = new ImageButtonStyle();
        style.imageUp = original.getStyle().imageUp;
        style.up = original.getStyle().up;

        ImageButton copy = new ImageButton(style);

        copy.setSize(original.getWidth(), original.getHeight());
        copy.getImageCell().size(original.getImageCell().getPrefWidth(), original.getImageCell().getPrefHeight());
        copy.getImage().setScaling(Scaling.stretch);
        copy.setPosition(original.getX(), original.getY());
        copy.setDisabled(true);

        return copy;
    }

    @Override
    public void removeTutorialScreens(){
        this.clearChildren();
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

        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }
    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {

        presenter.showNextTip();
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {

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
}

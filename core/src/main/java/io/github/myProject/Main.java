package io.github.myProject;

import com.badlogic.gdx.Game;
import io.github.myProject.view.screens.WelcomeScreen;
import io.github.myProject.model.HighscoreDataHolder;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    private HighscoreDataHolder highscoreDataHolder;

    @Override
    public void create() {
        highscoreDataHolder = HighscoreDataHolder.load();
        setScreen(new WelcomeScreen(this));
    }

    public HighscoreDataHolder getHighscoreDataHolder() {
        return highscoreDataHolder;
    }

    @Override
    public void dispose() {
        if (highscoreDataHolder != null) {
            highscoreDataHolder.save();
        }
        super.dispose();
    }
}

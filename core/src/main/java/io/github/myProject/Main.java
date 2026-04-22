package io.github.myProject;

import com.badlogic.gdx.Game;
import io.github.myProject.view.screens.WelcomeScreen;
import io.github.myProject.model.HighscoreDataHolder;
import io.github.myProject.controller.ApplicationOrchestrator;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    private HighscoreDataHolder highscoreDataHolder;
    private ApplicationOrchestrator orchestrator;

    @Override
    public void create() {
        highscoreDataHolder = HighscoreDataHolder.load();
        orchestrator = new ApplicationOrchestrator(this);
        setScreen(new WelcomeScreen(this));
    }

    public ApplicationOrchestrator getOrchestrator() {
        return orchestrator;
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

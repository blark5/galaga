package io.github.myProject.controller.input;

import io.github.myProject.model.entities.PlayerShip;

/**
 * Command Pattern: Abstract interface for all player actions.
 */
public interface Command {
    void execute(float delta);
}
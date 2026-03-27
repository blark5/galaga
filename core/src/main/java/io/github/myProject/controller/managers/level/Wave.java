package io.github.myProject.controller.managers.level;
import java.util.Map;

/** Represents a single wave of enemies. */
public record Wave(int waveNumber, Map<String, Integer> enemyCounts) {}
package io.github.myProject.model.level;
import java.util.Map;

/** A single wave of enemies. */
public record Wave(int waveNumber, Map<String, Integer> enemyCounts) {}
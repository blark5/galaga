package io.github.myProject.model.level;
import java.util.Map;

/** 
 * A single wave of enemies consisting of counts per enemy type.
 * @param waveNumber The sequential identifier for the wave within a level.
 * @param enemyCounts A mapping of enemy class names to the number of units to spawn.
 */
public record Wave(int waveNumber, Map<String, Integer> enemyCounts) {}
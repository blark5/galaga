package io.github.myProject.util.exceptions;

/** Exception thrown when level configuration files are invalid or missing. */
public class LevelLoadException extends RuntimeException {
  public LevelLoadException(String message) { super(message); }
  public LevelLoadException(String message, Throwable cause) { super(message, cause); }
}
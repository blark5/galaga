package io.github.myProject.util.exceptions;

/** Exception thrown when an entity is in an invalid state for the requested operation. */
public class InvalidEntityStateException extends RuntimeException {
    public InvalidEntityStateException(String message) { super(message); }
    public InvalidEntityStateException(String message, Throwable cause) { super(message, cause); }
}

package io.github.myProject.util.exceptions;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation suite for custom project exceptions.
 * Ensures that all constructor variants (message, cause) are functional.
 */
class ExceptionCoverageTest {

    /**
     * Verifies that InvalidEntityStateException correctly stores messages and nested causes.
     */
    @Test
    void testInvalidEntityStateException() {
        // Message constructor
        InvalidEntityStateException ex1 = new InvalidEntityStateException("Error Message");
        assertEquals("Error Message", ex1.getMessage());

        // Message and Cause constructor
        Throwable cause = new RuntimeException("Root cause");
        InvalidEntityStateException ex2 = new InvalidEntityStateException("Top level error", cause);
        assertEquals("Top level error", ex2.getMessage());
        assertEquals(cause, ex2.getCause());
    }
}

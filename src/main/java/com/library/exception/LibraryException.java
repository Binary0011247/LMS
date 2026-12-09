package com.library.exception;

/**
 * Base type for expected library failures so the menu can show one clear message.
 */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}

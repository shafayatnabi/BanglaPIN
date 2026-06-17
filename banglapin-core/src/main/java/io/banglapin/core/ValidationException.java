package io.banglapin.core;

/**
 * Thrown when a BanglaPIN code is malformed or contains invalid characters.
 */
public class ValidationException extends IllegalArgumentException {

    public ValidationException(String message) {
        super(message);
    }
}

package edu.course.lab05;

import java.util.Objects;

public final class ValidationError {
    private final int lineNumber;
    private final String field;
    private final String message;

    public ValidationError(int lineNumber, String field, String message) {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("lineNumber must be greater than or equal to 1");
        }
        this.lineNumber = lineNumber;
        this.field = Objects.requireNonNullElse(field, "");
        this.message = Objects.requireNonNull(message, "message must not be null");
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }
}
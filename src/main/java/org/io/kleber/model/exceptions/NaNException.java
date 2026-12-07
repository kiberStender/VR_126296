package org.io.kleber.model.exceptions;

public final class NaNException extends CommandException {
    final String message;

    public NaNException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}

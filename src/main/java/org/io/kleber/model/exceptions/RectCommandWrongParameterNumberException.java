package org.io.kleber.model.exceptions;

public final class RectCommandWrongParameterNumberException extends RectCommandException {
    private final String[] parts;

    public RectCommandWrongParameterNumberException(String[] parts) {
        this.parts = parts;
    }

    @Override
    public String getMessage() {
        return "R expects 4 arguments, only: [%d] were supplied. Args: [%s]"
                .formatted(parts.length - 1, String.join(" ", parts));
    }
}

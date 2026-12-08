package org.io.kleber.model.exceptions;

public final class LineCommandWrongParameterNumberException extends LineCommandException {
    private final String[] parts;

    public LineCommandWrongParameterNumberException(String[] parts) {
        this.parts = parts;
    }

    @Override
    public String getMessage() {
        return "L expects 4 arguments, only: [%d] were supplied. Args: [%s]"
                .formatted(parts.length - 1, String.join(" ", parts));
    }
}

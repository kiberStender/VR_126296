package org.io.kleber.model.exceptions;

public final class LineCommandWrongParameterException extends LineCommandException {
    @Override
    public String getMessage() {
        return "Wrong parameters";
    }
}

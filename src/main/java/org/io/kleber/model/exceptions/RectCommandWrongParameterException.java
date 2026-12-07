package org.io.kleber.model.exceptions;

public final class RectCommandWrongParameterException extends RectCommandException {
    @Override
    public String getMessage() {
        return "Wrong command parameter";
    }
}

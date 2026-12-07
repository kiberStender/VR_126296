package org.io.kleber.model.exceptions;

public final class LineCommandWrongParameterException extends CommandException {
    @Override
    public String getMessage() {
        return "Wrong parameters";
    }
}

package org.io.kleber.model.exceptions;

public final class CreateCommandWrongParametersException extends CreateCommandException {
    @Override
    public String getMessage() {
        return "Wrong parameters";
    }
}

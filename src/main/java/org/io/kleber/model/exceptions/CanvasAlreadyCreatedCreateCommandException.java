package org.io.kleber.model.exceptions;

public final class CanvasAlreadyCreatedCreateCommandException extends CreateCommandException {
    @Override
    public String getMessage() {
        return "Canvas is already created";
    }
}

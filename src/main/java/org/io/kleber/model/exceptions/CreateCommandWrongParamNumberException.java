package org.io.kleber.model.exceptions;

public final class CreateCommandWrongParamNumberException extends CreateCommandException {
    @Override
    public String getMessage() {
        return "The create command should have 3 parts C x y. Where X and Y are integer numbers";
    }
}

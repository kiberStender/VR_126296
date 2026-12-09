package org.io.kleber.model.exceptions;

public final class CreateCommandWrongParamNumberException extends CreateCommandException {
    @Override
    public String getMessage() {
        return "C command expects 2 parameters: x y. Where X and Y are integer numbers";
    }
}

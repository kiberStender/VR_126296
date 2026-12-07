package org.io.kleber.model.exceptions;

public final class NonOrthogonalLineCommandException extends LineCommandException {
    @Override
    public String getMessage() {
        return "Only horizontal or vertical lines are supported";
    }
}

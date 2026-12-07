package org.io.kleber.model.exceptions;

public final class BucketCommandWrongParameterException extends BucketCommandException {

    @Override
    public String getMessage() {
        return "Wrong command parameter";
    }
}

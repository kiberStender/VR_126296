package org.io.kleber.model.exceptions;

public final class InvalidCommand extends CommandException {
    @Override
    public String getMessage() {
        return "Invalid command\nType H for help";
    }
}

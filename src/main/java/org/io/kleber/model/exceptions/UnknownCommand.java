package org.io.kleber.model.exceptions;

public final class UnknownCommand extends CommandException {
    public final String command;

    public UnknownCommand(String command) {
        this.command = command;
    }

    @Override
    public String getMessage() {
        return String.format("Invalid command: [%s]\nType H for help", command);
    }
}

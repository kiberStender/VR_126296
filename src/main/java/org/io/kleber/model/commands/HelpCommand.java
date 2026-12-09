package org.io.kleber.model.commands;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.CommandException;

public record HelpCommand() implements CanvasCommand {
    public static Either<Seq<CommandException>, CanvasCommand> of() {
        return Either.right(new HelpCommand());
    }
}

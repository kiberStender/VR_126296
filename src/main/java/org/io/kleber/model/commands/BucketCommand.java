package org.io.kleber.model.commands;

import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.BucketCommandWrongParameterException;
import org.io.kleber.model.exceptions.CommandException;

public record BucketCommand(int x, int y, char c) implements CanvasCommand, ActionCanvasCommand {

    public static Either<Seq<CommandException>, CanvasCommand> of(String[] args) {
        if (args.length != 4 || !"B".equalsIgnoreCase(args[0]))
            return Either.left(List.of(new BucketCommandWrongParameterException()));
        else {
            return Utils.parseIntParam("x", args[1])
                    .combine(Utils.parseIntParam("y", args[2]))
                    .combine(Utils.parseCharParam("c", args[3]))
                    .ap(BucketCommand::new)
                    .fold(Either::left, Either::right);
        }
    }
}

package org.io.kleber.model.commands;

import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.RectCommandWrongParameterNumberException;

public record RectCommand(int x1, int y1, int x2, int y2) implements ActionCanvasCommand {

    public static Either<Seq<CommandException>, CanvasCommand> of(String[] args) {
        if (args.length != 5 || !"R".equalsIgnoreCase(args[0]))
            return Either.left(List.of(new RectCommandWrongParameterNumberException(args)));
        else {
            return Utils.parseIntParam("x1", args[1])
                    .combine(Utils.parseIntParam("x2", args[2]))
                    .combine(Utils.parseIntParam("y1", args[3]))
                    .combine(Utils.parseIntParam("y2", args[4]))
                    .ap(RectCommand::new)
                    .fold(Either::left, Either::right);
        }
    }
}

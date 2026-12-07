package org.io.kleber.model.commands;

import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.CreateCommandWrongParamNumberException;

public record CreateCanvasCommand(int width, int height) implements ActionCanvasCommand {

    public static Either<Seq<CommandException>, CanvasCommand> of(String[] args) {
        if (args.length != 3 || !"C".equalsIgnoreCase(args[0]))
            return Either.left(List.of(new CreateCommandWrongParamNumberException()));
        else
            return Utils.parseIntParam("width", args[1])
                    .combine(Utils.parseIntParam("height", args[2]))
                    .ap(CreateCanvasCommand::new)
                    .fold(Either::left, Either::right);
    }
}

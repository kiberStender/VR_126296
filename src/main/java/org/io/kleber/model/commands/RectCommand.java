package org.io.kleber.model.commands;

import io.vavr.Function2;
import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import java.util.function.Function;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.OutOfBoundsRectCommandException;
import org.io.kleber.model.exceptions.RectCommandWrongParameterNumberException;

public record RectCommand(int x1, int y1, int x2, int y2) implements ActionCanvasCommand {

    public static Either<Seq<CommandException>, CanvasCommand> of(String[] args, int width, int height) {
        if (args.length != 5 || !"R".equalsIgnoreCase(args[0]))
            return Either.left(List.of(new RectCommandWrongParameterNumberException(args)));
        else {
            return Utils.parseIntParam("x1", args[1])
                    .combine(Utils.parseIntParam("x2", args[2]))
                    .combine(Utils.parseIntParam("y1", args[3]))
                    .combine(Utils.parseIntParam("y2", args[4]))
                    .ap(RectCommand::new)
                    .fold(Either::left, RectCommand.validateRect(width, height));
        }
    }

    private static Function<RectCommand, Either<Seq<CommandException>, CanvasCommand>> validateRect(
            int width, int height) {
        Function2<Integer, Integer, Boolean> isInBounds = inBounds(width, height);

        return rectCommand -> {
            if (!isInBounds.apply(rectCommand.x1, rectCommand.y1)
                    || !isInBounds.apply(rectCommand.x2, rectCommand.y2)) {
                return Either.left(List.of(new OutOfBoundsRectCommandException(width, height)));
            } else return Either.right(rectCommand);
        };
    }

    private static Function2<Integer, Integer, Boolean> inBounds(int width, int height) {
        return (x, y) -> x >= 1 && x <= width && y >= 1 && y <= height;
    }
}

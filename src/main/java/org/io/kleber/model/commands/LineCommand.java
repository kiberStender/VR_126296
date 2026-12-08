package org.io.kleber.model.commands;

import io.vavr.Function2;
import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import java.util.function.Function;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.LineCommandWrongParameterNumberException;
import org.io.kleber.model.exceptions.NonOrthogonalLineCommandException;
import org.io.kleber.model.exceptions.OutOfBoundsLineCommandException;

public record LineCommand(int x1, int y1, int x2, int y2) implements ActionCanvasCommand {

    public static Either<Seq<CommandException>, CanvasCommand> of(String[] args, int width, int height) {
        if (args.length != 5 || !"L".equalsIgnoreCase(args[0]))
            return Either.left(List.of(new LineCommandWrongParameterNumberException(args)));
        else {
            return Utils.parseIntParam("x1", args[1])
                    .combine(Utils.parseIntParam("x2", args[2]))
                    .combine(Utils.parseIntParam("y1", args[3]))
                    .combine(Utils.parseIntParam("y2", args[4]))
                    .ap(LineCommand::new)
                    .toEither()
                    .flatMap(LineCommand.validateLine(width, height));
        }
    }

    private static Function2<Integer, Integer, Boolean> inBounds(int width, int height) {
        return (x, y) -> x >= 1 && x <= width && y >= 1 && y <= height;
    }

    private static Function<LineCommand, Either<Seq<CommandException>, CanvasCommand>> validateLine(
            int width, int height) {
        Function2<Integer, Integer, Boolean> isInBounds = inBounds(width, height);

        return lc -> {
            if (lc.x1() != lc.x2() && lc.y1() != lc.y2()) {
                return Either.left(List.of(new NonOrthogonalLineCommandException()));
            } else {
                if (!isInBounds.apply(lc.x1(), lc.y1()) || !isInBounds.apply(lc.x2(), lc.y2())) {
                    return Either.left(List.of(new OutOfBoundsLineCommandException(width, height)));
                } else return Either.right(lc);
            }
        };
    }
}

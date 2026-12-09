package org.io.kleber.model.commands;

import io.vavr.Function2;
import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import java.util.function.Function;
import org.io.kleber.model.exceptions.BucketCommandWrongParameterException;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.OutOfBoundsBucketCommandException;

public record BucketCommand(int x, int y, char c) implements ActionCanvasCommand {

    public static Either<Seq<CommandException>, CanvasCommand> of(String[] args, int width, int height) {
        if (args.length != 4 || !"B".equalsIgnoreCase(args[0]))
            return Either.left(List.of(new BucketCommandWrongParameterException(args)));
        else {
            return Utils.parseIntParam("x", args[1])
                    .combine(Utils.parseIntParam("y", args[2]))
                    .combine(Utils.parseCharParam("c", args[3]))
                    .ap(BucketCommand::new)
                    .fold(Either::left, BucketCommand.validateBucket(width, height));
        }
    }

    private static Function<BucketCommand, Either<Seq<CommandException>, CanvasCommand>> validateBucket(
            int width, int height) {
        Function2<Integer, Integer, Boolean> isInBounds = inBounds(width, height);

        return bucketCommand -> {
            if (!isInBounds.apply(bucketCommand.x, bucketCommand.y)) {
                return Either.left(List.of(new OutOfBoundsBucketCommandException(bucketCommand.x, bucketCommand.y)));
            } else return Either.right(bucketCommand);
        };
    }

    private static Function2<Integer, Integer, Boolean> inBounds(int width, int height) {
        return (x, y) -> x >= 1 && x <= width && y >= 1 && y <= height;
    }
}

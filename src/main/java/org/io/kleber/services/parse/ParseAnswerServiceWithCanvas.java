package org.io.kleber.services.parse;

import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CanvasAlreadyCreatedCreateCommandException;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.UnknownCommand;

public final class ParseAnswerServiceWithCanvas implements ParseAnswerService {
    private final Canvas canvas;

    public ParseAnswerServiceWithCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    @Override
    public Either<Seq<CommandException>, CanvasCommand> parseAnswer(String answer) {
        String[] parts = answer.split("\\s+");
        return switch (parts[0].toUpperCase()) {
            case "C" -> Either.left(List.of(new CanvasAlreadyCreatedCreateCommandException()));
            case "L" -> LineCommand.of(parts, canvas.width(), canvas.height());
            case "R" -> RectCommand.of(parts, canvas.width(), canvas.height());
            case "B" -> BucketCommand.of(parts, canvas.width(), canvas.height());
            case "H" -> HelpCommand.of();
            default -> Either.left(List.of(new UnknownCommand(answer)));
        };
    }
}

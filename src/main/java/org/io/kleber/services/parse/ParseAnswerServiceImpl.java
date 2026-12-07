package org.io.kleber.services.parse;

import io.vavr.collection.List;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.UnknownCommand;
import org.springframework.stereotype.Service;

@Service
public final class ParseAnswerServiceImpl implements ParseAnswerService {
    @Override
    public Either<Seq<CommandException>, CanvasCommand> parseAnswer(String answer) {
        String[] parts = answer.split("\\s+");
        String cmd = parts[0].toUpperCase();
        return switch (cmd) {
            case "C" -> CreateCanvasCommand.of(parts);
            case "L" -> LineCommand.of(parts);
            case "R" -> RectCommand.of(parts);
            case "B" -> BucketCommand.of(parts);
            case "H" -> HelpCommand.of();
            default -> Either.left(List.of(new UnknownCommand(answer)));
        };
    }
}

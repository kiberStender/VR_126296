package org.io.kleber.model.state;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.ActionCanvasCommand;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.commands.CreateCanvasCommand;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.InvalidCommand;
import org.io.kleber.services.parse.ParseAnswerService;
import org.io.kleber.services.parse.ParseAnswerServiceWithoutCanvas;

public final class StateWithoutCanvas implements State {
    private final ParseAnswerService parseAnswerService;

    public StateWithoutCanvas(ParseAnswerService parseAnswerService) {
        this.parseAnswerService = parseAnswerService;
    }

    @Override
    public Either<Seq<CommandException>, CanvasCommand> parseAnswer(String answer) {
        return parseAnswerService.parseAnswer(answer);
    }

    @Override
    public Either<CommandException, State> handle(ActionCanvasCommand command) {
        return switch (command) {
            case CreateCanvasCommand c -> Either.right(StateWithCanvas.of(c.width(), c.height()));
            default -> Either.left(new InvalidCommand());
        };
    }

    @Override
    public String commandList() {
        return """
            Valid commands
            | Command        | Desc                                                |
            | -------------- | --------------------------------------------------- |
            | C width height | Command to create a canvas with size width X height |
            | Q              | Command to close the application                    |
            """;
    }

    @Override
    public String render() {
        return "";
    }

    public static State of() {
        return new StateWithoutCanvas(new ParseAnswerServiceWithoutCanvas());
    }
}

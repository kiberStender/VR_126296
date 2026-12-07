package org.io.kleber.model.state;

import io.vavr.collection.Seq;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.services.parse.ParseAnswerService;
import org.io.kleber.services.parse.ParseAnswerServiceImpl;

public final class StateWithCanvas implements State {
    private static final String COMMAND_LIST = """
            Valid commands
            | Command | Desc |
            | ---- | ---- |
            | L x1 x2 y1 y2 | Command to create a line |
            | R x1 x2 y1 y2 | Command to create a rectangle |
            | B x y c | Command to create a bucket where c is the character that will fill it |
            """;
    private static final Logger log = LogManager.getLogger(StateWithCanvas.class);
    private final ParseAnswerService parseAnswerService = new ParseAnswerServiceImpl();
    final Canvas canvas;

    StateWithCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    @Override
    public State handle(String answer) {
        return parseAnswerService.parseAnswer(answer).fold(this::processException, this::runCommand);
    }

    private State processException(Seq<CommandException> exceptions) {
        log.error(exceptions.map(CommandException::getMessage).mkString(","));
        return this;
    }

    private State runCommand(CanvasCommand command) {
        return switch (command) {
            case QuitCommand ignored -> {
                log.info("Quitting");
                yield this;
            }
            case CreateCanvasCommand ignored -> {
                log.info("Canvas is already created");
                yield this;
            }
            case LineCommand lc -> {
                log.info("Adding a line");
                yield this;
            }
            case RectCommand rc -> {
                log.info("Adding a Rectangle");
                yield this;
            }
            default -> {
                log.info("Invalid command: [{}]\n{}", command, COMMAND_LIST);
                yield this;
            }
        };
    }
}

package org.io.kleber.model.state;

import io.vavr.collection.Seq;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.commands.CreateCanvasCommand;
import org.io.kleber.model.commands.QuitCommand;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.services.parse.ParseAnswerService;
import org.io.kleber.services.parse.ParseAnswerServiceImpl;

public final class StateWithoutCanvas implements State {
    private static final String COMMAND_LIST = """
            Valid commands
            | Command | Desc |
            | ---- | ---- |
            | C width height | Command to create a canvas with size width X height |
            | Q | Command to close the application |
            """;
    private static final Logger log = LogManager.getLogger(StateWithoutCanvas.class);
    private final ParseAnswerService parseAnswerService = new ParseAnswerServiceImpl();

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
            case CreateCanvasCommand c -> {
                log.info("Creating canvas");
                yield new StateWithCanvas(new Canvas(c.width(), c.height()));
            }
            default -> {
                log.info("Invalid command: [{}]\n{}", command, COMMAND_LIST);
                yield this;
            }
        };
    }
}

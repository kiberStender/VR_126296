package org.io.kleber.model.state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.ActionCanvasCommand;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.commands.CreateCanvasCommand;

public final class StateWithoutCanvas implements State {
    private static final String COMMAND_LIST = """
            Valid commands
            | Command | Desc |
            | ---- | ---- |
            | C width height | Command to create a canvas with size width X height |
            | Q | Command to close the application |
            """;
    private static final Logger log = LogManager.getLogger(StateWithoutCanvas.class);

    @Override
    public State handle(ActionCanvasCommand command) {
        //        return parseAnswerService.parseAnswer(answer).fold(this::processException, this::runCommand);
        return this;
    }

    @Override
    public String commandList() {
        return COMMAND_LIST;
    }

    private State runCommand(CanvasCommand command) {
        return switch (command) {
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

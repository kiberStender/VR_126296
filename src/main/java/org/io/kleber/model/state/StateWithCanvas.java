package org.io.kleber.model.state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.*;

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
    final Canvas canvas;

    StateWithCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    @Override
    public State handle(ActionCanvasCommand command) {
        return runCommand(command);
    }

    @Override
    public String commandList() {
        return COMMAND_LIST;
    }

    private State runCommand(ActionCanvasCommand command) {
        return switch (command) {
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

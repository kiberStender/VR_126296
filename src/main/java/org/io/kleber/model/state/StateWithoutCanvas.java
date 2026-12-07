package org.io.kleber.model.state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.commands.ActionCanvasCommand;
import org.io.kleber.model.commands.CreateCanvasCommand;

public final class StateWithoutCanvas implements State {
    private static final Logger log = LogManager.getLogger(StateWithoutCanvas.class);

    @Override
    public State handle(ActionCanvasCommand command) {
        return switch (command) {
            case CreateCanvasCommand c -> {
                log.info("Creating canvas");
                StateWithCanvas nState = StateWithCanvas.of(c.width(), c.height());
                log.info("\n{}", nState.render());
                yield nState;
            }
            default -> {
                log.error("Invalid command: [{}]\nType H for help", command);
                yield this;
            }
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
}

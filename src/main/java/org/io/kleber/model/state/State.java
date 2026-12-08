package org.io.kleber.model.state;

import io.vavr.control.Either;
import org.io.kleber.model.commands.ActionCanvasCommand;
import org.io.kleber.model.exceptions.CommandException;

public sealed interface State permits StateWithCanvas, StateWithoutCanvas {
    Either<CommandException, State> handle(ActionCanvasCommand command);

    String commandList();

    String render();
}

package org.io.kleber.model.state;

import org.io.kleber.model.commands.ActionCanvasCommand;

public sealed interface State permits StateWithCanvas, StateWithoutCanvas {
    State handle(ActionCanvasCommand command);

    String commandList();
}

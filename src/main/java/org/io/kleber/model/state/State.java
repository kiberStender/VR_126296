package org.io.kleber.model.state;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.ActionCanvasCommand;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.exceptions.CommandException;

public sealed interface State permits StateWithCanvas, StateWithoutCanvas {
    Either<Seq<CommandException>, CanvasCommand> parseAnswer(String answer);

    Either<CommandException, State> handle(ActionCanvasCommand command);

    String commandList();

    String render();
}

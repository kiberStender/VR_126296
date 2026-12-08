package org.io.kleber.services.parse;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.exceptions.CommandException;

public sealed interface ParseAnswerService permits ParseAnswerServiceWithoutCanvas, ParseAnswerServiceWithCanvas {
    Either<Seq<CommandException>, CanvasCommand> parseAnswer(String answer);
}

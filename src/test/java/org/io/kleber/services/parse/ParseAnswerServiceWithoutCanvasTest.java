package org.io.kleber.services.parse;

import static org.junit.jupiter.api.Assertions.*;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.commands.CreateCanvasCommand;
import org.io.kleber.model.commands.HelpCommand;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.UnknownCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ParseAnswerServiceWithoutCanvasTest {
    private ParseAnswerServiceWithoutCanvas service;

    @BeforeEach
    void setUp() {
        service = new ParseAnswerServiceWithoutCanvas();
    }

    @ParameterizedTest
    @ValueSource(strings = {"C 20 4", "c 20 4"})
    void parsesValidCreateCanvasCommand(String input) {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer(input);

        assertTrue(result.isRight());
        CreateCanvasCommand cmd = assertInstanceOf(CreateCanvasCommand.class, result.get());
        assertEquals(20, cmd.width());
        assertEquals(4, cmd.height());
    }

    @Test
    void rejectsCreateCanvasWithWrongArgumentCount() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("C 20");

        assertTrue(result.isLeft());
        assertEquals(1, result.getLeft().size());
    }

    @Test
    void accumulatesErrorsForNonIntegerDimensions() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("C foo bar");

        assertTrue(result.isLeft());
        assertEquals(2, result.getLeft().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"H", "h"})
    void parsesHelpCommandCaseInsensitively(String input) {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer(input);

        assertTrue(result.isRight());
        assertInstanceOf(HelpCommand.class, result.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"L 1 2 6 2", "R 1 1 5 5", "B 1 1 o", "X"})
    void returnsUnknownCommandWhenCanvasDoesNotExist(String input) {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer(input);

        assertTrue(result.isLeft());
        assertEquals(1, result.getLeft().size());
        UnknownCommand err =
                assertInstanceOf(UnknownCommand.class, result.getLeft().head());
        assertEquals("Invalid command: [%s]".formatted(input), err.getMessage());
    }
}

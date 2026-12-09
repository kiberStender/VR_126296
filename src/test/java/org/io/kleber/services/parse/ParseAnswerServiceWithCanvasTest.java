package org.io.kleber.services.parse;

import static org.junit.jupiter.api.Assertions.*;

import io.vavr.collection.Array;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CanvasAlreadyCreatedCreateCommandException;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.UnknownCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ParseAnswerServiceWithCanvasTest {
    private Canvas canvas;
    private ParseAnswerServiceWithCanvas service;

    @BeforeEach
    void setUp() {
        int width = 20;
        int height = 4;
        Array<Character> blankRow = Array.fill(width, ' ');
        Array<Array<Character>> blankGrid = Array.fill(height, blankRow);
        canvas = new Canvas(width, height, blankGrid);
        service = new ParseAnswerServiceWithCanvas(canvas);
    }

    @Test
    void rejectsCreateCanvasWhenCanvasAlreadyExists() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("C 10 10");

        assertTrue(result.isLeft());
        assertEquals(1, result.getLeft().size());
        assertInstanceOf(
                CanvasAlreadyCreatedCreateCommandException.class,
                result.getLeft().head());
    }

    @ParameterizedTest
    @ValueSource(strings = {"L 1 2 6 2", "l 1 2 6 2"})
    void parsesValidLineCommandCaseInsensitively(String input) {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer(input);

        assertTrue(result.isRight());
        assertInstanceOf(LineCommand.class, result.get());
    }

    @Test
    void parsesValidRectCommand() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("R 14 1 18 3");

        assertTrue(result.isRight());
        assertInstanceOf(RectCommand.class, result.get());
    }

    @Test
    void parsesValidBucketCommand() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("B 10 3 o");

        assertTrue(result.isRight());
        assertInstanceOf(BucketCommand.class, result.get());
    }

    @Test
    void parsesHelpCommand() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("H");

        assertTrue(result.isRight());
        assertInstanceOf(HelpCommand.class, result.get());
    }

    @Test
    void returnsUnknownCommandForUnrecognizedInput() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("X 1 2");

        assertTrue(result.isLeft());
        assertEquals(1, result.getLeft().size());
        assertInstanceOf(UnknownCommand.class, result.getLeft().head());
    }

    @Test
    void rejectsOutOfBoundsLineCoordinatesAgainstCanvasDimensions() {
        Either<Seq<CommandException>, CanvasCommand> result = service.parseAnswer("L 1 2 25 2");

        assertTrue(result.isLeft());
        assertTrue(result.getLeft().size() >= 1);
    }
}

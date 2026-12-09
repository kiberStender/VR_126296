package org.io.kleber.model.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class BucketCommandTest {

    private static final int WIDTH = 20;
    private static final int HEIGHT = 4;

    @ParameterizedTest
    @CsvSource({"B, 10, 3, o, 10, 3, o", "b, 1, 1, ., 1, 1, .", "B, 20, 4, @, 20, 4, @"})
    void createsCommandForValidInBoundsParameters(
            String cmd, String xToken, String yToken, String cToken, int expectedX, int expectedY, char expectedChar) {
        Either<Seq<CommandException>, CanvasCommand> result =
                BucketCommand.of(new String[] {cmd, xToken, yToken, cToken}, WIDTH, HEIGHT);

        assertTrue(result.isRight());
        BucketCommand command = assertInstanceOf(BucketCommand.class, result.get());
        assertEquals(expectedX, command.x());
        assertEquals(expectedY, command.y());
        assertEquals(expectedChar, command.c());
    }

    @ParameterizedTest
    @CsvSource({"11, 2", "1, 5"})
    void rejectsCoordinatesOutsideCanvasBounds(String xToken, String yToken) {
        Either<Seq<CommandException>, CanvasCommand> result =
                BucketCommand.of(new String[] {"B", xToken, yToken, "o"}, 10, 4);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(OutOfBoundsBucketCommandException.class, errors.head());
    }

    @Test
    void accumulatesErrorsWhenMultipleParametersAreInvalid() {
        Either<Seq<CommandException>, CanvasCommand> result =
                BucketCommand.of(new String[] {"B", "0", "abc", "tooLong"}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(3, errors.size());
        assertInstanceOf(NaNException.class, errors.get(0));
        assertInstanceOf(NaNException.class, errors.get(1));
        assertInstanceOf(BucketCommandWrongCharException.class, errors.get(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ab", "xyz"})
    void rejectsMultiOrEmptyCharToken(String badColor) {
        Either<Seq<CommandException>, CanvasCommand> result =
                BucketCommand.of(new String[] {"B", "2", "2", badColor}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(BucketCommandWrongCharException.class, errors.head());
    }

    @Test
    void rejectsWrongArgumentCountOrCommandPrefix() {
        Either<Seq<CommandException>, CanvasCommand> wrongArity =
                BucketCommand.of(new String[] {"B", "2", "2"}, WIDTH, HEIGHT);
        Either<Seq<CommandException>, CanvasCommand> wrongPrefix =
                BucketCommand.of(new String[] {"R", "2", "2", "o"}, WIDTH, HEIGHT);

        assertTrue(wrongArity.isLeft());
        assertEquals(1, wrongArity.getLeft().size());
        assertInstanceOf(
                BucketCommandWrongParameterException.class, wrongArity.getLeft().head());

        assertTrue(wrongPrefix.isLeft());
        assertEquals(1, wrongPrefix.getLeft().size());
        assertInstanceOf(
                BucketCommandWrongParameterException.class,
                wrongPrefix.getLeft().head());
    }
}

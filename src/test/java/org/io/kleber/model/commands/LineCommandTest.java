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

class LineCommandTest {

    private static final int WIDTH = 20;
    private static final int HEIGHT = 4;

    @ParameterizedTest
    @CsvSource({
        "L, 1, 2, 6, 2, 1, 2, 6, 2",
        "l, 6, 4, 1, 4, 6, 4, 1, 4",
        "L, 6, 1, 6, 4, 6, 1, 6, 4",
        "L, 6, 4, 6, 1, 6, 4, 6, 1",
        "L, 3, 3, 3, 3, 3, 3, 3, 3"
    })
    void createsCommandForValidHorizontalOrVerticalInBoundsLine(
            String cmd,
            String x1,
            String y1,
            String x2,
            String y2,
            int expectedX1,
            int expectedY1,
            int expectedX2,
            int expectedY2) {
        Either<Seq<CommandException>, CanvasCommand> result =
                LineCommand.of(new String[] {cmd, x1, y1, x2, y2}, WIDTH, HEIGHT);

        assertTrue(result.isRight());
        LineCommand command = assertInstanceOf(LineCommand.class, result.get());
        assertEquals(expectedX1, command.x1());
        assertEquals(expectedY1, command.y1());
        assertEquals(expectedX2, command.x2());
        assertEquals(expectedY2, command.y2());
    }

    @Test
    void rejectsDiagonalLineWithNonOrthogonalException() {
        Either<Seq<CommandException>, CanvasCommand> result =
                LineCommand.of(new String[] {"L", "1", "1", "4", "4"}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(NonOrthogonalLineCommandException.class, errors.head());
    }

    @ParameterizedTest
    @CsvSource({"1, 2, 21, 2", "2, 1, 2, 5"})
    void rejectsOrthogonalLineOutsideCanvasBounds(String x1, String y1, String x2, String y2) {
        Either<Seq<CommandException>, CanvasCommand> result =
                LineCommand.of(new String[] {"L", x1, y1, x2, y2}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        System.out.println(errors.head());
        assertEquals(1, errors.size());
        assertInstanceOf(OutOfBoundsLineCommandException.class, errors.head());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-3", "abc", ""})
    void rejectsInvalidCoordinateTokenWithNaNException(String badCoord) {
        Either<Seq<CommandException>, CanvasCommand> result =
                LineCommand.of(new String[] {"L", badCoord, "2", "5", "2"}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(NaNException.class, errors.head());
    }

    @Test
    void accumulatesErrorsAcrossMultipleInvalidCoordinateTokens() {
        Either<Seq<CommandException>, CanvasCommand> result =
                LineCommand.of(new String[] {"L", "foo", "0", "bar", "-1"}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(4, errors.size());
        assertTrue(errors.forAll(NaNException.class::isInstance));
    }

    @Test
    void rejectsWrongArgumentCountOrWrongCommandPrefix() {
        Either<Seq<CommandException>, CanvasCommand> wrongArity =
                LineCommand.of(new String[] {"L", "1", "2", "6"}, WIDTH, HEIGHT);
        Either<Seq<CommandException>, CanvasCommand> wrongPrefix =
                LineCommand.of(new String[] {"R", "1", "2", "6", "2"}, WIDTH, HEIGHT);

        assertTrue(wrongArity.isLeft());
        assertEquals(1, wrongArity.getLeft().size());
        assertInstanceOf(
                LineCommandWrongParameterNumberException.class,
                wrongArity.getLeft().head());

        assertTrue(wrongPrefix.isLeft());
        assertEquals(1, wrongPrefix.getLeft().size());
        assertInstanceOf(
                LineCommandWrongParameterNumberException.class,
                wrongPrefix.getLeft().head());
    }
}

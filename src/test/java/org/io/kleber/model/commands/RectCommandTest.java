package org.io.kleber.model.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.NaNException;
import org.io.kleber.model.exceptions.OutOfBoundsRectCommandException;
import org.io.kleber.model.exceptions.RectCommandWrongParameterNumberException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RectCommandTest {

    private static final int WIDTH = 20;
    private static final int HEIGHT = 4;

    @ParameterizedTest
    @CsvSource({
        "R, 14, 3, 18, 1, 14, 3, 18, 1",
        "r, 1, 1, 20, 4, 1, 1, 20, 4",
        "R, 18, 4, 14, 1, 18, 4, 14, 1",
        "R, 5, 2, 5, 2, 5, 2, 5, 2"
    })
    void createsCommandForValidInBoundsCorners(
            String cmd,
            String x1Token,
            String y1Token,
            String x2Token,
            String y2Token,
            int expectedX1,
            int expectedY1,
            int expectedX2,
            int expectedY2) {
        Either<Seq<CommandException>, CanvasCommand> result =
                RectCommand.of(new String[] {cmd, x1Token, y1Token, x2Token, y2Token}, WIDTH, HEIGHT);

        assertTrue(result.isRight());
        RectCommand command = assertInstanceOf(RectCommand.class, result.get());
        assertEquals(expectedX1, command.x1());
        assertEquals(expectedY1, command.y1());
        assertEquals(expectedX2, command.x2());
        assertEquals(expectedY2, command.y2());
    }

    @ParameterizedTest
    @CsvSource({"1, 21, 1, 3", "1, 5, 1, 5"})
    void rejectsRectangleWhenEitherCornerIsOutOfBounds(String x1, String x2, String y1, String y2) {
        Either<Seq<CommandException>, CanvasCommand> result =
                RectCommand.of(new String[] {"R", x1, x2, y1, y2}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(OutOfBoundsRectCommandException.class, errors.head());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-2", "abc", ""})
    void rejectsInvalidCoordinateTokenWithNaNException(String badCoord) {
        Either<Seq<CommandException>, CanvasCommand> result =
                RectCommand.of(new String[] {"R", badCoord, "18", "1", "3"}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(NaNException.class, errors.head());
    }

    @Test
    void accumulatesErrorsWhenMultipleCoordinatesAreInvalid() {
        Either<Seq<CommandException>, CanvasCommand> result =
                RectCommand.of(new String[] {"R", "badX1", "0", "1", "badY2"}, WIDTH, HEIGHT);

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(3, errors.size());
        assertTrue(errors.forAll(NaNException.class::isInstance));
    }

    @Test
    void rejectsWrongArgumentCountOrWrongCommandPrefix() {
        Either<Seq<CommandException>, CanvasCommand> wrongArity =
                RectCommand.of(new String[] {"R", "14", "18", "1"}, WIDTH, HEIGHT);
        Either<Seq<CommandException>, CanvasCommand> wrongPrefix =
                RectCommand.of(new String[] {"L", "14", "18", "1", "3"}, WIDTH, HEIGHT);

        assertTrue(wrongArity.isLeft());
        assertEquals(1, wrongArity.getLeft().size());
        assertInstanceOf(
                RectCommandWrongParameterNumberException.class,
                wrongArity.getLeft().head());

        assertTrue(wrongPrefix.isLeft());
        assertEquals(1, wrongPrefix.getLeft().size());
        assertInstanceOf(
                RectCommandWrongParameterNumberException.class,
                wrongPrefix.getLeft().head());
    }
}

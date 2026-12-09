package org.io.kleber.model.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.CreateCommandWrongParamNumberException;
import org.io.kleber.model.exceptions.NaNException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CreateCanvasCommandTest {

    @ParameterizedTest
    @CsvSource({"C, 20, 4, 20, 4", "c, 10, 15, 10, 15", "C, 1, 1, 1, 1"})
    void createsCommandForValidCommandAndPositiveDimensions(
            String cmd, String w, String h, int expectedWidth, int expectedHeight) {
        Either<Seq<CommandException>, CanvasCommand> result = CreateCanvasCommand.of(new String[] {cmd, w, h});

        assertTrue(result.isRight());
        CreateCanvasCommand command = assertInstanceOf(CreateCanvasCommand.class, result.get());
        assertEquals(expectedWidth, command.width());
        assertEquals(expectedHeight, command.height());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "abc", "12.5", ""})
    void rejectsInvalidWidthWithNaNException(String badWidth) {
        Either<Seq<CommandException>, CanvasCommand> result =
                CreateCanvasCommand.of(new String[] {"C", badWidth, "10"});

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(NaNException.class, errors.head());
    }

    @Test
    void accumulatesErrorsWhenBothWidthAndHeightAreInvalid() {
        Either<Seq<CommandException>, CanvasCommand> result = CreateCanvasCommand.of(new String[] {"C", "0", "foo"});

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(2, errors.size());
        assertTrue(errors.forAll(NaNException.class::isInstance));
    }

    @Test
    void rejectsWrongArgumentCount() {
        Either<Seq<CommandException>, CanvasCommand> result = CreateCanvasCommand.of(new String[] {"C", "20"});

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(CreateCommandWrongParamNumberException.class, errors.head());
    }

    @Test
    void rejectsWrongCommandPrefix() {
        Either<Seq<CommandException>, CanvasCommand> result = CreateCanvasCommand.of(new String[] {"L", "20", "4"});

        assertTrue(result.isLeft());
        Seq<CommandException> errors = result.getLeft();
        assertEquals(1, errors.size());
        assertInstanceOf(CreateCommandWrongParamNumberException.class, errors.head());
    }
}

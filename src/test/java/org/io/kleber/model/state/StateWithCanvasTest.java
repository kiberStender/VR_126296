package org.io.kleber.model.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CanvasAlreadyCreatedCreateCommandException;
import org.io.kleber.model.exceptions.CommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StateWithCanvasTest {

    private StateWithCanvas initialState;

    @BeforeEach
    void setUp() {
        initialState = StateWithCanvas.of(10, 4);
    }

    @Test
    void ofCreatesBlankCanvasWithExpectedDimensions() {
        String expected = """
                ------------
                |          |
                |          |
                |          |
                |          |
                ------------""";

        assertEquals(expected, initialState.render());
    }

    @Test
    void delegatesParseAnswerToConfiguredService() {
        Either<Seq<CommandException>, CanvasCommand> result = initialState.parseAnswer("L 1 2 4 2");

        assertTrue(result.isRight());
        assertInstanceOf(LineCommand.class, result.get());
    }

    @Test
    void handleLineCommandReturnsNewStateWithDrawnLine() {
        Either<CommandException, State> next = initialState.handle(new LineCommand(1, 2, 5, 2));

        assertTrue(next.isRight());
        State updatedState = next.get();
        assertNotSame(initialState, updatedState);

        String expected = """
                ------------
                |          |
                |xxxxx     |
                |          |
                |          |
                ------------""";
        assertEquals(expected, updatedState.render());

        // Original state remains unchanged
        assertEquals("""
                ------------
                |          |
                |          |
                |          |
                |          |
                ------------""", initialState.render());
    }

    @Test
    void handleRectCommandReturnsNewStateWithDrawnRectangle() {
        Either<CommandException, State> next = initialState.handle(new RectCommand(2, 1, 5, 3));

        assertTrue(next.isRight());
        String expected = """
                ------------
                | xxxx     |
                | x  x     |
                | xxxx     |
                |          |
                ------------""";
        assertEquals(expected, next.get().render());
    }

    @Test
    void handleBucketCommandFillsEnclosedRegion() {
        State withRect = initialState.handle(new RectCommand(2, 1, 5, 3)).get();
        Either<CommandException, State> filled = withRect.handle(new BucketCommand(3, 2, 'o'));

        assertTrue(filled.isRight());
        String expected = """
                ------------
                | xxxx     |
                | xoox     |
                | xxxx     |
                |          |
                ------------""";
        assertEquals(expected, filled.get().render());
    }

    @Test
    void handleDuplicateCreateCanvasCommandReturnsError() {
        Either<CommandException, State> result = initialState.handle(new CreateCanvasCommand(10, 4));

        assertTrue(result.isLeft());
        assertInstanceOf(CanvasAlreadyCreatedCreateCommandException.class, result.getLeft());
    }

    @Test
    void commandListIncludesSupportedDrawingCommands() {
        String help = initialState.commandList();

        assertTrue(help.contains("L x1 x2 y1 y2"));
        assertTrue(help.contains("R x1 x2 y1 y2"));
        assertTrue(help.contains("B x y c"));
    }
}

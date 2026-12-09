package org.io.kleber.model.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.InvalidCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StateWithoutCanvasTest {

    private State stateWithoutCanvas;

    @BeforeEach
    void setUp() {
        stateWithoutCanvas = StateWithoutCanvas.of();
    }

    @Test
    void ofCreatesInstanceWithDefaultParser() {
        assertInstanceOf(StateWithoutCanvas.class, stateWithoutCanvas);
    }

    @Test
    void delegatesParseAnswerToParserService() {
        Either<Seq<CommandException>, CanvasCommand> result = stateWithoutCanvas.parseAnswer("C 20 4");

        assertTrue(result.isRight());
        CreateCanvasCommand cmd = assertInstanceOf(CreateCanvasCommand.class, result.get());
        assertEquals(20, cmd.width());
        assertEquals(4, cmd.height());
    }

    @Test
    void handleCreateCanvasCommandTransitionsToStateWithCanvas() {
        Either<CommandException, State> next = stateWithoutCanvas.handle(new CreateCanvasCommand(10, 4));

        assertTrue(next.isRight());
        State nextState = next.get();
        assertNotSame(stateWithoutCanvas, nextState);
        StateWithCanvas withCanvas = assertInstanceOf(StateWithCanvas.class, nextState);

        String expectedRender = """
                ------------
                |          |
                |          |
                |          |
                |          |
                ------------""";
        assertEquals(expectedRender, withCanvas.render());
    }

    @Test
    void handleNonCreateActionCommandReturnsInvalidCommand() {
        Either<CommandException, State> lineResult = stateWithoutCanvas.handle(new LineCommand(1, 1, 3, 1));
        Either<CommandException, State> rectResult = stateWithoutCanvas.handle(new RectCommand(1, 1, 3, 3));
        Either<CommandException, State> bucketResult = stateWithoutCanvas.handle(new BucketCommand(1, 1, 'o'));

        assertTrue(lineResult.isLeft());
        assertInstanceOf(InvalidCommand.class, lineResult.getLeft());

        assertTrue(rectResult.isLeft());
        assertInstanceOf(InvalidCommand.class, rectResult.getLeft());

        assertTrue(bucketResult.isLeft());
        assertInstanceOf(InvalidCommand.class, bucketResult.getLeft());
    }

    @Test
    void renderReturnsEmptyStringWhenNoCanvasExists() {
        assertEquals("", stateWithoutCanvas.render());
    }

    @Test
    void commandListIncludesCreateAndQuitCommands() {
        String help = stateWithoutCanvas.commandList();

        assertTrue(help.contains("C width height"));
        assertTrue(help.contains("Q"));
    }
}

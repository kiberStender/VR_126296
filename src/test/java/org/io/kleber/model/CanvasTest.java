package org.io.kleber.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.vavr.collection.Array;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.CommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CanvasTest {

    private Canvas blankCanvas;

    @BeforeEach
    void setUp() {
        Array<Character> blankRow = Array.fill(10, ' ');
        blankCanvas = new Canvas(10, 5, Array.fill(5, blankRow));
    }

    @Test
    void rendersEmptyCanvasWithBorders() {
        String expected = """
                ------------
                |          |
                |          |
                |          |
                |          |
                |          |
                ------------""";

        assertEquals(expected, blankCanvas.render());
    }

    @Test
    void drawsHorizontalLineAndPreservesOriginalCanvas() {
        Either<CommandException, Canvas> result = blankCanvas.drawLine(2, 2, 6, 2);

        assertTrue(result.isRight());
        Canvas updated = result.get();
        assertNotSame(blankCanvas, updated);

        // Original canvas stays untouched
        assertEquals(' ', blankCanvas.grid().get(1).get(1));

        String expected = """
                ------------
                |          |
                | xxxxx    |
                |          |
                |          |
                |          |
                ------------""";
        assertEquals(expected, updated.render());
    }

    @Test
    void drawsVerticalLineWhenCoordinatesAreReversed() {
        Either<CommandException, Canvas> result = blankCanvas.drawLine(4, 4, 4, 1);

        assertTrue(result.isRight());
        String expected = """
                ------------
                |   x      |
                |   x      |
                |   x      |
                |   x      |
                |          |
                ------------""";
        assertEquals(expected, result.get().render());
    }

    @Test
    void drawsRectangleWithReversedCornerOrder() {
        Either<CommandException, Canvas> result = blankCanvas.drawRect(6, 4, 2, 2);

        assertTrue(result.isRight());
        String expected = """
                ------------
                |          |
                | xxxxx    |
                | x   x    |
                | xxxxx    |
                |          |
                ------------""";
        assertEquals(expected, result.get().render());
    }

    @Test
    void bucketFillStopsAtRectangleWalls() {
        Canvas withRect = blankCanvas.drawRect(2, 1, 6, 3).get();
        Either<CommandException, Canvas> filled = withRect.bucketFill(3, 2, 'o');

        assertTrue(filled.isRight());
        String expected = """
                ------------
                | xxxxx    |
                | xooox    |
                | xxxxx    |
                |          |
                |          |
                ------------""";
        assertEquals(expected, filled.get().render());
    }

    @Test
    void bucketFillReturnsSameInstanceWhenColorAlreadyMatches() {
        Either<CommandException, Canvas> sameColor = blankCanvas.bucketFill(1, 1, ' ');

        assertTrue(sameColor.isRight());
        assertSame(blankCanvas, sameColor.get());
    }
}

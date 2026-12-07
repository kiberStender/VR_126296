package org.io.kleber.model.state;

import io.vavr.collection.Array;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.*;

public final class StateWithCanvas implements State {
    private static final Logger log = LogManager.getLogger(StateWithCanvas.class);
    private final Canvas canvas;

    StateWithCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    @Override
    public State handle(ActionCanvasCommand command) {
        return switch (command) {
            case CreateCanvasCommand ignored -> {
                log.info("Canvas is already created");
                yield this;
            }
            case LineCommand lc ->
                canvas.drawLine(lc.x1(), lc.y1(), lc.x2(), lc.y2())
                        .fold(
                                error -> {
                                    log.error(error.getMessage(), error);
                                    return this;
                                },
                                nCanvas -> {
                                    log.info("\n{}", nCanvas.render());
                                    return new StateWithCanvas(nCanvas);
                                });
            case RectCommand rc ->
                canvas.drawRect(rc.x1(), rc.y1(), rc.x2(), rc.y2())
                        .fold(
                                error -> {
                                    log.error(error.getMessage(), error);
                                    return this;
                                },
                                nCanvas -> {
                                    log.info("\n{}", nCanvas.render());
                                    return new StateWithCanvas(nCanvas);
                                });
            case BucketCommand bc ->
                canvas.bucketFill(bc.x(), bc.y(), bc.c())
                        .fold(
                                error -> {
                                    log.error(error.getMessage(), error);
                                    return this;
                                },
                                nCanvas -> {
                                    log.info("\n{}", nCanvas.render());
                                    return new StateWithCanvas(nCanvas);
                                });
        };
    }

    @Override
    public String commandList() {
        return """
            Valid commands
            | Command       | Desc                                                                  |
            | ------------- | --------------------------------------------------------------------- |
            | L x1 x2 y1 y2 | Command to create a line                                              |
            | R x1 x2 y1 y2 | Command to create a rectangle                                         |
            | B x y c       | Command to create a bucket where c is the character that will fill it |
            """;
    }

    public String render() {
        return canvas.render();
    }

    static StateWithCanvas of(int width, int height) {
        Array<Character> blankRow = Array.fill(width, ' ');
        Array<Array<Character>> blankGrid = Array.fill(height, blankRow);
        return new StateWithCanvas(new Canvas(width, height, blankGrid));
    }
}

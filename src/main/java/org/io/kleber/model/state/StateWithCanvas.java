package org.io.kleber.model.state;

import io.vavr.collection.Array;
import io.vavr.collection.Seq;
import io.vavr.control.Either;
import org.io.kleber.model.Canvas;
import org.io.kleber.model.commands.*;
import org.io.kleber.model.exceptions.CanvasAlreadyCreatedCreateCommandException;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.services.parse.ParseAnswerService;
import org.io.kleber.services.parse.ParseAnswerServiceWithCanvas;

public final class StateWithCanvas implements State {
    private final Canvas canvas;
    private final ParseAnswerService parseAnswerService;

    StateWithCanvas(Canvas canvas, ParseAnswerService parseAnswerService) {
        this.canvas = canvas;
        this.parseAnswerService = parseAnswerService;
    }

    public Either<Seq<CommandException>, CanvasCommand> parseAnswer(String answer) {
        return parseAnswerService.parseAnswer(answer);
    }

    @Override
    public Either<CommandException, State> handle(ActionCanvasCommand command) {
        return (switch (command) {
                    case CreateCanvasCommand ignored ->
                        Either.<CommandException, Canvas>left(new CanvasAlreadyCreatedCreateCommandException());
                    case LineCommand lc -> canvas.drawLine(lc.x1(), lc.y1(), lc.x2(), lc.y2());
                    case RectCommand rc -> canvas.drawRect(rc.x1(), rc.y1(), rc.x2(), rc.y2());
                    case BucketCommand bc -> canvas.bucketFill(bc.x(), bc.y(), bc.c());
                })
                .map(nCanvas -> new StateWithCanvas(nCanvas, parseAnswerService));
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

    @Override
    public String render() {
        return canvas.render();
    }

    static StateWithCanvas of(int width, int height) {
        Array<Character> blankRow = Array.fill(width, ' ');
        Array<Array<Character>> blankGrid = Array.fill(height, blankRow);
        Canvas canvas = new Canvas(width, height, blankGrid);
        ParseAnswerService parseAnswerService = new ParseAnswerServiceWithCanvas(canvas);
        return new StateWithCanvas(canvas, parseAnswerService);
    }
}

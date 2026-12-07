package org.io.kleber.model;

import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.Array;
import io.vavr.collection.HashSet;
import io.vavr.collection.Queue;
import io.vavr.collection.Set;
import io.vavr.control.Either;
import org.io.kleber.model.exceptions.*;

public record Canvas(int width, int height, Array<Array<Character>> grid) {
    public Either<CommandException, Canvas> drawLine(int x1, int y1, int x2, int y2) {
        if (!inBounds(x1, y1) || !inBounds(x2, y2)) {
            return Either.left(new OutOfBoundsLineCommandException(width, height));
        }
        int startX = Math.min(x1, x2);
        int endX = Math.max(x1, x2);
        int startY = Math.min(y1, y2);
        int endY = Math.max(y1, y2);

        Array<Array<Character>> nextGrid = grid;
        for (int y = startY; y <= endY; y++) {
            for (int x = startX; x <= endX; x++) {
                nextGrid = setCell(nextGrid, x, y, 'x');
            }
        }
        return Either.right(new Canvas(width, height, nextGrid));
    }

    public Either<CommandException, Canvas> drawRect(int x1, int y1, int x2, int y2) {
        if (!inBounds(x1, y1) || !inBounds(x2, y2)) {
            return Either.left(new OutOfBoundsRectCommandException(width, height));
        }
        int left = Math.min(x1, x2);
        int right = Math.max(x1, x2);
        int top = Math.min(y1, y2);
        int bottom = Math.max(y1, y2);

        // Top, bottom, left, and right edges using 'x'
        return drawLine(left, top, right, top)
                .flatMap(c -> c.drawLine(left, bottom, right, bottom))
                .flatMap(c -> c.drawLine(left, top, left, bottom))
                .flatMap(c -> c.drawLine(right, top, right, bottom));
    }

    public Either<CommandException, Canvas> bucketFill(int x, int y, char color) {
        if (!inBounds(x, y)) {
            return Either.left(new OutOfBoundsBucketCommandException(x, y));
        }
        char targetColor = cellAt(grid, x, y);
        if (targetColor == color) {
            return Either.right(this);
        }

        Array<Array<Character>> nextGrid = grid;
        Queue<Tuple2<Integer, Integer>> queue = Queue.of(Tuple.of(x, y));
        Set<Tuple2<Integer, Integer>> visited = HashSet.of(Tuple.of(x, y));

        while (!queue.isEmpty()) {
            var popped = queue.dequeue();
            Tuple2<Integer, Integer> current = popped._1;
            queue = popped._2;

            int cx = current._1;
            int cy = current._2;
            nextGrid = setCell(nextGrid, cx, cy, color);

            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                int nx = cx + d[0];
                int ny = cy + d[1];
                Tuple2<Integer, Integer> nextPt = Tuple.of(nx, ny);
                if (inBounds(nx, ny) && !visited.contains(nextPt) && cellAt(nextGrid, nx, ny) == targetColor) {
                    visited = visited.add(nextPt);
                    queue = queue.enqueue(nextPt);
                }
            }
        }

        return Either.right(new Canvas(width, height, nextGrid));
    }

    public String render() {
        String horizontalBorder = "-".repeat(width + 2);
        var sb = new StringBuilder(horizontalBorder).append('\n');
        for (int y = 1; y <= height; y++) {
            sb.append('|');
            Array<Character> row = grid.get(y - 1);
            for (int x = 1; x <= width; x++) {
                sb.append(row.get(x - 1));
            }
            sb.append("|\n");
        }
        return sb.append(horizontalBorder).toString();
    }

    private boolean inBounds(int x, int y) {
        return x >= 1 && x <= width && y >= 1 && y <= height;
    }

    private static char cellAt(Array<Array<Character>> g, int x, int y) {
        return g.get(y - 1).get(x - 1);
    }

    private static Array<Array<Character>> setCell(Array<Array<Character>> g, int x, int y, char value) {
        Array<Character> row = g.get(y - 1).update(x - 1, value);
        return g.update(y - 1, row);
    }
}

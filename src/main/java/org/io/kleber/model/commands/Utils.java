package org.io.kleber.model.commands;

import io.vavr.Function2;
import io.vavr.control.Try;
import io.vavr.control.Validation;
import org.io.kleber.model.exceptions.BucketCommandWrongCharException;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.exceptions.NaNException;

class Utils {
    static Validation<CommandException, Integer> parseIntParam(String name, String token) {
        return Try.of(() -> Integer.parseInt(token))
                .flatMap(value -> {
                    if (value > 0) return Try.success(value);
                    else return Try.failure(new Exception("0 or negative"));
                })
                .toValidation(() ->
                        new NaNException("'" + name + "' must be a valid integer bigger than 0, got: '" + token + "'"));
    }

    static Validation<CommandException, Character> parseCharParam(String name, String token) {
        char[] tokens = token.toCharArray();
        if (tokens.length != 1) {
            return Validation.invalid(new BucketCommandWrongCharException(
                    "'" + name + "' must be a valid character, got: '" + token + "'"));
        } else return Validation.valid(tokens[0]);
    }

    static Function2<Integer, Integer, Boolean> inBounds(int width, int height) {
        return (x, y) -> x >= 1 && x <= width && y >= 1 && y <= height;
    }
}

package org.io.kleber.model.exceptions;

public sealed class RectCommandException extends CommandException
        permits OutOfBoundsRectCommandException, RectCommandWrongParameterNumberException {}

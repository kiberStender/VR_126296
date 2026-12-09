package org.io.kleber.model.exceptions;

public sealed class LineCommandException extends CommandException
        permits LineCommandWrongParameterNumberException,
                NonOrthogonalLineCommandException,
                OutOfBoundsLineCommandException {}

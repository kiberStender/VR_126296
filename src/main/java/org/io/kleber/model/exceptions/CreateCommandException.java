package org.io.kleber.model.exceptions;

public sealed class CreateCommandException extends CommandException
        permits CanvasAlreadyCreatedCreateCommandException,
                CreateCommandWrongParamNumberException,
                CreateCommandWrongParametersException {}

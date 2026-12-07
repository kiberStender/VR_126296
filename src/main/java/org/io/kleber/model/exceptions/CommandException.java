package org.io.kleber.model.exceptions;

public sealed class CommandException extends Throwable
        permits BucketCommandException,
                CreateCommandException,
                LineCommandException,
                NaNException,
                RectCommandException,
                UnknownCommand {}

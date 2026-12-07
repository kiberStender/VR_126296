package org.io.kleber.model.commands;

public sealed interface CanvasCommand
        permits BucketCommand, CreateCanvasCommand, LineCommand, QuitCommand, RectCommand {}

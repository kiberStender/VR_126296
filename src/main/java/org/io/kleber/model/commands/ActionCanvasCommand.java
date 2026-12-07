package org.io.kleber.model.commands;

public sealed interface ActionCanvasCommand extends CanvasCommand
        permits BucketCommand, CreateCanvasCommand, LineCommand, RectCommand {}

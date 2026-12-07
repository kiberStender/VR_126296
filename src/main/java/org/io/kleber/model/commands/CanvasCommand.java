package org.io.kleber.model.commands;

public sealed interface CanvasCommand permits ActionCanvasCommand, BucketCommand, QuitCommand {}

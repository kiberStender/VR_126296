package org.io.kleber.model.exceptions;

public sealed class BucketCommandException extends CommandException
        permits BucketCommandWrongCharException,
                BucketCommandWrongParameterException,
                OutOfBoundsBucketCommandException {}

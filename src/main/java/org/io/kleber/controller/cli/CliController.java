package org.io.kleber.controller.cli;

import io.reactivex.rxjava3.core.Completable;

public interface CliController {
    Completable process();
}

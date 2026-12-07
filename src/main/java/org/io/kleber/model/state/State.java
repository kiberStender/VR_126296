package org.io.kleber.model.state;

public sealed interface State permits StateWithCanvas, StateWithoutCanvas {
    State handle(String answer);
}

package org.io.kleber.controller.cli;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.reactivex.rxjava3.observers.TestObserver;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CliControllerImplTest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream outBuffer;
    private CliControllerImpl controller;

    @BeforeEach
    void setUp() {
        originalIn = System.in;
        originalOut = System.out;
        outBuffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outBuffer, true, StandardCharsets.UTF_8));
        controller = new CliControllerImpl();
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void provideInput(String script) {
        System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void completesCleanlyOnQuitCommand() {
        provideInput("q\n");

        TestObserver<Void> observer = controller.process().test();
        observer.awaitDone(5, TimeUnit.SECONDS);

        observer.assertNoErrors();
        observer.assertComplete();
    }

    @Test
    void completesCleanlyWhenInputStreamReachesEofWithoutQuit() {
        provideInput("H\nC 5 3\n");

        assertDoesNotThrow(() -> controller.process().blockingAwait(5, TimeUnit.SECONDS));
        String consoleOut = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOut.contains("Type H for help"));
        assertTrue(consoleOut.contains("enter command:"));
    }

    @Test
    void processesDrawingCommandsAndIgnoresBlankLinesBeforeQuit() {
        String script = """

                   \s
                C 10 4
                L 1 2 5 2
                R 2 1 5 3
                B 3 2 o
                H
                Q
                """;
        provideInput(script);

        TestObserver<Void> observer = controller.process().test();
        observer.awaitDone(5, TimeUnit.SECONDS);

        observer.assertNoErrors();
        observer.assertComplete();
    }

    @Test
    void survivesInvalidCommandsAndContinuesUntilQuit() {
        String script = """
                L 1 2 5 2
                C bad height
                C 6 3
                L 1 1 4 4
                Q
                """;
        provideInput(script);

        TestObserver<Void> observer = controller.process().test();
        observer.awaitDone(5, TimeUnit.SECONDS);

        observer.assertNoErrors();
        observer.assertComplete();
    }

    @Test
    void emitsPromptsForEachTurnBeforeQuit() {
        provideInput("H\nQ\n");

        controller.process().blockingAwait(5, TimeUnit.SECONDS);
        String consoleOut = outBuffer.toString(StandardCharsets.UTF_8);
        assertFalse(consoleOut.isBlank());
        assertTrue(consoleOut.contains("enter command:"));
    }
}

package org.io.kleber.controller.cli;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.vavr.control.Try;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class CliControllerImpl implements CliController {
    private static final Logger log = LogManager.getLogger(CliControllerImpl.class);

    @Override
    public Completable process() {
        return Flowable.using(
                        () -> new Scanner(System.in, StandardCharsets.UTF_8),
                        scanner -> Flowable.<String>generate(emitter -> {
                                    System.out.println("Type your command:");
                                    if (!scanner.hasNextLine()) {
                                        emitter.onComplete();
                                        return;
                                    }
                                    emitter.onNext(scanner.nextLine());
                                })
                                .map(String::trim)
                                .filter(line -> !line.isEmpty())
                                .takeWhile(line -> !"Q".equalsIgnoreCase(line))
                                .map(this::handleLine),
                        scanner -> Try.run(scanner::close).onFailure(e -> log.warn("Failed closing Scanner", e)))
                .doOnNext(result -> log.info("{}", result))
                .doOnComplete(() -> log.info("Quit command received; loop finished"))
                .ignoreElements();
    }

    private String handleLine(String answer) {
        String[] parts = answer.split("\\s+");
        String cmd = parts[0].toUpperCase();
        return switch (cmd) {
            case "C" ->
                "Create canvas with args: " + String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
            case "L" ->
                "Draw line with args: " + String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
            case "R" ->
                "Draw rect with args: " + String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
            case "B" ->
                "Bucket fill with args: " + String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
            default -> "Unknown command: " + answer;
        };
    }
}

package org.io.kleber.controller.cli;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.vavr.collection.Seq;
import io.vavr.control.Try;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.function.Function;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.io.kleber.model.commands.ActionCanvasCommand;
import org.io.kleber.model.commands.CanvasCommand;
import org.io.kleber.model.commands.HelpCommand;
import org.io.kleber.model.exceptions.CommandException;
import org.io.kleber.model.state.State;
import org.io.kleber.model.state.StateWithoutCanvas;
import org.io.kleber.services.parse.ParseAnswerService;
import org.reactivestreams.Publisher;
import org.springframework.stereotype.Component;

@Component
public class CliControllerImpl implements CliController {
    private static final Logger log = LogManager.getLogger(CliControllerImpl.class);
    private final ParseAnswerService parseAnswerService;

    public CliControllerImpl(ParseAnswerService parseAnswerService) {
        this.parseAnswerService = parseAnswerService;
    }

    @Override
    public Completable process() {
        return Flowable.using(this::scannerSupplier, this::publish, this::close)
                .doOnNext(result -> log.info("{}", result))
                .doOnComplete(() -> log.info("Quit command received; loop finished"))
                .ignoreElements();
    }

    private Scanner scannerSupplier() {
        return new Scanner(System.in, StandardCharsets.UTF_8);
    }

    private void close(Scanner scanner) {
        Try.run(scanner::close).onFailure(e -> log.warn("Failed closing Scanner", e));
    }

    private Publisher<State> publish(Scanner scanner) {
        return emit(scanner)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .takeWhile(line -> !"Q".equalsIgnoreCase(line))
                .scan(new StateWithoutCanvas(), this::handle);
    }

    private State handle(State prev, String line) {
        return parseAnswerService.parseAnswer(line).fold(this.processException(prev), this.runCommand(prev));
    }

    private Function<Seq<CommandException>, State> processException(State state) {
        return exceptions -> {
            log.error(
                    "{}\nType H to know the available commands",
                    exceptions.map(CommandException::getMessage).mkString(","));
            return state;
        };
    }

    private Function<CanvasCommand, State> runCommand(State state) {
        return command -> switch (command) {
            case ActionCanvasCommand a ->
                state.handle(a)
                        .fold(
                                exception -> {
                                    log.error(exception.getMessage(), exception);
                                    return state;
                                },
                                nState -> {
                                    log.info("\n{}", nState.render());
                                    return nState;
                                });
            case HelpCommand ignored -> {
                log.info(state.commandList());
                yield state;
            }
        };
    }

    private Flowable<String> emit(Scanner scanner) {
        return Flowable.generate(emitter -> {
            System.out.println("enter command:");
            if (!scanner.hasNextLine()) {
                emitter.onComplete();
                return;
            }
            emitter.onNext(scanner.nextLine());
        });
    }
}

package main;

import io.vavr.collection.List;
import io.vavr.control.Option;
import io.vavr.control.Try;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Main implements CommandLineRunner {

    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        String target = List.of(args)
                .headOption()
                .filter(name -> !name.isBlank())
                .getOrElse("Fellow JVM Goblin");

        String greeting = buildSillyGreeting(target)
                .getOrElse("Beep boop. Greetings failed successfully.");

        log.info(greeting);
    }

    private Try<String> buildSillyGreeting(String name) {
        return Try.of(() -> {
            String title = Option.of(name)
                    .map(String::trim)
                    .map(n -> "Supreme Overlord " + n)
                    .get();
            return "All hail " + title + "! Spring Boot has awakened and Vavr approves.";
        });
    }
}
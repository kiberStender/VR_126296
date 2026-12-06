package org.io.kleber;

import org.io.kleber.controller.cli.CliController;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Main implements CommandLineRunner {
    private final CliController cliController;

    public Main(CliController cliController) {
        this.cliController = cliController;
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        cliController.process().blockingAwait();
    }
}

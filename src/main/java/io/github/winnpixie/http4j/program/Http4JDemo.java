package io.github.winnpixie.http4j.program;

import io.github.winnpixie.http4j.server.HttpServer;
import io.github.winnpixie.http4j.server.handlers.impl.StaticPathHandler;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Http4JDemo {
    private static final Logger logger = Logger.getLogger(Http4JDemo.class.getName());

    public static void main(String[] args) {
        // # DEFAULTS
        int port = 8080;
        Path path = Path.of(".");

        // # ARG PROCESSING
        boolean skipArg = false;
        for (int i = 0; i < args.length; i++) {
            if (i + 1 == args.length
                    || skipArg) {
                skipArg = false;
                continue;
            }

            String key = args[i];
            String value = args[i + 1];
            switch (key.toLowerCase(Locale.ROOT)) {
                case "--port", "-p":
                    port = Integer.parseInt(value);
                    skipArg = true;
                    break;
                case "--root", "-r":
                    path = Paths.get(value);
                    skipArg = true;
                    break;
                default:
                    logger.log(Level.INFO, "http4j [key]... [value]...");
                    logger.log(Level.INFO, "> CLIENT ARGS");
                    logger.log(Level.INFO, "> --url, -u URL");
                    logger.log(Level.INFO, "> SERVER ARGS");
                    logger.log(Level.INFO, "> --root, -r PATH");
                    logger.log(Level.INFO, "> --port, -p PORT");
                    break;
            }
        }

        // # RUNNERS
        logger.log(Level.INFO, "Server demo");
        runServer(port, path);
    }

    private static void runServer(int port, Path root) {
        StaticPathHandler handler = new StaticPathHandler();
        handler.setRoot(root);

        HttpServer server = new HttpServer(port); // OPTIONAL: user-defined limit for socket back-log amount
        server.getPathHandlers().add(handler);

        server.start();
    }
}

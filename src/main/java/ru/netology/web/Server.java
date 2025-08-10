package ru.netology.web;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Server {
    final List<String> validPaths = List.of("/index.html", "/spring.svg", "/spring.png", "/resources.html",
            "/styles.css", "/app.js", "/links.html", "/forms.html", "/classic.html", "/events.html", "/events.js");
    ExecutorService executorService;
    private final Map<String, Map<String, Handler>> handlers = new HashMap<>(); // Key: HTTP Method, Value: Map<Path, Handler>

    public void addHandler(String method, String path, Handler handler) {
        handlers.computeIfAbsent(method, k -> new HashMap<>()).put(path, handler);
    }

    // Ищем обработчик по методу и пути
    private Handler findHandler(String method, String path) {
        Map<String, Handler> methodHandlers = handlers.get(method);
        if (methodHandlers == null) {
            return null;
        }
        return methodHandlers.get(path);
    }

    public Server(int numberOfThreads) {
        executorService = Executors.newFixedThreadPool(numberOfThreads);
    }

    public void start(int port) {
        System.out.println("Server start " + port);
        try (final var serverSocket = new ServerSocket(port)) {
            while (true) {
                System.out.println("Client connect ");
                final var socket = serverSocket.accept();
                executorService.execute(() -> connectionProcessing(socket));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void connectionProcessing(Socket socket) {
        try (
                final var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                final var out = new BufferedOutputStream(socket.getOutputStream())
        ) {
            Request request = new Request(in); // Создаем объект запроса
            Handler handler = findHandler(request.getMethod(), request.getPath()); // Ищем подходящий обработчик

            if (handler != null) {
                handler.handle(request, out); // Вызываем обработчик
            } else {
                //   sendNotFound(out); // Отправляем 404
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}



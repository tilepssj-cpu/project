package kg.ecla.vetclinic.controller;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.concurrent.Task;

/** Runs slow work (PBKDF2 takes a moment) without freezing the window. */
final class Background {

    private Background() {
    }

    static <T> void run(Callable<T> work, Consumer<T> onSuccess, Runnable onFailure) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> {
            onFailure.run();
            Dialogs.error(task.getException());
        });
        Thread.ofPlatform().daemon().start(task);
    }
}

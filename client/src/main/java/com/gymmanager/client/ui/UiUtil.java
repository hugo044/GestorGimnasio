package com.gymmanager.client.ui;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;

import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

/** Utilidades compartidas por las pestañas de la interfaz. */
final class UiUtil {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UiUtil() {
    }

    static <S, T> TableColumn<S, T> column(String title, double width, Function<S, T> getter) {
        TableColumn<S, T> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
        return column;
    }

    /** Ejecuta la llamada de red fuera del hilo de JavaFX y devuelve el resultado en él. */
    static <T> void async(Callable<T> work, Consumer<T> onSuccess) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        task.setOnFailed(e -> showError(task.getException()));
        Thread thread = new Thread(task, "api-call");
        thread.setDaemon(true);
        thread.start();
    }

    static void showError(Throwable error) {
        Runnable show = () -> {
            Alert alert = new Alert(Alert.AlertType.ERROR, error.getMessage());
            alert.setHeaderText("No se pudo completar la operación");
            alert.show();
        };
        if (Platform.isFxApplicationThread()) {
            show.run();
        } else {
            Platform.runLater(show);
        }
    }

    static void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).show();
    }
}

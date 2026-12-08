package com.gymmanager.client.tools;

import com.gymmanager.client.api.ApiClient;
import com.gymmanager.client.ui.MainView;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;

/**
 * Herramienta de desarrollo (no forma parte de la aplicación) que genera las capturas del README.
 * Necesita la API arrancada con datos.
 *
 * <p>Uso: {@code ScreenshotTool <urlApi> <carpetaSalida>}, con el classpath del proyecto.
 */
public final class ScreenshotTool {

    private static final List<String> NAMES = List.of("members", "classes", "bookings");

    private ScreenshotTool() {
    }

    public static void main(String[] args) throws Exception {
        ApiClient api = new ApiClient(args[0]);
        Path outputDir = Path.of(args[1]);
        Files.createDirectories(outputDir);

        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        started.await();

        CompletableFuture<Void> done = new CompletableFuture<>();
        Platform.runLater(() -> {
            MainView view = new MainView(api);
            Scene scene = new Scene(view, 900, 520);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.show();
            capture(0, view, scene, stage, outputDir, done);
        });

        try {
            done.get();
        } finally {
            Platform.exit();
        }
    }

    /** Selecciona la pestaña, espera a que lleguen los datos de la API y guarda la captura. */
    private static void capture(int index, MainView view, Scene scene, Stage stage, Path dir,
                                CompletableFuture<Void> done) {
        if (index == NAMES.size()) {
            stage.close();
            done.complete(null);
            return;
        }
        view.getSelectionModel().select(index);
        PauseTransition wait = new PauseTransition(Duration.millis(1500));
        wait.setOnFinished(e -> {
            try {
                Path file = dir.resolve(NAMES.get(index) + ".png");
                save(scene.snapshot(null), file);
                capture(index + 1, view, scene, stage, dir, done);
            } catch (Exception ex) {
                done.completeExceptionally(ex);
            }
        });
        wait.play();
    }

    private static void save(WritableImage image, Path file) throws Exception {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        PixelReader reader = image.getPixelReader();
        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        ImageIO.write(buffered, "png", file.toFile());
        System.out.println("Captura guardada en " + file.toAbsolutePath());
    }
}

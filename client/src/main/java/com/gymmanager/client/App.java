package com.gymmanager.client;

import com.gymmanager.client.api.ApiClient;
import com.gymmanager.client.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static final String DEFAULT_API = "http://localhost:8080";

    @Override
    public void start(Stage stage) {
        String envUrl = System.getenv("GYM_API");
        String url = System.getProperty("gym.api", envUrl != null && !envUrl.isBlank() ? envUrl : DEFAULT_API);
        ApiClient api = new ApiClient(url);
        stage.setTitle("GymManager - " + api.baseUrl());
        stage.setScene(new Scene(new MainView(api), 900, 600));
        stage.show();
    }
}

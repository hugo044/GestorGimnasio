package com.gymmanager.client.ui;

import com.gymmanager.client.api.ApiClient;
import com.gymmanager.client.api.Dtos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

class ClassesTab extends Tab {

    private final ApiClient api;
    private final ObservableList<Dtos.GymClass> items = FXCollections.observableArrayList();
    private final TableView<Dtos.GymClass> table = new TableView<>(items);
    private final TextField name = new TextField();
    private final TextField instructor = new TextField();
    private final TextField description = new TextField();
    private final Spinner<Integer> capacity = new Spinner<>(1, 200, 10);
    private final DatePicker date = new DatePicker(LocalDate.now().plusDays(1));
    private final TextField time = new TextField("18:00");

    ClassesTab(ApiClient api) {
        super("Clases");
        this.api = api;
        setClosable(false);

        table.getColumns().add(UiUtil.column("ID", 50, Dtos.GymClass::id));
        table.getColumns().add(UiUtil.column("Clase", 140, Dtos.GymClass::name));
        table.getColumns().add(UiUtil.column("Monitor", 120, Dtos.GymClass::instructor));
        table.getColumns().add(UiUtil.column("Fecha", 130, c -> UiUtil.DATE_TIME.format(c.scheduledAt())));
        table.getColumns().add(UiUtil.column("Aforo", 60, Dtos.GymClass::capacity));
        table.getColumns().add(UiUtil.column("Reservas", 80, Dtos.GymClass::booked));
        table.getColumns().add(UiUtil.column("Libres", 70, Dtos.GymClass::available));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> fillForm(selected));
        VBox.setVgrow(table, Priority.ALWAYS);

        capacity.setEditable(true);
        time.setPrefColumnCount(6);
        description.setPrefColumnCount(30);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Nombre"), name, new Label("Monitor"), instructor);
        form.addRow(1, new Label("Fecha"), date, new Label("Hora (HH:mm)"), time);
        form.addRow(2, new Label("Aforo"), capacity, new Label("Descripción"), description);

        Button save = new Button("Guardar");
        save.setOnAction(e -> save());
        Button clear = new Button("Nueva");
        clear.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            fillForm(null);
        });
        Button delete = new Button("Eliminar");
        delete.setOnAction(e -> delete());
        Button refresh = new Button("Refrescar");
        refresh.setOnAction(e -> refresh());

        VBox root = new VBox(10, table, form, new HBox(8, save, clear, delete, refresh));
        root.setPadding(new Insets(12));
        setContent(root);
    }

    void refresh() {
        UiUtil.async(api::classes, list -> items.setAll(list));
    }

    private void fillForm(Dtos.GymClass c) {
        name.setText(c == null ? "" : c.name());
        instructor.setText(c == null ? "" : c.instructor());
        description.setText(c == null || c.description() == null ? "" : c.description());
        capacity.getValueFactory().setValue(c == null ? 10 : c.capacity());
        date.setValue(c == null ? LocalDate.now().plusDays(1) : c.scheduledAt().toLocalDate());
        time.setText(c == null ? "18:00" : c.scheduledAt().toLocalTime().toString());
    }

    private void save() {
        LocalDateTime when;
        try {
            when = LocalDateTime.of(date.getValue(), LocalTime.parse(time.getText().trim()));
        } catch (DateTimeParseException | NullPointerException e) {
            UiUtil.info("Fecha u hora no válidas. Usa el formato HH:mm, por ejemplo 18:30");
            return;
        }
        Dtos.GymClassRequest request = new Dtos.GymClassRequest(
                name.getText().trim(), description.getText().trim(), instructor.getText().trim(),
                capacity.getValue(), when);
        Dtos.GymClass selected = table.getSelectionModel().getSelectedItem();
        UiUtil.async(
                () -> selected == null ? api.createClass(request) : api.updateClass(selected.id(), request),
                saved -> refresh());
    }

    private void delete() {
        Dtos.GymClass selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.info("Selecciona una clase de la tabla");
            return;
        }
        UiUtil.async(() -> {
            api.deleteClass(selected.id());
            return Boolean.TRUE;
        }, done -> refresh());
    }
}

package com.gymmanager.client.ui;

import com.gymmanager.client.api.ApiClient;
import com.gymmanager.client.api.Dtos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class BookingsTab extends Tab {

    private final ApiClient api;
    private final ObservableList<Dtos.Booking> items = FXCollections.observableArrayList();
    private final TableView<Dtos.Booking> table = new TableView<>(items);
    private final ComboBox<Dtos.Member> members = new ComboBox<>();
    private final ComboBox<Dtos.GymClass> classes = new ComboBox<>();

    BookingsTab(ApiClient api) {
        super("Reservas");
        this.api = api;
        setClosable(false);

        members.setPromptText("Socio");
        members.setPrefWidth(260);
        classes.setPromptText("Clase");
        classes.setPrefWidth(260);

        table.getColumns().add(UiUtil.column("ID", 50, Dtos.Booking::id));
        table.getColumns().add(UiUtil.column("Socio", 200, Dtos.Booking::memberName));
        table.getColumns().add(UiUtil.column("Clase", 160, Dtos.Booking::className));
        table.getColumns().add(UiUtil.column("Fecha de la clase", 150,
                b -> UiUtil.DATE_TIME.format(b.classScheduledAt())));
        table.getColumns().add(UiUtil.column("Reservada el", 150, b -> UiUtil.DATE_TIME.format(b.createdAt())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button book = new Button("Reservar");
        book.setDefaultButton(true);
        book.setOnAction(e -> book());
        Button cancel = new Button("Cancelar reserva");
        cancel.setOnAction(e -> cancel());
        Button refresh = new Button("Refrescar");
        refresh.setOnAction(e -> refresh());

        HBox form = new HBox(8, new Label("Socio"), members, new Label("Clase"), classes, book);
        VBox root = new VBox(10, form, table, new HBox(8, cancel, refresh));
        root.setPadding(new Insets(12));
        setContent(root);
    }

    void refresh() {
        UiUtil.async(api::members, list -> members.getItems().setAll(list));
        UiUtil.async(api::classes, list -> classes.getItems().setAll(list));
        UiUtil.async(api::bookings, list -> items.setAll(list));
    }

    private void book() {
        Dtos.Member member = members.getValue();
        Dtos.GymClass gymClass = classes.getValue();
        if (member == null || gymClass == null) {
            UiUtil.info("Elige un socio y una clase");
            return;
        }
        UiUtil.async(() -> api.book(new Dtos.BookingRequest(member.id(), gymClass.id())), saved -> refresh());
    }

    private void cancel() {
        Dtos.Booking selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.info("Selecciona una reserva de la tabla");
            return;
        }
        UiUtil.async(() -> {
            api.cancelBooking(selected.id());
            return Boolean.TRUE;
        }, done -> refresh());
    }
}

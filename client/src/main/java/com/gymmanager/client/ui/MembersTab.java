package com.gymmanager.client.ui;

import com.gymmanager.client.api.ApiClient;
import com.gymmanager.client.api.Dtos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class MembersTab extends Tab {

    private final ApiClient api;
    private final ObservableList<Dtos.Member> items = FXCollections.observableArrayList();
    private final TableView<Dtos.Member> table = new TableView<>(items);
    private final TextField name = new TextField();
    private final TextField email = new TextField();
    private final TextField phone = new TextField();
    private final CheckBox active = new CheckBox("Socio activo");

    MembersTab(ApiClient api) {
        super("Socios");
        this.api = api;
        setClosable(false);

        table.getColumns().add(UiUtil.column("ID", 50, Dtos.Member::id));
        table.getColumns().add(UiUtil.column("Nombre", 180, Dtos.Member::name));
        table.getColumns().add(UiUtil.column("Email", 220, Dtos.Member::email));
        table.getColumns().add(UiUtil.column("Teléfono", 110, m -> m.phone() == null ? "" : m.phone()));
        table.getColumns().add(UiUtil.column("Activo", 70, m -> m.active() ? "Sí" : "No"));
        table.getColumns().add(UiUtil.column("Alta", 100,
                m -> m.joinedAt() == null ? "" : UiUtil.DATE.format(m.joinedAt())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> fillForm(selected));
        VBox.setVgrow(table, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Nombre"), name, new Label("Email"), email);
        form.addRow(1, new Label("Teléfono"), phone, active);
        name.setPrefColumnCount(18);
        email.setPrefColumnCount(22);
        active.setSelected(true);

        Button save = new Button("Guardar");
        save.setDefaultButton(true);
        save.setOnAction(e -> save());
        Button clear = new Button("Nuevo");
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
        UiUtil.async(api::members, list -> items.setAll(list));
    }

    private void fillForm(Dtos.Member m) {
        name.setText(m == null ? "" : m.name());
        email.setText(m == null ? "" : m.email());
        phone.setText(m == null || m.phone() == null ? "" : m.phone());
        active.setSelected(m == null || m.active());
    }

    private void save() {
        Dtos.MemberRequest request = new Dtos.MemberRequest(
                name.getText().trim(), email.getText().trim(), phone.getText().trim(), active.isSelected());
        Dtos.Member selected = table.getSelectionModel().getSelectedItem();
        UiUtil.async(
                () -> selected == null ? api.createMember(request) : api.updateMember(selected.id(), request),
                saved -> refresh());
    }

    private void delete() {
        Dtos.Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.info("Selecciona un socio de la tabla");
            return;
        }
        UiUtil.async(() -> {
            api.deleteMember(selected.id());
            return Boolean.TRUE;
        }, done -> refresh());
    }
}

package com.gymmanager.client.ui;

import com.gymmanager.client.api.ApiClient;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/** Ventana principal: una pestaña por entidad. Cada pestaña recarga sus datos al seleccionarse. */
public class MainView extends TabPane {

    public MainView(ApiClient api) {
        MembersTab members = new MembersTab(api);
        ClassesTab classes = new ClassesTab(api);
        BookingsTab bookings = new BookingsTab(api);
        getTabs().addAll(members, classes, bookings);

        getSelectionModel().selectedItemProperty().addListener((obs, old, tab) -> refresh(tab, members, classes, bookings));
        refresh(members, members, classes, bookings);
    }

    private void refresh(Tab tab, MembersTab members, ClassesTab classes, BookingsTab bookings) {
        if (tab == members) {
            members.refresh();
        } else if (tab == classes) {
            classes.refresh();
        } else if (tab == bookings) {
            bookings.refresh();
        }
    }
}

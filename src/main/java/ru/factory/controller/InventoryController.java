package ru.factory.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.factory.model.Brick;
import ru.factory.model.CurrentUser;

import java.util.Optional;

public class InventoryController {

    @FXML private TableView<Brick> inventoryTable;
    @FXML private TableColumn<Brick, String> nameColumn;
    @FXML private TableColumn<Brick, Integer> quantityColumn;
    @FXML private TableColumn<Brick, String> statusColumn;

    private ObservableList<Brick> data;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        data = FXCollections.observableArrayList(
                new Brick("Красный одинарный", 5000, "В наличии"),
                new Brick("Облицовочный желтый", 1200, "Мало"),
                new Brick("Силикатный двойной", 0, "Нет на складе"),
                new Brick("Кирпич ручной формовки", 800, "В наличии")
        );
        inventoryTable.setItems(data);
    }

    @FXML
    private void onIncomingClick() {
        if (CurrentUser.getUser() == null) {
            new Alert(Alert.AlertType.WARNING, "Для поступления товара необходимо авторизоваться!").showAndWait();
            return;
        }

        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Поступление");
        nameDialog.setHeaderText("Новое поступление");
        nameDialog.setContentText("Наименование кирпича:");
        Optional<String> nameOpt = nameDialog.showAndWait();
        if (nameOpt.isEmpty() || nameOpt.get().trim().isEmpty()) return;

        TextInputDialog qtyDialog = new TextInputDialog("100");
        qtyDialog.setTitle("Количество");
        qtyDialog.setHeaderText("Введите количество");
        qtyDialog.setContentText("Количество (только цифры):");
        Optional<String> qtyOpt = qtyDialog.showAndWait();

        if (qtyOpt.isPresent()) {
            try {
                int qty = Integer.parseInt(qtyOpt.get().trim());
                if (qty <= 0) throw new NumberFormatException();
                data.add(new Brick(nameOpt.get().trim(), qty, "В наличии"));
                new Alert(Alert.AlertType.INFORMATION, "Поступление добавлено!").showAndWait();
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Количество должно быть положительным целым числом!").showAndWait();
            }
        }
    }

    @FXML
    private void onOutgoingClick() {
        if (CurrentUser.getUser() == null) {
            new Alert(Alert.AlertType.WARNING, "Для отгрузки необходимо авторизоваться!").showAndWait();
            return;
        }

        ChoiceDialog<Brick> dialog = new ChoiceDialog<>(data.get(0), data);
        dialog.setTitle("Отгрузка");
        dialog.setHeaderText("Выберите кирпич для отгрузки");
        dialog.setContentText("Наименование:");

        Optional<Brick> selectedOpt = dialog.showAndWait();
        if (selectedOpt.isEmpty()) return;

        Brick brick = selectedOpt.get();

        TextInputDialog qtyDialog = new TextInputDialog("100");
        qtyDialog.setTitle("Количество отгрузки");
        qtyDialog.setHeaderText("Отгрузка: " + brick.getName());
        qtyDialog.setContentText("Количество (только цифры):");

        Optional<String> qtyOpt = qtyDialog.showAndWait();
        if (qtyOpt.isPresent()) {
            try {
                int qty = Integer.parseInt(qtyOpt.get().trim());
                if (qty <= 0 || qty > brick.getQuantity()) {
                    new Alert(Alert.AlertType.ERROR, "Неверное количество! Должно быть больше 0 и не больше текущего остатка.").showAndWait();
                    return;
                }
                // ИСПРАВЛЕНО ЗДЕСЬ ↓↓↓
                brick.quantityProperty().set(brick.getQuantity() - qty);
                inventoryTable.refresh();
                new Alert(Alert.AlertType.INFORMATION, "Отгрузка выполнена успешно!").showAndWait();
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Количество должно быть положительным целым числом!").showAndWait();
            }
        }
    }
}
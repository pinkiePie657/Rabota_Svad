package ru.factory.controller;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import ru.factory.service.ChatService;
import java.io.IOException;
import java.net.URL;
import java.util.List;
public class MainController {
    @FXML
    private StackPane contentArea;
    @FXML
    private ListView<String> chatListView;
    private final ChatService chatService = new ChatService();
    private int lastMessageId = 0;
    private Timeline chatTimeline;
    @FXML
    public void initialize() {
        setupChatUpdater();
    }
    private void setupChatUpdater() {
        chatTimeline = new Timeline(new KeyFrame(Duration.seconds(2), ev -> {
            if (contentArea != null) {
                Node chatNode = contentArea.lookup("#chatListView");
                if (chatNode instanceof ListView) {
                    ListView<String> lv = (ListView<String>) chatNode;
                    List<String> newMsgs = chatService.getNewMessages(lastMessageId);
                    if (newMsgs != null && !newMsgs.isEmpty()) {
                        lv.getItems().addAll(newMsgs);
                        lastMessageId += newMsgs.size();
                        lv.scrollTo(lv.getItems().size() - 1);
                    }
                }
            }
        }));
        chatTimeline.setCycleCount(Animation.INDEFINITE);
        chatTimeline.play();
    }
    @FXML
    private void showInventory() {
        loadView("/inventory.fxml");
    }
    @FXML
    private void showProduction() {
        loadView("/production.fxml");
    }
    @FXML
    private void showChat() {
        loadView("/chat.fxml");
    }
    private void loadView(String fxmlPath) {
        try {
            System.out.println("Пытаюсь загрузить: " + fxmlPath);
            URL res = getClass().getResource(fxmlPath);

            if (res == null) {
                res = MainController.class.getClassLoader().getResource(fxmlPath.substring(1));
            }
            if (res != null) {
                Node node = FXMLLoader.load(res);
                contentArea.getChildren().setAll(node);
                System.out.println("Успешно загружено!");
            } else {
                System.err.println("ОШИБКА: Ресурс не найден по пути: " + fxmlPath);
                // Выведем, где именно Java ищет файлы
                System.out.println("Class location: " + getClass().getProtectionDomain().getCodeSource().getLocation());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    private javafx.scene.control.TextField messageInput;
    @FXML
    private void sendMessage() {
        String text = messageInput.getText();
        if (text != null && !text.trim().isEmpty()) {
            chatService.sendMessage(1, text);
            messageInput.clear();
        }
    }
    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            if (chatTimeline != null) chatTimeline.stop(); // Останавливаем таймер при выходе
            Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void showProfile() {
        loadView("/profile.fxml");
    }
}
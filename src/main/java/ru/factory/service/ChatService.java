package ru.factory.service;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import ru.factory.dao.DatabaseHandler;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class ChatService extends Service<List<String>> {
    @Override
    protected Task<List<String>> createTask() {
        return new Task<>() {
            @Override
            protected List<String> call() throws Exception {
                while (!isCancelled()) {
                    List<String> messages = fetchMessagesFromDB();
                    updateValue(messages);
                    Thread.sleep(3000); // Обновляем каждые 3 секунды
                }
                return null;
            }
        };
    }
    public List<String> getNewMessages(int lastId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT m.id, u.username, m.message FROM chat_messages m " +
                "JOIN users u ON m.sender_id = u.id WHERE m.id > ? ORDER BY m.id ASC";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lastId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("username") + ": " + rs.getString("message"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    private List<String> fetchMessagesFromDB() {
        return DatabaseHandler.getMessages();
    }
    public void sendMessage(int i, String text) {
    }

}
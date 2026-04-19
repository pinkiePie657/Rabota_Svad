package ru.factory.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {
    private static final String URL = "jdbc:postgresql://localhost:5432/brick_factory";
    private static final String USER = "brick_factory";
    private static final String PASS = "user12";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * Возвращает последние 50 сообщений чата
     * (используется в ChatController)
     */
    public static List<String> getMessages() {
        List<String> messages = new ArrayList<>();
        String sql = "SELECT COALESCE(u.username, 'Гость') AS username, " +
                "       m.message " +
                "FROM chat_messages m " +
                "LEFT JOIN users u ON m.sender_id = u.id " +
                "ORDER BY m.sent_at DESC LIMIT 50";

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                messages.add(rs.getString("username") + ": " + rs.getString("message"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }
}
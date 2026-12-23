package com.elyjah.chatbotservice.repository;

import com.elyjah.chatbotservice.entity.ChatInfo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcChatHistoryRepository implements ChatHistoryRepository {

    //JdbcTemplate 是 Spring 封装的数据库操作工具
    private final JdbcTemplate jdbcTemplate;

    public JdbcChatHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(String chatId, String title) {
        String t = title == null ? "新会话" : title;
        jdbcTemplate.update("""
                INSERT INTO chat_sessions (chat_id, title) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE title = ?
                """, chatId, t, t);
    }

    @Override
    public void clearByChatId(String chatId) {
        jdbcTemplate.update("DELETE FROM chat_sessions WHERE chat_id = ?", chatId);
    }

    @Override
    public List<ChatInfo> getChats() {
        return jdbcTemplate.query(
                "SELECT chat_id, title FROM chat_sessions ORDER BY updated_time DESC",
                (rs, rowNum) -> new ChatInfo(rs.getString("chat_id"), rs.getString("title")));
    }
}

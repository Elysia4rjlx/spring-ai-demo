package com.elyjah.chatbotservice.repository;

import com.elyjah.chatbotservice.entity.ChatInfo;

import java.util.List;

public interface ChatHistoryRepository {
    void save(String chatId, String title);
    void clearByChatId(String chatId);
    List<ChatInfo> getChats();
}

package com.elyjah.chatbotservice.controller;

import com.elyjah.chatbotservice.entity.ChatInfo;
import com.elyjah.chatbotservice.entity.MessageVO;
import com.elyjah.chatbotservice.repository.ChatHistoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatClient chatClient;
    @Autowired
    private SessionService sessionService;

    @Autowired
    private ChatHistoryRepository memoryChatHistoryRepository;

    public ChatController(ChatClient deepseekChatClient) {
        this.chatClient = deepseekChatClient;
    }

    @RequestMapping(value = "/stream", produces = "text/html;charset=utf-8")
    public Flux<String> stream(String prompt, String chatId){
        log.info("chatId:{}, prompt:{}", chatId, prompt);
        memoryChatHistoryRepository.save(chatId, prompt);
        return this.chatClient.prompt()
                .user(prompt)
                .advisors(SessionAdvisors.session(chatId))
                .stream()
                .content();
    }

    /**
     * 获取会话列表
     * @return
     */
    @RequestMapping("/getChatIds")
    public List<ChatInfo> getChatIds(){
        return memoryChatHistoryRepository.getChats();
    }

    /**
     * 获取会话记录
     * @param chatId
     */
    @RequestMapping("/getChatHistory")
    public List<MessageVO> getChatHistory(String chatId){
        log.info("获取会话记录, chatId:{}", chatId);
        List<Message> messages = sessionService.getActiveMessages(chatId);
        return messages.stream().map(MessageVO::new).collect(Collectors.toList());
    }

    /**
     * 删除会话
     * @param chatId
     * @return
     */
    @RequestMapping("/deleteChat")
    public Boolean deleteChat(String chatId){
        log.info("删除会话, chatId:{}", chatId);
        try {
            memoryChatHistoryRepository.clearByChatId(chatId);
            sessionService.delete(chatId);
        }catch (Exception e){
            log.error("删除会话失败, chatId:{}", chatId);
            return false;
        }
        return true;
    }

}

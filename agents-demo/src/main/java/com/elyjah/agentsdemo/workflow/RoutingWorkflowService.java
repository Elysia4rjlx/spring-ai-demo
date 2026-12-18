package com.elyjah.agentsdemo.workflow;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class RoutingWorkflowService {
    //先判断用户的需求属于什么类型，再根据判断结果，把任务交给最合适的处理流程。

    private final ChatClient chatClient;

    public RoutingWorkflowService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String execute(String question) {

        // 第一步：判断问题类型
        String category = chatClient.prompt()
                .system("""
                        判断用户问题属于哪种技术领域。
                        只能返回以下其中一个：
                        JAVA、REDIS、MYSQL、OTHER。
                        不要返回其他内容。
                        """)
                .user(question)
                .call()
                .content()
                .trim()
                .toUpperCase();

        // 第二步：根据类型选择处理逻辑
        return switch (category) {
            case "JAVA" -> askAI(question, "你是一名 Java 技术专家");
            case "REDIS" -> askAI(question, "你是一名 Redis 技术专家");
            case "MYSQL" -> askAI(question, "你是一名 MySQL 技术专家");
            default -> askAI(question, "你是一名计算机技术讲师");
        };
    }

    private String askAI(String question, String role) {
        return chatClient.prompt()
                .system(role + "，请面向初学者详细讲解问题。")
                .user(question)
                .call()
                .content();
    }
}

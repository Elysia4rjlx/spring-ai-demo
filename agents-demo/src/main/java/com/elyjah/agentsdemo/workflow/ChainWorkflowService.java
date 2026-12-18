package com.elyjah.agentsdemo.workflow;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChainWorkflowService {
    //链式工作流，就是把一个复杂任务拆成多个有先后顺序的小任务，让前一个任务的输出成为后一个任务的输入。

    private final ChatClient chatClient;

    public ChainWorkflowService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

//    private final ChatClient chatClient;
//
//    public ChainWorkflowService(DashScopeChatModel model) {
//        this.chatClient = ChatClient.builder(model).build();
//    }

//    private final ChatClient chatClient;
//
//    public ChainWorkflowService(ChatClient chatClient) {
//        this.chatClient = chatClient;
//    }

    public String execute(String question) {

        // 第一步：分析问题
        String analysis = chatClient.prompt()
                .system("你是一个技术问题分析助手，请分析用户的问题，提取核心知识点。")
                .user(question)
                .call()
                .content();

        // 第二步：根据分析结果生成回答
        return chatClient.prompt()
                .system("你是一名 Java 技术讲师，请根据问题分析结果详细讲解，面向初学者。")
                .user("""
                        用户问题：%s

                        问题分析：%s

                        请根据以上内容生成详细讲解。
                        """.formatted(question, analysis))
                .call()
                .content();
    }
}
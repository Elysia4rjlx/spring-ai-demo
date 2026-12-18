package com.elyjah.agentsdemo.workflow;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class ParallelWorkflowService {
//    并行化工作流，就是把一个复杂任务拆成多个可以独立处理的子任务，同时执行，最后再汇总结果。

    private final ChatClient chatClient;

    public ParallelWorkflowService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String execute(String question) {

        // 任务 A：分析优点
        CompletableFuture<String> advantages =
                CompletableFuture.supplyAsync(() ->
                        askAI(question, "分析它的主要优点")
                );

        // 任务 B：分析缺点
        CompletableFuture<String> disadvantages =
                CompletableFuture.supplyAsync(() ->
                        askAI(question, "分析它的主要缺点")
                );

        // 任务 C：分析应用场景
        CompletableFuture<String> scenarios =
                CompletableFuture.supplyAsync(() ->
                        askAI(question, "分析它的适用场景")
                );

        // allOf 等待三个任务全部完成
        CompletableFuture.allOf(
                advantages,
                disadvantages,
                scenarios
        ).join();

        // 汇总结果
        return """
                Redis 优点：
                %s

                Redis 缺点：
                %s

                Redis 应用场景：
                %s
                """.formatted(
                advantages.join(),
                disadvantages.join(),
                scenarios.join()
        );
    }

    // 调用大模型
    private String askAI(String question, String task) {

        return chatClient.prompt()
                .system("你是一名 Java 后端技术专家，请准确、简洁地回答问题。")
                .user(question + "\n" + task)
                .call()
                .content();
    }
}
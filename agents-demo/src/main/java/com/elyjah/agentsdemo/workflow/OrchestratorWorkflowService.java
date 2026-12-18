package com.elyjah.agentsdemo.workflow;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class OrchestratorWorkflowService {
    //由一个 Orchestrator（编排器）负责理解复杂任务、动态拆分子任务、分配给不同的 Worker（工作者），最后再收集和整合结果。

    private final ChatClient chatClient;

    public OrchestratorWorkflowService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String execute(String question) {

        // 第一步：编排器拆分任务
        String result = chatClient.prompt()
                .system("""
                        你是一个任务编排器。
                        请分析用户需求，将它拆分成恰好3个相互独立的子任务。
                        严格输出3行，每行一个子任务，不要编号，不要添加其他内容。
                        """)
                .user(question)
                .call()
                .content();

        // 第二步：获取子任务
        List<String> tasks = result.lines()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        // 第三步：分配给多个 Worker 并行执行
        List<CompletableFuture<String>> futures = tasks.stream()
                .map(task -> CompletableFuture.supplyAsync(
                        () -> askAI(question, task)
                ))
                .toList();

        // 等待所有 Worker 完成
        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        ).join();

        // 第四步：收集 Worker 的结果
        String answers = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.joining("\n\n"));

        // 第五步：汇总结果
        return chatClient.prompt()
                .system("你是一名技术讲师，请整合以下分析结果，生成完整、连贯的回答。")
                .user("""
                        原始问题：%s

                        各个工作者的分析结果：
                        %s
                        """.formatted(question, answers))
                .call()
                .content();
    }

    // Worker 执行子任务
    private String askAI(String question, String task) {
        return chatClient.prompt()
                .system("你是一名技术分析专家，请认真完成分配给你的子任务。")
                .user("""
                        用户需求：%s

                        你的任务：%s
                        """.formatted(question, task))
                .call()
                .content();
    }
}

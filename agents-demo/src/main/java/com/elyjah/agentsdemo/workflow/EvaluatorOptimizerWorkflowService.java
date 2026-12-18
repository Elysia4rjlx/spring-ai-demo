package com.elyjah.agentsdemo.workflow;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class EvaluatorOptimizerWorkflowService {
    //让一个模型负责生成结果，
    // 另一个模型负责检查结果、提出修改意见，再让生成模型根据反馈不断改进，直到达到预期质量或触发停止条件。

    private final ChatClient chatClient;

    public EvaluatorOptimizerWorkflowService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String execute(String question) {

        // 第一步：生成初始答案
        String answer = generate(question);

        // 第二步：评估和优化，最多进行3轮评估
        for (int i = 0; i < 3; i++) {

            // 评估当前答案
            String evaluation = chatClient.prompt()
                    .system("""
                            你是一名严格的技术内容评审员。
                            请检查回答是否准确、完整、容易理解。

                            如果符合要求，第一行只输出 PASS。
                            如果不符合要求，第一行输出 IMPROVE，
                            并在后面指出具体问题和修改建议。
                            """)
                    .user("""
                            用户问题：
                            %s

                            当前回答：
                            %s
                            """.formatted(question, answer))
                    .call()
                    .content()
                    .trim();

            // 通过评估，结束循环
            if (evaluation.startsWith("PASS")) {
                break;
            }

            // 最后一轮不再继续优化
            if (i == 2) {
                break;
            }

            // 根据评估意见优化答案
            answer = chatClient.prompt()
                    .system("你是一名技术内容优化专家，请根据评审意见修改原回答。")
                    .user("""
                            原始问题：
                            %s

                            原始回答：
                            %s

                            评审意见：
                            %s

                            请输出修改后的完整回答。
                            """.formatted(question, answer, evaluation))
                    .call()
                    .content();
        }

        return answer;
    }

    // 生成初始答案
    private String generate(String question) {
        return chatClient.prompt()
                .system("你是一名 Java 技术讲师，请面向初学者详细讲解问题。")
                .user(question)
                .call()
                .content();
    }
}

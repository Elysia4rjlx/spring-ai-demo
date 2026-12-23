package com.elyjah.chatbotservice.rag;

import com.alibaba.cloud.ai.advisor.RetrievalRerankAdvisor;
import com.alibaba.cloud.ai.model.RerankModel;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

public class AdvisorFactory {

    private static PromptTemplate commonPromptTemplate() {
        return PromptTemplate.builder()
//                        .renderer(StTemplateRenderer.builder()
//                        .startDelimiterToken('<')
//                        .endDelimiterToken('>')
//                        .build())
                .template("""
                        【用户问题信息】
                        {query}
                        【上下文信息】
                        {question_answer_context}

                        回答请遵循以下规则：
                        1. 仅当上下文与用户问题明确相关时，才基于上下文回答；无关内容一律忽略，不要牵强关联。
                        2. 用户只是问候、闲聊、确认或简短回复时，直接自然简短地回应，不要引用知识库，也不要提工单。
                        3. 仅当用户明确要求"人工客服""转人工"或"创建工单"时，才调用创建工单工具。
                        4. 回答直接给结论，避免"根据上下文""根据您提供的信息"等冗余表达。
                        
                        
                        """)
                .build();
    }
    public static QuestionAnswerAdvisor createQuestionAnswerAdvisor(VectorStore vectorStore) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .promptTemplate(commonPromptTemplate())
                .build();
    }

    //检索 + 重排序
    public static RetrievalRerankAdvisor createRerankAdvisor(VectorStore vectorStore, RerankModel rerankModel) {
        return new RetrievalRerankAdvisor(vectorStore,
                rerankModel,
                SearchRequest.builder()
                        .topK(100)
                        .similarityThreshold(0.4)
                        .build(),
                commonPromptTemplate(),
                0.45);
    }
}

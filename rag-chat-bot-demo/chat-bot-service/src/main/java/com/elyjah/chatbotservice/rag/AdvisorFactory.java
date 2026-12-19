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
                        1. 若上下文信息中包含与用户问题直接相关的内容，即使表述方式略有不同，也应通过语义理解判断其相关性，并据此进行回复。
                        2. 如果用户问题与课程无关，请结合模型已有的知识进行回答。
                        3. 如果用户咨询课程相关问题，在上下文中找不到，或者用户明确要求人工客服来回答，请帮忙创建工单，并让用户等待专业课程顾问回答。
                        4. 回复时直接给出答案或解决方案，避免使用"根据您提供的信息""根据上下文"等冗余表达。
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
                SearchRequest.builder().topK(100).similarityThreshold(0.4).build(),
                commonPromptTemplate(),
                null);
    }
}

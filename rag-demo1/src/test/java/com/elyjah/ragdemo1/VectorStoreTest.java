package com.elyjah.ragdemo1;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;

@SpringBootTest
public class VectorStoreTest {

//    @Autowired
//    private DashScopeEmbeddingModel embeddingModel;
//    private SimpleVectorStore simpleVectorStore;
//
//    @BeforeEach
//    void setUp() {
//        simpleVectorStore = SimpleVectorStore.builder(embeddingModel)
//                .build();
//    }

    @TestConfiguration
    static class TestConfig{
        @Bean
        public VectorStore vectorStore(DashScopeEmbeddingModel embeddingModel){
            return SimpleVectorStore.builder(embeddingModel).build();
        }
    }

    @Autowired
    private SimpleVectorStore simpleVectorStore;

    @BeforeEach
    void setUp() {
        Document doc1 = Document.builder()
                .text("红苹果最好吃")
                .build();
        Document doc2 = Document.builder()
                .text("香蕉")
                .build();
        Document doc3 = Document.builder()
                .text("苹果手机好")
                .build();
        Document doc4 = Document.builder()
                .text("华为手机一般")
                .build();
        simpleVectorStore.add(Arrays.asList(doc1,doc2,doc3,doc4));
        System.out.println("向量数据库初始化完成");
    }

    @Test
    void save() {
    }

    @Test
    void Search() {

        SearchRequest request = SearchRequest.builder()
                .query("iPhone")
                .topK(2)
                .similarityThreshold(0.7)
                .build();

        List<Document> results = simpleVectorStore.similaritySearch(request);
        results.forEach(System.out::println);
    }

    @Autowired
    private DashScopeChatModel model;
    @Test
    void testRag() {
        ChatClient chatClient = ChatClient.builder(model).build();
        QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(simpleVectorStore).build();
        String message = "买什么手机最好";
        String content = chatClient.prompt().advisors(advisor).user(message).call().content();

        System.out.println(content);
    }
    @Test
    void testRag2() {
        ChatClient chatClient = ChatClient.builder(model).build();
        String message = "什么最好吃";
        QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(simpleVectorStore)
                .searchRequest(SearchRequest.builder()
                        .query(message)
                        .topK(2)
//                        .similarityThreshold(20)
                        .build())
                .build();

        String content = chatClient.prompt().advisors(advisor).user(message).call().content();

        System.out.println(content);
    }
    @Test
    void testRag3() {
        ChatClient chatClient = ChatClient.builder(model).build();
        String message = "什么是元素";
        PromptTemplate template = new PromptTemplate("""
                        {query}
                                下面是上下文信息
                                ----------------------------------
                                {question_answer_context}
                                ----------------------------------
                                根据给定的上下文信息进行回复，并遵守以下规则：
                                1.如果上下文信息中有相关的知识，使用上下文的信息进行回复
                                2. 如果上下文信息中没有相关的知识，直接回复"不知道"
                                3，在回复时，尽量避免使用"根据提供的信息..工"根据上下文信息..."类似的话语
        """);
        QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(simpleVectorStore)
                .searchRequest(SearchRequest.builder()
                        .query(message)
                        .topK(2)
//                        .similarityThreshold(20)
                        .build())
                .promptTemplate(template)
                .build();

        String content = chatClient.prompt().advisors(advisor).user(message).call().content();

        System.out.println(content);
    }
}
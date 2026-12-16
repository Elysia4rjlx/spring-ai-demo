package com.elyjah.ragdemo1;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class RedisVectorStoreTest {

    @Autowired
    private VectorStore vectorStore;
    // starter 自动配置的 RedisVectorStore
    @Test
    void testRedisVectorStore() {
        // 存三条带元数据的文档
        vectorStore.add(List.of(
                new Document("Spring AI 很强大！支持多种向量数据库",
                        Map.of("category", "tech", "year", 2024)),
                new Document("北京是中国的首都，历史悠久",
                        Map.of("category", "geo", "year", 2023)),
                new Document("人工智能正在改变世界",
                        Map.of("category", "ai", "year", 2024))
        ));
        System.out.println("已写入 Redis");

        // 语义检索
        List<Document> results = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("机器学习")            // 和"人工智能"语义相近
                        .topK(2)
                        .similarityThreshold(0.3)
                        .build());

        System.out.println("=== 检索结果 ===");
        results.forEach(doc -> System.out.println(
                doc.getText() + " | " + doc.getMetadata()));
    }
}


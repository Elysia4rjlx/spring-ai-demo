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
class PineconeVectorStoreTest {
    @Autowired
    private VectorStore vectorStore;

    @Test
    void testPineconeVectorStore() {
        vectorStore.add(List.of(
                new Document("Spring AI 很强大！支持多种向量数据库",
                        Map.of("category", "tech", "year", 2024)),
                new Document("北京是中国的首都，历史悠久",
                        Map.of("category", "geo", "year", 2023)),
                new Document("人工智能正在改变世界",
                        Map.of("category", "ai", "year", 2024))
        ));

        List<Document> results = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("机器学习")
                        .topK(2)
                        .build());
        results.forEach(System.out::println);
    }
}

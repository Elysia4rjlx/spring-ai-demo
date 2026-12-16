package com.elyjah.ragdemo1;

import org.apache.poi.ss.formula.functions.T;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.writer.FileDocumentWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.util.List;

@SpringBootTest
public class WriterTest {

    @Value("classpath:/file/rule.txt")
    private Resource resource;

    @Test
    void testFileWriter() {

        //读取文档
        List<Document> documents = new TextReader(resource).get();

        //文档切割
        TokenTextSplitter splitter = new TokenTextSplitter(100, 50, 10, 100, true);
        List<Document> chunks = splitter.apply(documents);

        //文档写入
        FileDocumentWriter writer = new FileDocumentWriter("output.txt",true);

        writer.accept(chunks);
        System.out.println("已写出 " + chunks.size() + " 块到 output.txt");
    }


    private SimpleVectorStore simpleVectorStore;

    @Autowired
    public WriterTest(EmbeddingModel embeddingModel) {
        this.simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();
    }

    @Test
    void testPipeline() {
        //E
        List<Document> documents = new TextReader(resource).get();

        //T
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document>chunks = splitter.apply(documents);
        System.out.println("切成 " + chunks.size() + " 块");

        //L
        simpleVectorStore.add(chunks);
        System.out.println("已经写入向量库");

        //验证

        List<Document> results = simpleVectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("金卡会员年费多少")
                        .topK(2)
                        .similarityThreshold(0.3)
                        .build()
        );
        System.out.println("=== 检索结果 ===");
        results.forEach(doc -> System.out.println(doc.getText()));
    }
















}
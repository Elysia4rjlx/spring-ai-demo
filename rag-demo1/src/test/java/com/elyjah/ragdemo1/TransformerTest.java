package com.elyjah.ragdemo1;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.model.transformer.SummaryMetadataEnricher;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.util.List;

@SpringBootTest
public class TransformerTest {

    @Autowired
    private DashScopeChatModel model;


    @Value("classpath:/file/rule.txt")
    private Resource resource;

    @Test
    //Splitter：切块
    void testSplitter() {
        TextReader reader = new TextReader(resource);
        List<Document> documents = reader.get();

        Document document = documents.get(0);
        //Document document = new TextReader(resource).get().get(0);

        TokenTextSplitter splitter = new TokenTextSplitter(
                500,
                250,
                1,
                100,
                true
        );

        List<Document> chunks = splitter.apply(List.of(document));
        System.out.println("切出块数: " + chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            System.out.println("=== 块" + i + "===");
            System.out.println(chunks.get(i).getText());
        }
    }

    @Test
    //keywordEnricher:调用ai获取关键词
    void testKeywordEnricher() {
        Document document = new TextReader(resource).get().get(0);

        TokenTextSplitter splitter = new TokenTextSplitter(500, 250, 1, 100, true);

        List<Document> chunks = splitter.apply(List.of(document));

        KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(model)
                .keywordsTemplate(new PromptTemplate(
                        """
                        {context_str} 根据正文内容，用中文写出三个关键词
                        """
                ))
                .keywordCount(3)
                .build();
        List<Document> enriched = enricher.apply(chunks);

        enriched.forEach(doc -> {
            System.out.println("关键词： " + doc.getMetadata().get("excerpt_keywords"));
            System.out.println("正文： " + doc.getText().substring(
                    0,Math.min(80,doc.getText().length()
                    )));
            System.out.println();
        });
    }

    @Test
    //SummaryEnricher:调用ai写摘要
    void testSummaryEnricher() {
        Document document = new TextReader(resource).get().get(0);

        TokenTextSplitter splitter = new TokenTextSplitter(500, 250, 1, 100, true);

        List<Document> chunks = splitter.apply(List.of(document));

        SummaryMetadataEnricher enricher = new SummaryMetadataEnricher(
                model,
                List.of(
                        SummaryMetadataEnricher.SummaryType.PREVIOUS,
                        SummaryMetadataEnricher.SummaryType.CURRENT,
                        SummaryMetadataEnricher.SummaryType.NEXT
                ),
                "用中文一句话,要求不超过30字，总结这段文字: {context_str}",
                MetadataMode.NONE
        );

        List<Document> enriched = enricher.apply(chunks);

        enriched.forEach(d -> System.out.println(d.getMetadata()));


    }
















}
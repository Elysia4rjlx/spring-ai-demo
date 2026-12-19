package com.elyjah.chatbotservice.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component

public class KeywordEnricher {

    @Autowired
    private ChatModel chatModel;

    /**
     *补充关键词元信息
     * @param documents
     * @return
     */
    public List<Document> enrich(List<Document> documents) {
        KeywordMetadataEnricher enricher = KeywordMetadataEnricher.
                builder(chatModel)
                .keywordCount(3)
                .build();
        return enricher.apply(documents);
    }
}
package com.elyjah.chatbotservice.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DocumentLoader {

    @Autowired
    private ResourceLoader resourceLoader;//专门用来找资源文件

    //获取资源
    public Resource[] getResource(String location) throws IOException {
        ResourcePatternResolver resourcePatternResolver =
                new PathMatchingResourcePatternResolver(resourceLoader);

        return resourcePatternResolver.getResources(location);
    }

    //文档加载
    public List<Document> loadMarkdown() {
        List<Document> allDoc = new ArrayList<>();
        try {
            Resource[] resources = getResource("classpath:/file/*.md");
            MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                    .withHorizontalRuleCreateDocument(true)
                    .withIncludeCodeBlock(false)//丢弃代码块
                    .withIncludeBlockquote(false)//丢弃引用块
                    .build();

            for (Resource resource : resources) {
                log.info("load file: " + resource.getFilename());
                MarkdownDocumentReader reader =
                        new MarkdownDocumentReader(resource,config);
                allDoc.addAll(reader.get());
            }

        }catch (IOException e) {
            log.error("文档加载失败",e);
        }
        log.info("文档加载完成");
        return allDoc;
    }

}
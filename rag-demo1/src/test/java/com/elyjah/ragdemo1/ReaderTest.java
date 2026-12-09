package com.elyjah.ragdemo1;


import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.JsonReader;
import org.junit.jupiter.api.Test;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.ai.reader.jsoup.config.JsoupDocumentReaderConfig;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.ParagraphPdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.util.List;

@SpringBootTest
public class ReaderTest {

    //  读 JSON 对象 → 1 个 Document
    @Test
    void testJsonReader(@Value("classpath:/file/web.json")Resource resource) {
        JsonReader jsonReader = new JsonReader(resource);
        List<Document> documents = jsonReader.get();

        System.out.println("web.jsom 文档数：" + documents.size());
        for (Document document : documents) {
            System.out.println(document.getText());
        }
    }

    @Test
    void testJsonArrayReader(@Value("classpath:/file/webArray.json")Resource resource) {
        JsonReader jsonReader = new JsonReader(resource);
        List<Document> documents = jsonReader.get();

        System.out.println("webArray.jsom 文档数：" + documents.size());
        for (Document document : documents) {
            System.out.println(document.getText());
        }
    }


    @Test
    void testTextReader(@Value("classpath:/file/text.txt") Resource resource) {
        TextReader testReader = new TextReader(resource);

        List<Document> documents = testReader.get();

        System.out.println("文档数：" + documents.size());
        System.out.println("正文：");
        System.out.println(documents.get(0).getText());
        System.out.println("=== 元数据 ===");
        System.out.println(documents.get(0).getMetadata());
    }

    @Test
    void testTextReaderWithMetadata() {
        TextReader testReader = new TextReader("classpath:/file/text.txt");
        testReader.getCustomMetadata().put("author","nnn");
        testReader.getCustomMetadata().put("catrgory","111");

        List<Document> documents = testReader.get();

        System.out.println("文档数：" + documents.size());
        System.out.println("正文：");
        System.out.println(documents.get(0).getText());
        System.out.println("=== 元数据 ===");
        System.out.println(documents.get(0).getMetadata());
    }

    @Test
    void testJsoupReader(@Value("classpath:/file/my-page.html") Resource resource) {
        JsoupDocumentReader reader = new JsoupDocumentReader(resource);

        List<Document>documents = reader.get();
        System.out.println("文档数: " + documents.size());
        System.out.println("=== 正文 ===");
        for (Document document : documents) {
            System.out.println(document.getText());
        }
        System.out.println("=== 元数据 ===");
        documents.forEach(doc -> System.out.println(doc.getMetadata()));
    }


    @Test
    void testJsoupReaderWithConfig(@Value("classpath:/file/my-page.html") Resource resource) {
        JsoupDocumentReader reader = new JsoupDocumentReader(resource,
                JsoupDocumentReaderConfig.builder()
                        .selector("body")                       // 只提取 body 里的内容
                        .includeLinkUrls(true)                  // 把链接 URL 收进元数据
                        .metadataTags(List.of("author", "date")) // 提取这两个 meta 标签
                        .additionalMetadata("source", "my-page11.html")  // 自定义元数据
                        .build()
        );

        List<Document>documents = reader.get();
        System.out.println("文档数: " + documents.size());
        System.out.println("=== 正文 ===");
        for (Document document : documents) {
            System.out.println(document.getText());
        }
        System.out.println("=== 元数据 ===");
        documents.forEach(doc -> System.out.println(doc.getMetadata()));
    }

    @Test
    void testReadMarkdown(@Value("classpath:/file/code.md") Resource resource) {
        MarkdownDocumentReader reader = new MarkdownDocumentReader(resource,
                MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)// 遇到 --- 就切出新 Document
                        .withIncludeCodeBlock(false)// 代码块单独成 Document
                        .withIncludeBlockquote(false)// 引用块单独成 Document
                        .withAdditionalMetadata("filename", "code.md")
                        .build()
                );

        List<Document> documents = reader.get();
        System.out.println("文档数：" + documents.size());
        for (int i = 0; i < documents.size(); i++) {
            System.out.println("=== Document " + i + " ===");
            System.out.println(documents.get(i).getText());
            System.out.println("元数据：" + documents.get(i).getMetadata());
        }
    }

    @Test
    void testReadMarkdown1() {
        MarkdownDocumentReader reader = new MarkdownDocumentReader("classpath:/file/code.md");

        List<Document> documents = reader.get();
        System.out.println("文档数：" + documents.size());
        for (int i = 0; i < documents.size(); i++) {
            System.out.println("=== Document " + i + " ===");
            System.out.println(documents.get(i).getText());
            System.out.println("元数据：" + documents.get(i).getMetadata());
        }
    }

    @Test
    void testReadPdfPage() {
        PagePdfDocumentReader reader = new PagePdfDocumentReader("classpath:/file/sample-page.pdf",
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0)                       // 顶部边距 0
                        .withPageExtractedTextFormatter(
                                ExtractedTextFormatter.builder()
                                        .withNumberOfTopTextLinesToDelete(0)  // 不删顶部行
                                        .build())
                        .withPagesPerDocument(1)                    // 每页一个 Document
                        .build()
        );

        List<Document> documents = reader.get();
        System.out.println("按页切分，文档数: " + documents.size());
        for (Document doc : documents) {
            System.out.println("=== 第 " + doc.getMetadata().get("start_page_number") + " 页 ===");
            System.out.println(doc.getText().substring(0, Math.min(200, doc.getText().length())));
        }
    }

    @Test
    void testReadPdfParagraph() {
        PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                .withPageTopMargin(0)
                .withPagesPerDocument(1)
                .build();

        ParagraphPdfDocumentReader reader = new ParagraphPdfDocumentReader(
                "classpath:/file/sample-paragraph.pdf", config);

        List<Document> documents = reader.get();
        System.out.println("按段落切分，文档数: " + documents.size());
        for (Document doc : documents) {
            System.out.println("=== 段落 ===");
            System.out.println(doc.getText().substring(0, Math.min(200, doc.getText().length())));
            System.out.println("-------------------");
        }
    }

    @Test
    void testReadTika(@Value("classpath:/file/tika.docx") Resource resource) {
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> documents = reader.get();

        System.out.println("文档数：" + documents.size());
        documents.forEach(document -> System.out.println(document.getText()));
        System.out.println("元数据：" + documents.get(0).getMetadata());
    }
    @Test
    void testReadPPT(@Value("classpath:/file/tika.docx") Resource resource) {
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> documents = reader.get();

        System.out.println("文档数：" + documents.size());
        documents.forEach(document -> System.out.println(document.getText()));
    }
}
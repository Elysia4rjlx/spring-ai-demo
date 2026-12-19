package com.elyjah.chatbotservice.rag;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Component
public class DataInit {
    private final DocumentLoader documentLoader;
    private final KeywordEnricher keywordEnricher;
    private final VectorStore vectorStore;

    // 8 个线程的线程池：最多 8 批同时调大模型
    private final ExecutorService executorService = Executors.newFixedThreadPool(8);


    public DataInit(DocumentLoader documentLoader, KeywordEnricher keywordEnricher, VectorStore vectorStore) {
        this.documentLoader = documentLoader;
        this.keywordEnricher = keywordEnricher;
        this.vectorStore = vectorStore;
    }

    @Value("${data.is-load}")
    private boolean isLoad;

    @PostConstruct
    public void initData() {
        if (!isLoad) {
            log.info("知识库无需加载");
            return;
        }

        //1.加载文档
        List<Document>documents = documentLoader.loadMarkdown();
        log.info("文档加载完成, 数量:{}", documents.size());
        //2.文档切分
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .withPunctuationMarks(List.of('。', '！', '？', '\n'))
                .build();
        List<Document> splitDocs = splitter.apply(documents);
        log.info("文档切分完毕，数量：{}",splitDocs.size());
//        //3.关键词补充
//        List<Document> enriched = keywordEnricher.enrich(splitDocs);
//        log.info("关键词补充完毕，数量：{}",enriched.size());
//        //4、存入向量库
//        vectorStore.add(enriched);
//        log.info("知识库搭建完毕");

        processDocuments(splitDocs,10);
    }

    /**
     * 多线程分批处理文档：每批独立调大模型提关键词、写入向量库，多个批次并发执行
     * @param documents
     * @param batchSize
     */
    private void processDocuments(List<Document>documents,int batchSize) {
        log.info("开始处理{} 个文档，每批{}个",documents.size(),batchSize);

        //计算需要分几批，然后再把documents切成多个List<Document>
        int batchCount = (int) Math.ceil((double)documents.size() / batchSize);
        List<List<Document>> batches = IntStream.range(0,batchCount) //生成0到批次数
                .mapToObj(i -> new ArrayList<>(
                        documents.subList(i * batchSize,
                                Math.min((i + 1) * batchSize,documents.size())
                        )
                )).collect(Collectors.toList());
        log.info("共分为 {} 批，并发处理", batches.size());


        //门栓，每完成一批减一，全部完成才继续下一步
        CountDownLatch latch = new CountDownLatch(batches.size());

        for (List<Document> batch : batches) {
            executorService.submit(
                    () -> {
                        try{
                            List<Document> enriched = keywordEnricher.enrich(batch);
                            vectorStore.add(enriched);
                            log.info("批次写入成功，数量：{}", enriched.size());
                        } catch (Exception e) {
                            log.error("批次处理失败", e);
                        }finally {
                            // 无论成功失败都要减 1，否则主线程永远等不到归零
                            latch.countDown();
                        }
                    }
            );
        }

        //主线程在此等待
        try{
            if (!latch.await(15, TimeUnit.MINUTES)) {
                log.warn("批量导入超时，仍有任务未完成");
            }else {
                log.info("知识库搭建完毕");
            }
        } catch (InterruptedException e) {
            log.error("主线程被中断", e);
            throw new RuntimeException(e);
        }
    }
}
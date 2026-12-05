package com.elyjah.ragdemo1;

import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
class RagDemo1ApplicationTests {

    @Autowired
    private DashScopeEmbeddingModel embeddingModel;

    @Test
    void contextLoads() {
        float[] embed = embeddingModel.embed("hello world");
        System.out.println("向量维度：" + embed.length);
        System.out.println("向量内容：" + Arrays.toString(embed));
    }

    @Test
    void batchContextLoads() {
        List<String> list = List.of("hello world","hello world","hello world","hello world","hello world",
                "hello world","hello world","hello world","hello world","hello world");
        List<float[]> embed = embeddingModel.embed(list);
        System.out.println("向量维度：" + embed.size());
    }



}

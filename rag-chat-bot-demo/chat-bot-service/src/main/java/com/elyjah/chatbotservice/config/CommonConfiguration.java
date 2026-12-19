package com.elyjah.chatbotservice.config;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.model.RerankModel;
import com.elyjah.chatbotservice.rag.AdvisorFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfiguration {
    @Bean
    public SessionService sessionService() {
        return DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder()
                        .build())
                .build();
    }

    @Bean
    public ChatClient dashScopeChatClient(DashScopeChatModel chatModel,
                                            SessionService sessionService,
                                            VectorStore vectorStore,
                                            RerankModel rerankModel){
        return ChatClient.builder(chatModel)
                .defaultSystem("你叫sz高水平, 是比特教育研发的一款智能AI助手, 擅长Java 和C++, 主要工作是解决学生在学习过程中遇到的一些问题")
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(m -> m.eventFilter(EventFilter.lastN(10)))
                        .build())
//                .defaultAdvisors(AdvisorFactory.createQuestionAnswerAdvisor(vectorStore))
                .defaultAdvisors(AdvisorFactory.createRerankAdvisor(vectorStore,rerankModel))
                .build();
    }
}

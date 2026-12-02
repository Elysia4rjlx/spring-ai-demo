package com.elyjah.mcpstdioserverdemo1.config;


import com.elyjah.mcpstdioserverdemo1.service.UserService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolConfig {

    @Bean
    public ToolCallbackProvider userInfoTools(UserService service) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(service)// 扫 UserService 里的 @Tool 方法
                .build();
    }
}
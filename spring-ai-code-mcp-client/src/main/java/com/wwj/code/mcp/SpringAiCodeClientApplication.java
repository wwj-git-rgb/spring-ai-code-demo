package com.wwj.code.mcp;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * Spring AI MCP客户端应用主类
 * 
 * <p>基于Spring AI MCP客户端示例模板实现，支持SSE连接和工具调用</p>
 * <p>遵循DAS-REST-API开发规则，提供REST API接口</p>
 * 
 * @author wwj
 * @since 1.0.0
 */
@SpringBootApplication
public class SpringAiCodeClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiCodeClientApplication.class, args);
    }



    @Value("${ai.user.input:测试wwj-mcp工具}")
    private String userInput;



    @Bean
    public CommandLineRunner predefinedQuestions(ChatClient.Builder chatClientBuilder, List<McpSyncClient> mcpSyncClients,
                                                 ConfigurableApplicationContext context) {

        return args -> {
            McpSyncClient mcpSyncClient = mcpSyncClients.get(0);

            var chatClient = chatClientBuilder
                    .defaultToolCallbacks(new SyncMcpToolCallbackProvider(mcpSyncClients))
                    .build();

            System.out.println("\n>>> QUESTION: " + userInput);
            System.out.println("\n>>> ASSISTANT: " + chatClient.prompt(userInput).call().content());

            context.close();
        };
    }
}

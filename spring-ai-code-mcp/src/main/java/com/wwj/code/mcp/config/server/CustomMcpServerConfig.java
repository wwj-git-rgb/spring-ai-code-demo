package com.wwj.code.mcp.config.server;

import com.wwj.code.common.mcp.service.McpToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * MCP服务器配置类
 * 配置Spring AI MCP服务器的工具注册和传输模式
 * 
 * 包结构说明：
 * - server.resource.user: 用户资源提供者
 * - server.prompt.common: 通用提示词提供者
 * - server.completion.common: 通用自动完成提供者
 * - service.tool: 工具服务实现
 * - service.filter: 过滤器服务
 *
 * @author wwj
 * @since 1.0.0
 */
@Configuration
public class CustomMcpServerConfig {

    /**
     * 配置工具回调提供者
     * 使用MethodToolCallbackProvider自动注册带有@Tool注解的方法
     *
     * @param mcpToolServices MCP工具服务实现集合
     * @return ToolCallbackProvider 工具回调提供者
     */
    @Bean
    public ToolCallbackProvider mcpToolCallbackProvider(
            ObjectProvider<McpToolService> mcpToolServices) {

        List<Object> toolObjects = new ArrayList<>(mcpToolServices.orderedStream().toList());

        Object[] array = toolObjects.toArray();
        return MethodToolCallbackProvider.builder()
                .toolObjects(array)

                .build();
    }
}

package com.wwj.code.mcp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;

/**
 * MCP服务器配置类
 * 自动扫描和注册所有MCP相关组件
 * 
 * @author wwj
 * @since 1.0.0
 */
@Configuration
@ComponentScan(basePackages = {
    "com.wwj.code.mcp.**" // 扫描mcp模块的所有包
})
public class McpConfig {

    /**
     * MCP组件包路径说明
     * 
     * 自动扫描以下组件：
     * 
     * Resource Providers (com.wwj.code.mcp.server.resource.*):
     * - user.UserProfileResourceProvider: 用户资源管理
     * - 其他资源提供者
     * 
     * Prompt Providers (com.wwj.code.mcp.server.prompt.*):
     * - common.PromptProvider: 通用提示词提供者
     * - 其他提示词提供者
     * 
     * Completion Providers (com.wwj.code.mcp.server.completion.*):
     * - common.CompletionProvider: 通用自动完成提供者
     * - 其他自动完成提供者
     * 
     * Service Components (com.wwj.code.mcp.service.*):
     * - tool.McpToolService: 工具服务接口
     * - tool.McpToolServiceImpi: 工具服务实现
     * - filter.McpFilter: 过滤器服务
     * 
     * Config Components (com.wwj.code.mcp.config.*):
     * - server.CustomMcpServerConfig: MCP服务器配置
     * - 其他配置类
     */
}

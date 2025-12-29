/*
 * Copyright 2024 - 2024 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.wwj.code.mcp.client;

import java.util.Map;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.spec.McpClientTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.CompleteRequest;
import io.modelcontextprotocol.spec.McpSchema.CompleteResult;
import io.modelcontextprotocol.spec.McpSchema.GetPromptRequest;
import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.ListToolsResult;
import io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest;
import io.modelcontextprotocol.spec.McpSchema.ReadResourceResult;
import io.modelcontextprotocol.spec.McpSchema.ResourceReference;
import io.modelcontextprotocol.spec.McpSchema.PromptReference;

/**
 * MCP示例客户端
 * 演示如何与MCP服务器进行交互
 * 
 * @author wwj
 * @since 1.0.0
 */
public class SampleClient {

    private final McpClientTransport transport;

    public SampleClient(McpClientTransport transport) {
        this.transport = transport;
    }

    /**
     * 运行客户端示例
     */
    public void run() {
        var client = McpClient.sync(this.transport)
                .loggingConsumer(message -> {
                    System.out.println(">> 客户端日志: " + message);
                })
                .build();

        client.initialize();

        client.ping();

        // 列出并演示工具
        ListToolsResult toolsList = client.listTools();
        System.out.println("可用工具 = " + toolsList);
        toolsList.tools().stream().forEach(tool -> {
            System.out.println("工具: " + tool.name() + ", 描述: " + tool.description() + ", 模式: "
                    + tool.inputSchema());
        });

        // 调用天气工具
        CallToolResult weatherForcastResult = client.callTool(new CallToolRequest("getWeatherForecastByLocation",
                Map.of("latitude", "47.6062", "longitude", "-122.3321")));
        System.out.println("天气预报: " + weatherForcastResult);

        // 资源访问
        ReadResourceResult resource = client.readResource(new ReadResourceRequest("user-status://alice"));
        System.out.println("资源 = " + resource);

        // 提示词
        GetPromptResult prompt = client.getPrompt(
                new GetPromptRequest("personalized-message", Map.of("name", "Alice", "age", "14", "interests", "AI")));
        System.out.println("提示词 = " + prompt);

        // 自动完成
        CompleteResult completion = client.completeCompletion(new CompleteRequest(new ResourceReference("user-status://{username}"),
                new CompleteRequest.CompleteArgument("username", "a")));
        System.out.println("自动完成 = " + completion);

        CompleteResult completion2 = client.completeCompletion(new CompleteRequest(new PromptReference("personalized-message"),
                new CompleteRequest.CompleteArgument("name", "a")));
        System.out.println("自动完成2 = " + completion2);

        client.closeGracefully();
    }
}

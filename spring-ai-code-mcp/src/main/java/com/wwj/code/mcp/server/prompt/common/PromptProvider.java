//package com.wwj.code.mcp.server.prompt.common;
//
//import io.modelcontextprotocol.server.McpSyncServerExchange;
//import io.modelcontextprotocol.spec.McpSchema;
//import org.springaicommunity.mcp.annotation.McpArg;
//import org.springaicommunity.mcp.annotation.McpPrompt;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Map;
//
///**
// * 提示词提供者
// * 提供各种MCP提示词模板和功能
// *
// * @author wwj
// * @since 1.0.0
// */
//@Service
//public class PromptProvider {
//
//    /**
//     * 简单问候提示词
//     * @param name 要问候的名称
//     * @return 问候消息
//     */
//    @McpPrompt(name = "greeting", description = "一个简单的问候提示词")
//    public McpSchema.GetPromptResult greetingPrompt(
//            @McpArg(name = "name", description = "要问候的名称", required = true) String name) {
//        return new McpSchema.GetPromptResult("问候", List.of(new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT,
//                new McpSchema.TextContent("你好, " + name + "! 欢迎来到MCP系统."))));
//    }
//
//    /**
//     * 生成个性化消息的复杂提示词
//     * @param exchange 服务器交换对象
//     * @param name 用户名称
//     * @param age 用户年龄
//     * @param interests 用户兴趣
//     * @return 个性化消息
//     */
//    @McpPrompt(name = "personalized-message", description = "基于用户信息生成个性化消息")
//    public McpSchema.GetPromptResult personalizedMessage(McpSyncServerExchange exchange,
//            @McpArg(name = "name", description = "用户名称", required = true) String name,
//            @McpArg(name = "age", description = "用户年龄", required = false) Integer age,
//            @McpArg(name = "interests", description = "用户兴趣", required = false) String interests) {
//
//        exchange.loggingNotification(McpSchema.LoggingMessageNotification.builder()
//                .level(McpSchema.LoggingLevel.INFO)
//                .data("personalized-message event").build());
//
//        StringBuilder message = new StringBuilder();
//        message.append("你好, ").append(name).append("!\n\n");
//
//        if (age != null) {
//            message.append("在").append(age).append("岁的年纪，你");
//            if (age < 30) {
//                message.append("还有很长的路要走。\n\n");
//            } else if (age < 60) {
//                message.append("已经积累了宝贵的人生经验。\n\n");
//            } else {
//                message.append("积累了可以与他人分享的智慧。\n\n");
//            }
//        }
//
//        if (interests != null && !interests.isEmpty()) {
//            message.append("你对").append(interests).append("的兴趣显示了你的好奇心和学习热情。\n\n");
//        }
//
//        message.append("我在这里协助你解答关于模型上下文协议的任何问题。");
//
//        return new McpSchema.GetPromptResult("个性化消息",
//                List.of(new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT, new McpSchema.TextContent(message.toString()))));
//    }
//
//    /**
//     * 返回对话开始的消息列表
//     * @param request 提示词请求
//     * @return 消息列表
//     */
//    @McpPrompt(name = "conversation-starter", description = "提供与系统的对话开始")
//    public List<McpSchema.PromptMessage> conversationStarter(McpSchema.GetPromptRequest request) {
//        return List.of(
//                new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT,
//                        new McpSchema.TextContent("你好！我是MCP助手。今天我能为你做些什么？")),
//                new McpSchema.PromptMessage(McpSchema.Role.USER,
//                        new McpSchema.TextContent("我想了解更多关于模型上下文协议的信息。")),
//                new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT, new McpSchema.TextContent(
//                        "很好的选择！模型上下文协议（MCP）是服务器与语言模型通信的标准化方式。"
//                                + "它提供了结构化方法来交换信息、发出请求和处理响应。"
//                                + "你想先探索哪个具体方面？")));
//    }
//
//    /**
//     * 接受参数映射的提示词
//     * @param arguments 参数映射
//     * @return 提示词结果
//     */
//    @McpPrompt(name = "map-arguments", description = "演示使用映射作为参数")
//    public McpSchema.GetPromptResult mapArguments(Map<String, Object> arguments) {
//        StringBuilder message = new StringBuilder("我收到了以下参数：\n\n");
//
//        if (arguments != null && !arguments.isEmpty()) {
//            for (Map.Entry<String, Object> entry : arguments.entrySet()) {
//                message.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
//            }
//        } else {
//            message.append("没有提供任何参数。");
//        }
//
//        return new McpSchema.GetPromptResult("映射参数演示",
//                List.of(new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT, new McpSchema.TextContent(message.toString()))));
//    }
//
//    /**
//     * 返回单个PromptMessage的提示词
//     * @param name 用户名称
//     * @return 单个PromptMessage
//     */
//    @McpPrompt(name = "single-message", description = "演示返回单个PromptMessage")
//    public McpSchema.PromptMessage singleMessagePrompt(
//            @McpArg(name = "name", description = "用户名称", required = true) String name) {
//        return new McpSchema.PromptMessage(McpSchema.Role.ASSISTANT,
//                new McpSchema.TextContent("你好, " + name + "! 这是一个单消息响应。"));
//    }
//
//    /**
//     * 返回字符串列表的提示词
//     * @param topic 要提供信息的主题
//     * @return 包含主题信息的字符串列表
//     */
//    @McpPrompt(name = "string-list", description = "演示返回字符串列表")
//    public List<String> stringListPrompt(@McpArg(name = "topic", description = "要提供信息的主题", required = true) String topic) {
//        if ("MCP".equalsIgnoreCase(topic)) {
//            return List.of(
//                    "模型上下文协议（MCP）是服务器与语言模型通信的标准化方式。",
//                    "它提供了结构化方法来交换信息、发出请求和处理响应。",
//                    "MCP允许服务器以一致的方式向客户端公开资源、工具和提示词。");
//        } else {
//            return List.of("我没有关于" + topic + "的具体信息。",
//                    "请尝试不同的主题或提出更具体的问题。");
//        }
//    }
//}

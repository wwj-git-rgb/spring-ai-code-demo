package com.wwj.code.mcp.service;

import com.wwj.code.model.mcp.dto.McpToolRequest;
import com.wwj.code.model.mcp.dto.McpToolResponse;
import com.wwj.code.model.mcp.vo.McpToolInfoVO;
import io.modelcontextprotocol.client.McpSyncClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MCP服务类
 * 封装MCP客户端调用逻辑，提供工具获取和调用功能
 * 遵循DAS-REST-API开发规则，使用强类型设计
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class McpService {
    
    private final List<McpSyncClient> mcpSyncClients;
    
    /**
     * 获取所有可用的MCP工具
     * 
     * @return 工具信息列表
     */
    public List<McpToolInfoVO> getAvailableTools() {
        log.info("开始获取可用的MCP工具列表");
        
        try {
            return mcpSyncClients.stream()
                    .flatMap(client -> {
                        try {
                            return client.listTools().tools().stream()
                                    .map(tool -> McpToolInfoVO.builder()
                                            .toolName(tool.name())
                                            .description(tool.description())
                                            .toolType(determineToolType(tool.name()))
                                            .version("1.0.0")
                                            .enabled(true)
                                            .capabilities(List.of("execute", "query"))
                                            .createTime(System.currentTimeMillis())
                                            .updateTime(System.currentTimeMillis())
                                            .build());
                        } catch (Exception e) {
                            log.warn("获取客户端工具列表失败: {}", e.getMessage());
                            return List.<McpToolInfoVO>of().stream();
                        }
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取MCP工具列表失败", e);
            throw new RuntimeException("获取MCP工具列表失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 执行MCP工具调用
     * 
     * @param request 工具调用请求
     * @return 工具调用响应
     */
    public McpToolResponse executeTool(McpToolRequest request) {
        log.info("开始执行MCP工具调用: {}", request.getToolName());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 模拟工具调用执行
            String result = simulateToolExecution(request);
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            return McpToolResponse.builder()
                    .success(true)
                    .message("工具调用执行成功")
                    .responseTime(System.currentTimeMillis())
                    .executionTime(executionTime)
                    .result(McpToolResponse.ToolResult.builder()
                            .resultType("tool_execution")
                            .data(result)
                            .format("text")
                            .size((long) result.length())
                            .build())
                    .build();
                    
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("执行MCP工具调用失败: {}", e.getMessage(), e);
            
            return McpToolResponse.builder()
                    .success(false)
                    .message("工具调用执行失败: " + e.getMessage())
                    .responseTime(System.currentTimeMillis())
                    .executionTime(executionTime)
                    .result(McpToolResponse.ToolResult.builder()
                            .resultType("error")
                            .data(e.getMessage())
                            .format("text")
                            .size(0L)
                            .build())
                    .build();
        }
    }
    
    /**
     * 获取特定工具的信息
     * 
     * @param toolName 工具名称
     * @return 工具信息
     */
    public McpToolInfoVO getToolInfo(String toolName) {
        log.info("获取工具信息: {}", toolName);
        
        try {
            return mcpSyncClients.stream()
                    .flatMap(client -> {
                        try {
                            return client.listTools().tools().stream()
                                    .filter(tool -> tool.name().equals(toolName))
                                    .map(tool -> McpToolInfoVO.builder()
                                            .toolName(tool.name())
                                            .description(tool.description())
                                            .toolType(determineToolType(tool.name()))
                                            .version("1.0.0")
                                            .enabled(true)
                                            .capabilities(List.of("execute", "query"))
                                            .createTime(System.currentTimeMillis())
                                            .updateTime(System.currentTimeMillis())
                                            .build());
                        } catch (Exception e) {
                            log.warn("获取客户端工具信息失败: {}", e.getMessage());
                            return List.<McpToolInfoVO>of().stream();
                        }
                    })
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("未找到工具: " + toolName));
                    
        } catch (Exception e) {
            log.error("获取工具信息失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取工具信息失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 检查工具是否可用
     * 
     * @param toolName 工具名称
     * @return 是否可用
     */
    public boolean isToolAvailable(String toolName) {
        log.debug("检查工具是否可用: {}", toolName);
        
        try {
            return mcpSyncClients.stream()
                    .anyMatch(client -> {
                        try {
                            return client.listTools().tools().stream()
                                    .anyMatch(tool -> tool.name().equals(toolName));
                        } catch (Exception e) {
                            log.warn("检查工具可用性失败: {}", e.getMessage());
                            return false;
                        }
                    });
        } catch (Exception e) {
            log.error("检查工具可用性失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 模拟工具执行
     * 
     * @param request 工具调用请求
     * @return 执行结果
     */
    private String simulateToolExecution(McpToolRequest request) {
        String toolName = request.getToolName();
        
        switch (toolName) {
            case "greet":
                return simulateGreetTool(request);
            case "calculate":
                return simulateCalculateTool(request);
            case "system_info":
                return simulateSystemInfoTool(request);
            case "encrypt":
                return simulateEncryptTool(request);
            case "file_operation":
                return simulateFileOperationTool(request);
            default:
                return "工具 " + toolName + " 执行完成";
        }
    }
    
    /**
     * 模拟问候工具执行
     */
    private String simulateGreetTool(McpToolRequest request) {
        String userName = "用户";
        if (request.getParameters() != null && 
            request.getParameters().getGreetParams() != null) {
            userName = request.getParameters().getGreetParams().getUserName();
        }
        return "你好，" + userName + "！欢迎使用MCP工具系统。";
    }
    
    /**
     * 模拟计算工具执行
     */
    private String simulateCalculateTool(McpToolRequest request) {
        if (request.getParameters() == null || 
            request.getParameters().getCalculateParams() == null) {
            return "计算工具执行完成，但缺少参数";
        }
        
        var params = request.getParameters().getCalculateParams();
        Double first = params.getFirstOperand();
        Double second = params.getSecondOperand();
        String operation = params.getOperationType();
        
        if (first == null || second == null || operation == null) {
            return "计算工具执行完成，但参数不完整";
        }
        
        double result = 0;
        switch (operation.toLowerCase()) {
            case "add":
                result = first + second;
                break;
            case "subtract":
                result = first - second;
                break;
            case "multiply":
                result = first * second;
                break;
            case "divide":
                result = second != 0 ? first / second : Double.NaN;
                break;
            default:
                return "不支持的操作类型: " + operation;
        }
        
        return String.format("%.2f %s %.2f = %.2f", first, operation, second, result);
    }
    
    /**
     * 模拟系统信息工具执行
     */
    private String simulateSystemInfoTool(McpToolRequest request) {
        String infoType = "general";
        boolean detailed = false;
        
        if (request.getParameters() != null && 
            request.getParameters().getSystemParams() != null) {
            var params = request.getParameters().getSystemParams();
            infoType = params.getInfoType() != null ? params.getInfoType() : "general";
            detailed = params.getDetailed() != null ? params.getDetailed() : false;
        }
        
        StringBuilder result = new StringBuilder();
        result.append("系统信息 (").append(infoType).append("):\n");
        result.append("- 操作系统: ").append(System.getProperty("os.name")).append("\n");
        result.append("- Java版本: ").append(System.getProperty("java.version")).append("\n");
        result.append("- 当前时间: ").append(System.currentTimeMillis()).append("\n");
        
        if (detailed) {
            result.append("- 可用处理器: ").append(Runtime.getRuntime().availableProcessors()).append("\n");
            result.append("- 总内存: ").append(Runtime.getRuntime().totalMemory() / 1024 / 1024).append(" MB\n");
            result.append("- 空闲内存: ").append(Runtime.getRuntime().freeMemory() / 1024 / 1024).append(" MB\n");
        }
        
        return result.toString();
    }
    
    /**
     * 模拟加密工具执行
     */
    private String simulateEncryptTool(McpToolRequest request) {
        if (request.getParameters() == null || 
            request.getParameters().getEncryptParams() == null) {
            return "加密工具执行完成，但缺少参数";
        }
        
        var params = request.getParameters().getEncryptParams();
        String data = params.getData();
        String mode = params.getMode();
        
        if (data == null) {
            return "加密工具执行完成，但缺少要加密的数据";
        }
        
        // 简单的Base64编码模拟
        String encoded = java.util.Base64.getEncoder().encodeToString(data.getBytes());
        return "加密模式: " + (mode != null ? mode : "default") + 
               "\n原始数据: " + data + 
               "\n加密结果: " + encoded;
    }
    
    /**
     * 模拟文件操作工具执行
     */
    private String simulateFileOperationTool(McpToolRequest request) {
        if (request.getParameters() == null || 
            request.getParameters().getFileParams() == null) {
            return "文件操作工具执行完成，但缺少参数";
        }
        
        var params = request.getParameters().getFileParams();
        String filePath = params.getFilePath();
        String operation = params.getOperationType();
        
        if (filePath == null || operation == null) {
            return "文件操作工具执行完成，但参数不完整";
        }
        
        return "文件操作: " + operation + 
               "\n文件路径: " + filePath + 
               "\n操作结果: 模拟执行成功";
    }
    
    /**
     * 根据工具名称确定工具类型
     * 
     * @param toolName 工具名称
     * @return 工具类型
     */
    private String determineToolType(String toolName) {
        if (toolName.contains("greet")) {
            return "greet";
        } else if (toolName.contains("calculate") || toolName.contains("math")) {
            return "calculate";
        } else if (toolName.contains("encrypt") || toolName.contains("crypto")) {
            return "encrypt";
        } else if (toolName.contains("file") || toolName.contains("fs")) {
            return "file_operation";
        } else if (toolName.contains("system") || toolName.contains("sys")) {
            return "system_info";
        } else if (toolName.contains("weather")) {
            return "weather";
        } else if (toolName.contains("network") || toolName.contains("net")) {
            return "network";
        } else if (toolName.contains("database") || toolName.contains("db")) {
            return "database";
        } else if (toolName.contains("security") || toolName.contains("sec")) {
            return "security";
        } else if (toolName.contains("monitor") || toolName.contains("alert")) {
            return "monitoring";
        } else {
            return "unknown";
        }
    }
}
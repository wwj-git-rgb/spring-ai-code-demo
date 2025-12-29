package com.wwj.code.mcp.service.tool;

import com.wwj.code.common.mcp.service.McpToolService;
import com.wwj.code.common.strategy.TimeStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.wwj.code.common.annotation.LogOperation;
import com.wwj.code.common.annotation.MonitorPerformance;

/**
 * MCP工具服务实现类 - 重构版本
 * 使用强类型接口，遵循DAS-REST-API开发规则
 * 提供丰富的工具集，支持文件操作、系统监控、加密解密等
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Service
public class McpToolServiceImpi implements McpToolService {

    @Autowired
    private TimeStrategy timeStrategy;

    /**
     * 获取当前系统时间信息
     * 
     * @return 包含当前时间信息的系统信息结果
     */
    @Tool(name = "getCurrentTime", description = "获取当前时间信息")
    @LogOperation(value = "获取当前时间")
    @MonitorPerformance
    public String getCurrentTime() {
        try {
            log.info("开始获取当前系统时间信息");
            
            // 获取当前格式化时间
            String currentTime = timeStrategy.getCurrentTimeFormatted();

            
            log.info("成功获取当前时间: {}", currentTime);
            return currentTime;
            
        } catch (Exception e) {
            log.error("获取当前时间失败", e);
            throw new RuntimeException("获取当前时间失败: " + e.getMessage(), e);
        }
    }

}
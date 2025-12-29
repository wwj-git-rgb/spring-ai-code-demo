package com.wwj.code.start;


import com.wwj.code.common.utils.ApplicationPreparedListener;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

/**
 * Spring AI Code 主应用类
 * 采用分层配置架构，主应用类只负责扫描各模块的配置类
 * 具体的组件扫描由各模块的配置类负责
 * 
 * 配置优化说明：
 * 1. ServletComponentScan: 精确扫描包含Servlet组件的包，提升启动性能
 *    - 当前只有1个@WebFilter组件: McpFilter
 *    - 扫描范围: com.wwj.code.mcp.service.filter
 * 2. ComponentScan: 精确扫描各模块的配置类，避免过度扫描
 *    - 只扫描配置类包，具体业务组件由各配置类负责扫描
 *    - 启动性能优化：从"com.wwj.**.**.**"改为精确包路径
 *    - 避免扫描空模块，提升启动速度
 * 
 * @author wwj
 * @since 1.0.0
 */

@SpringBootApplication
@ServletComponentScan(basePackages = {"com.wwj.code.mcp.service.filter"})
@ComponentScan(basePackages = {
    "com.wwj.code.common.config",      // 通用配置类
    "com.wwj.code.mcp.config",         // MCP配置类
    "com.wwj.code.ailpha.config",      // AiLPHA配置类
    "com.wwj.code.start.config"        // 启动模块配置类
})
@EnableCaching
public class SpringAiCodeApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(SpringAiCodeApplication.class);
        application.addListeners(new ApplicationPreparedListener());
        application.run(args);
    }

}

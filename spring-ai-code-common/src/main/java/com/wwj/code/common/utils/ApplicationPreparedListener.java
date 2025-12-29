package com.wwj.code.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;

/**
 * 应用准备阶段监听器
 *
 * 该监听器在Spring Boot应用准备完成但尚未刷新前触发，
 * 用于注入全局的ApplicationContext到SpringUtil，
 * 以便非Spring管理的工具类能够便捷访问容器资源。
 *
 * 建议在启动模块进行组件扫描，确保该监听器被注册。
 *
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
public class ApplicationPreparedListener implements ApplicationListener<ApplicationPreparedEvent> {

    @Override
    public void onApplicationEvent(ApplicationPreparedEvent event) {
        ApplicationContext context = event.getApplicationContext();
        if (context == null) {
            log.warn("ApplicationPreparedEvent收到空的ApplicationContext，跳过注入");
            return;
        }
        SpringUtil.setContext(context);
        log.info("ApplicationContext已注入SpringUtil，activeProfiles={}", (Object) context.getEnvironment().getActiveProfiles());
    }
}

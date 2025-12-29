package com.wwj.code.common.utils;

import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

import java.util.Arrays;

/**
 * Spring工具类
 * 提供对Spring ApplicationContext的全局访问能力，
 * 支持获取Bean、读取配置属性以及查询当前运行环境信息。
 * 通过监听器在应用准备阶段注入上下文，保证全局可用。
 *
 * 注意：本类仅作为便捷访问入口，优先推荐通过依赖注入获取Bean。
 *
 * @author wwj
 * @since 1.0.0
 */
public class SpringUtil {

    /**
     * 全局ApplicationContext引用，应用启动早期由监听器注入。
     */
    private static volatile ApplicationContext applicationContext = null;

    /**
     * 私有构造函数，禁止实例化
     */
    private SpringUtil() {
        throw new UnsupportedOperationException("工具类不能实例化");
    }

    /**
     * 注入全局ApplicationContext（仅允许首次设置）。
     *
     * @param context Spring应用上下文
     */
    public static synchronized void setContext(ApplicationContext context) {
        if (SpringUtil.applicationContext == null && context != null) {
            SpringUtil.applicationContext = context;
        }
    }

    /**
     * 获取全局ApplicationContext
     *
     * @return ApplicationContext
     * @throws IllegalStateException 当上下文尚未初始化时抛出
     */
    public static ApplicationContext getApplicationContext() {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext尚未初始化，请确保ApplicationPreparedListener已生效");
        }
        return applicationContext;
    }

    /**
     * 根据类型获取Bean
     *
     * @param clazz Bean类型
     * @param <T>   Bean泛型
     * @return Bean实例
     */
    public static <T> T getBean(Class<T> clazz) {
        return getApplicationContext().getBean(clazz);
    }

    /**
     * 根据名称获取Bean
     *
     * @param name Bean名称
     * @return Bean实例
     */
    public static Object getBean(String name) {
        return getApplicationContext().getBean(name);
    }

    /**
     * 读取配置属性
     *
     * @param key 配置键
     * @return 属性值，若不存在则返回null
     */
    public static String getProperty(String key) {
        Environment env = getApplicationContext().getEnvironment();
        return env.getProperty(key);
    }

    /**
     * 读取配置属性（带默认值）
     *
     * @param key          配置键
     * @param defaultValue 默认值
     * @return 属性值，若不存在则返回默认值
     */
    public static String getProperty(String key, String defaultValue) {
        Environment env = getApplicationContext().getEnvironment();
        return env.getProperty(key, defaultValue);
    }

    /**
     * 获取当前激活的Profiles
     *
     * @return 激活的Profile数组
     */
    public static String[] getActiveProfiles() {
        return getApplicationContext().getEnvironment().getActiveProfiles();
    }

    /**
     * 检查指定Profile是否激活
     *
     * @param profile profile名称
     * @return true表示已激活
     */
    public static boolean isProfileActive(String profile) {
        return Arrays.asList(getActiveProfiles()).contains(profile);
    }
}

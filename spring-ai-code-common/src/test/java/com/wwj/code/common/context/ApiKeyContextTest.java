package com.wwj.code.common.context;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ApiKeyContext测试类
 * 
 * @author wwj
 * @since 1.0.0
 */
public class ApiKeyContextTest {
    
    @BeforeEach
    void setUp() {
        // 每个测试前清理上下文
        ApiKeyContext.clearCurrentApiKey();
    }
    
    @AfterEach
    void tearDown() {
        // 每个测试后清理上下文
        ApiKeyContext.clearCurrentApiKey();
    }
    
    @Test
    void testSetAndGetApiKey() {
        // 测试设置和获取API Key
        String testApiKey = "test-api-key-12345";
        ApiKeyContext.setCurrentApiKey(testApiKey);
        
        String retrievedApiKey = ApiKeyContext.getCurrentApiKey();
        assertEquals(testApiKey, retrievedApiKey);
    }
    
    @Test
    void testSetEmptyApiKey() {
        // 测试设置空API Key
        ApiKeyContext.setCurrentApiKey("");
        assertNull(ApiKeyContext.getCurrentApiKey());
        
        ApiKeyContext.setCurrentApiKey("   ");
        assertNull(ApiKeyContext.getCurrentApiKey());
    }
    
    @Test
    void testSetNullApiKey() {
        // 测试设置null API Key
        ApiKeyContext.setCurrentApiKey(null);
        assertNull(ApiKeyContext.getCurrentApiKey());
    }
    
    @Test
    void testClearApiKey() {
        // 测试清理API Key
        String testApiKey = "test-api-key-12345";
        ApiKeyContext.setCurrentApiKey(testApiKey);
        assertEquals(testApiKey, ApiKeyContext.getCurrentApiKey());
        
        ApiKeyContext.clearCurrentApiKey();
        assertNull(ApiKeyContext.getCurrentApiKey());
    }
    
    @Test
    void testHasApiKey() {
        // 测试hasApiKey方法
        assertFalse(ApiKeyContext.hasApiKey());
        
        ApiKeyContext.setCurrentApiKey("test-api-key-12345");
        assertTrue(ApiKeyContext.hasApiKey());
        
        ApiKeyContext.clearCurrentApiKey();
        assertFalse(ApiKeyContext.hasApiKey());
    }
    
    @Test
    void testThreadIsolation() throws InterruptedException {
        // 测试线程隔离
        String mainThreadApiKey = "main-thread-api-key";
        ApiKeyContext.setCurrentApiKey(mainThreadApiKey);
        
        // 在另一个线程中设置不同的API Key
        String[] threadApiKey = new String[1];
        Thread thread = new Thread(() -> {
            threadApiKey[0] = "thread-api-key";
            ApiKeyContext.setCurrentApiKey(threadApiKey[0]);
        });
        
        thread.start();
        thread.join();
        
        // 主线程的API Key应该保持不变
        assertEquals(mainThreadApiKey, ApiKeyContext.getCurrentApiKey());
    }
    
    @Test
    void testTrimApiKey() {
        // 测试API Key自动去除空格
        String testApiKey = "  test-api-key-12345  ";
        ApiKeyContext.setCurrentApiKey(testApiKey);
        
        String retrievedApiKey = ApiKeyContext.getCurrentApiKey();
        assertEquals("test-api-key-12345", retrievedApiKey);
    }
}

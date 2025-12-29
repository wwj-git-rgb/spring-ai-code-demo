package com.wwj.code.common.utils;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import java.util.Base64;

/**
 * AES加密工具类
 * 提供AES加密和解密功能
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
public class AESUtil {
    
    /**
     * 私有构造函数，防止工具类实例化
     */
    private AESUtil() {
        throw new UnsupportedOperationException("工具类不能实例化");
    }
    
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String CID_ALGORITHM = "AES/ECB/NoPadding";
    
    // 从环境变量或配置文件中读取密钥，避免硬编码
    private static final String DEFAULT_KEY = System.getenv().getOrDefault("MCP_AES_KEY", "0123456789abcdef0123456789abcdef");
    private static final String DEFAULT_IV = System.getenv().getOrDefault("MCP_AES_IV", "abcdef0123456789");
    private static final String CID_SECRET_KEY = System.getenv().getOrDefault("MCP_CID_SECRET_KEY", "CP7(qjBT1OyD1%)H");
    
    /**
     * 验证AES密钥长度
     * 
     * @param key 密钥
     * @throws IllegalArgumentException 密钥长度不正确时抛出
     */
    private static void validateKey(String key) {
        if (key == null || key.length() != 32) {
            throw new IllegalArgumentException("AES密钥长度必须为32位");
        }
    }
    
    /**
     * 验证IV长度
     * 
     * @param iv 初始化向量
     * @throws IllegalArgumentException IV长度不正确时抛出
     */
    private static void validateIv(String iv) {
        if (iv == null || iv.length() != 16) {
            throw new IllegalArgumentException("AES IV长度必须为16位");
        }
    }
    
    /**
     * 使用默认密钥加密
     */
    public static String encrypt(String data) throws Exception {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("加密数据不能为空");
        }
        
        try {
            validateKey(DEFAULT_KEY);
            validateIv(DEFAULT_IV);
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(DEFAULT_KEY.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(DEFAULT_IV.getBytes());
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("AES加密失败", e);
            throw new SecurityException("加密操作失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 使用默认密钥解密
     */
    public static String decrypt(String encryptedData) throws Exception {
        if (encryptedData == null || encryptedData.trim().isEmpty()) {
            throw new IllegalArgumentException("解密数据不能为空");
        }
        
        try {
            validateKey(DEFAULT_KEY);
            validateIv(DEFAULT_IV);
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(DEFAULT_KEY.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(DEFAULT_IV.getBytes());
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decoded = Base64.getDecoder().decode(encryptedData);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES解密失败", e);
            throw new SecurityException("解密操作失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 使用指定密钥加密
     */
    public static String encrypt(String data, String key) throws Exception {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("加密数据不能为空");
        }
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("加密密钥不能为空");
        }
        
        try {
            Cipher cipher = Cipher.getInstance(CID_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
            byte[] paddedData = zeroPadding(data.getBytes(StandardCharsets.UTF_8), cipher.getBlockSize());
            byte[] encrypted = cipher.doFinal(paddedData);
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("AES指定密钥加密失败", e);
            throw new SecurityException("指定密钥加密操作失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 使用指定密钥解密
     */
    public static String decrypt(String encryptedData, String key) throws Exception {
        if (encryptedData == null || encryptedData.trim().isEmpty()) {
            throw new IllegalArgumentException("解密数据不能为空");
        }
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("解密密钥不能为空");
        }
        
        try {
            Cipher cipher = Cipher.getInstance(CID_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
            byte[] decoded = Base64.getDecoder().decode(encryptedData);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(removeZeroPadding(decrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES指定密钥解密失败", e);
            throw new SecurityException("指定密钥解密操作失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 零填充
     */
    private static byte[] zeroPadding(byte[] data, int blockSize) {
        int paddingLength = blockSize - data.length % blockSize;
        byte[] paddedData = new byte[data.length + paddingLength];
        System.arraycopy(data, 0, paddedData, 0, data.length);
        return paddedData;
    }
    
    /**
     * 移除零填充
     */
    private static byte[] removeZeroPadding(byte[] data) {
        int length = data.length;
        while (length > 0 && data[length - 1] == 0) {
            length--;
        }
        byte[] result = new byte[length];
        System.arraycopy(data, 0, result, 0, length);
        return result;
    }
    
    // 测试方法已移除 - 生产代码中不应包含main方法
}


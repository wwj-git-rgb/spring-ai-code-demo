package com.wwj.code.ailpha.service.security;

import com.wwj.code.model.ailpha.dto.security.SecurityZoneCreateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 安全域服务测试类
 * 用于验证安全域创建功能的修复效果
 * 
 * @author wwj
 * @since 1.0.0
 */
public class SecurityZoneServiceTest {

    @Test
    @DisplayName("测试SecurityZoneCreateRequest的网段配置功能")
    public void testSecurityZoneCreateRequestNetworkSegments() {
        // 测试网段配置的创建和验证
        SecurityZoneCreateRequest request = new SecurityZoneCreateRequest();
        
        // 设置基本字段
        request.setName("研发部门安全域");
        request.setDescription("为研发部门创建的安全域");
        request.setDhcpDynamicNetwork(false);
        request.setIconPath("/icons/dev-zone.png");
        request.setOrganizationId("8f49a6ad-1663-483f-9cf3-fe04985daaee");
        request.setTag("研发-security");
        
        // 创建网段配置
        java.util.List<SecurityZoneCreateRequest.NetworkSegment> networkSegments = new java.util.ArrayList<>();
        SecurityZoneCreateRequest.NetworkSegment segment = new SecurityZoneCreateRequest.NetworkSegment();
        segment.setContent("192.168.1.0/24");
        segment.setNetworkType("IP");
        segment.setDescription("研发部门安全域网段");
        networkSegments.add(segment);
        
        request.setNetworkSegments(networkSegments);
        
        // 验证网段配置
        assertTrue(request.hasValidNetworkSegments(), "网段配置应该有效");
        assertTrue(request.isValid(), "请求应该通过验证");
        
        // 验证网段内容
        SecurityZoneCreateRequest.NetworkSegment firstSegment = request.getNetworkSegments().get(0);
        assertEquals("192.168.1.0/24", firstSegment.getContent(), "网段内容应该正确");
        assertEquals("IP", firstSegment.getNetworkType(), "网段类型应该正确");
        assertEquals("研发部门安全域网段", firstSegment.getDescription(), "网段描述应该正确");
    }
    
    @Test
    @DisplayName("测试空网段配置的验证")
    public void testEmptyNetworkSegmentsValidation() {
        SecurityZoneCreateRequest request = new SecurityZoneCreateRequest();
        
        // 设置基本字段
        request.setName("测试安全域");
        request.setDhcpDynamicNetwork(false);
        request.setIconPath("/icons/test.png");
        request.setOrganizationId("test-org-id");
        
        // 不设置网段配置
        request.setNetworkSegments(null);
        
        // 验证空网段配置
        assertFalse(request.hasValidNetworkSegments(), "空网段配置应该无效");
        assertFalse(request.isValid(), "缺少网段配置的请求应该无效");
    }
    
    @Test
    @DisplayName("测试网段内容为空的验证")
    public void testEmptyNetworkSegmentContent() {
        SecurityZoneCreateRequest request = new SecurityZoneCreateRequest();
        
        // 设置基本字段
        request.setName("测试安全域");
        request.setDhcpDynamicNetwork(false);
        request.setIconPath("/icons/test.png");
        request.setOrganizationId("test-org-id");
        
        // 创建无效的网段配置（内容为空）
        java.util.List<SecurityZoneCreateRequest.NetworkSegment> networkSegments = new java.util.ArrayList<>();
        SecurityZoneCreateRequest.NetworkSegment segment = new SecurityZoneCreateRequest.NetworkSegment();
        segment.setContent(""); // 空内容
        segment.setNetworkType("IP");
        networkSegments.add(segment);
        
        request.setNetworkSegments(networkSegments);
        
        // 验证无效网段配置
        assertFalse(request.hasValidNetworkSegments(), "内容为空的网段配置应该无效");
    }
    
    @Test
    @DisplayName("测试网段类型为空的验证")
    public void testEmptyNetworkSegmentType() {
        SecurityZoneCreateRequest request = new SecurityZoneCreateRequest();
        
        // 设置基本字段
        request.setName("测试安全域");
        request.setDhcpDynamicNetwork(false);
        request.setIconPath("/icons/test.png");
        request.setOrganizationId("test-org-id");
        
        // 创建无效的网段配置（类型为空）
        java.util.List<SecurityZoneCreateRequest.NetworkSegment> networkSegments = new java.util.ArrayList<>();
        SecurityZoneCreateRequest.NetworkSegment segment = new SecurityZoneCreateRequest.NetworkSegment();
        segment.setContent("192.168.1.0/24");
        segment.setNetworkType(""); // 空类型
        networkSegments.add(segment);
        
        request.setNetworkSegments(networkSegments);
        
        // 验证无效网段配置
        assertFalse(request.hasValidNetworkSegments(), "类型为空的网段配置应该无效");
    }
}

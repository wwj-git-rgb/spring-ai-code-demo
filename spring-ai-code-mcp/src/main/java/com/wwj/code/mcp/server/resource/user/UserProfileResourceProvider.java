///*
// * Copyright 2025 - 2025 the original author or authors.
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// * https://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// */
//package com.wwj.code.mcp.server.resource.user;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest;
//import io.modelcontextprotocol.spec.McpSchema.ReadResourceResult;
//import io.modelcontextprotocol.spec.McpSchema.ResourceContents;
//import io.modelcontextprotocol.spec.McpSchema.TextResourceContents;
//import org.springaicommunity.mcp.annotation.McpResource;
//
//import org.springframework.stereotype.Service;
//
///**
// * 用户配置文件资源提供者
// * 提供用户配置文件信息的资源访问功能
// *
// * @author wwj
// * @since 1.0.0
// */
//@Service
//public class UserProfileResourceProvider {
//
//    private final Map<String, Map<String, String>> userProfiles = new HashMap<>();
//
//    public UserProfileResourceProvider() {
//        // 初始化示例数据
//        Map<String, String> johnProfile = new HashMap<>();
//        johnProfile.put("name", "John Smith");
//        johnProfile.put("email", "john.smith@example.com");
//        johnProfile.put("age", "32");
//        johnProfile.put("location", "New York");
//
//        Map<String, String> janeProfile = new HashMap<>();
//        janeProfile.put("name", "Jane Doe");
//        janeProfile.put("email", "jane.doe@example.com");
//        janeProfile.put("age", "28");
//        janeProfile.put("location", "London");
//
//        Map<String, String> bobProfile = new HashMap<>();
//        bobProfile.put("name", "Bob Johnson");
//        bobProfile.put("email", "bob.johnson@example.com");
//        bobProfile.put("age", "45");
//        bobProfile.put("location", "Tokyo");
//
//        Map<String, String> aliceProfile = new HashMap<>();
//        aliceProfile.put("name", "Alice Brown");
//        aliceProfile.put("email", "alice.brown@example.com");
//        aliceProfile.put("age", "36");
//        aliceProfile.put("location", "Sydney");
//
//        userProfiles.put("john", johnProfile);
//        userProfiles.put("jane", janeProfile);
//        userProfiles.put("bob", bobProfile);
//        userProfiles.put("alice", aliceProfile);
//    }
//
//    /**
//     * 获取用户配置文件信息
//     *
//     * @param request 读取资源请求
//     * @param username 用户名
//     * @return 读取资源结果
//     */
//    @McpResource(uri = "user-profile://{username}", name = "用户配置文件", description = "提供特定用户的配置文件信息")
//    public ReadResourceResult getUserProfile(ReadResourceRequest request, String username) {
//        String profileInfo = formatProfileInfo(userProfiles.getOrDefault(username.toLowerCase(), new HashMap<>()));
//
//        return new ReadResourceResult(List.of(new TextResourceContents(request.uri(), "text/plain", profileInfo)));
//    }
//
//    /**
//     * 获取用户详细信息
//     *
//     * @param username 用户名
//     * @return 读取资源结果
//     */
//    @McpResource(uri = "user-profile://{username}", name = "用户详细信息", description = "使用URI变量提供特定用户的详细信息")
//    public ReadResourceResult getUserDetails(String username) {
//        String profileInfo = formatProfileInfo(userProfiles.getOrDefault(username.toLowerCase(), new HashMap<>()));
//
//        return new ReadResourceResult(
//                List.of(new TextResourceContents("user-profile://" + username, "text/plain", profileInfo)));
//    }
//
//    /**
//     * 获取用户特定属性
//     *
//     * @param username 用户名
//     * @param attribute 属性名
//     * @return 读取资源结果
//     */
//    @McpResource(uri = "user-attribute://{username}/{attribute}", name = "用户属性", description = "提供用户配置文件中的特定属性")
//    public ReadResourceResult getUserAttribute(String username, String attribute) {
//        Map<String, String> profile = userProfiles.getOrDefault(username.toLowerCase(), new HashMap<>());
//        String attributeValue = profile.getOrDefault(attribute, "属性未找到");
//
//        return new ReadResourceResult(
//                List.of(new TextResourceContents("user-attribute://" + username + "/" + attribute, "text/plain",
//                        username + "的" + attribute + ": " + attributeValue)));
//    }
//
//    /**
//     * 获取用户连接信息
//     *
//     * @param username 用户名
//     * @return 连接信息列表
//     */
//    @McpResource(uri = "user-connections://{username}", name = "用户连接", description = "提供特定用户的连接列表")
//    public List<String> getUserConnections(String username) {
//        // 基于用户名生成简单的连接列表
//        return List.of(username + "与Alice连接", username + "与Bob连接", username + "与Charlie连接");
//    }
//
//    /**
//     * 获取用户通知信息
//     *
//     * @param request 读取资源请求
//     * @param username 用户名
//     * @return 资源内容列表
//     */
//    @McpResource(uri = "user-notifications://{username}", name = "用户通知", description = "提供特定用户的通知信息")
//    public List<ResourceContents> getUserNotifications(ReadResourceRequest request, String username) {
//        // 基于用户名生成通知
//        String notifications = generateNotifications(username);
//
//        return List.of(new TextResourceContents(request.uri(), "text/plain", notifications));
//    }
//
//    /**
//     * 获取用户状态信息
//     *
//     * @param request 读取资源请求
//     * @param username 用户名
//     * @return 资源内容
//     */
//    @McpResource(uri = "user-status://{username}", name = "用户状态", description = "提供特定用户的当前状态")
//    public ResourceContents getUserStatus(ReadResourceRequest request, String username) {
//        // 基于用户名生成简单状态
//        String status = generateUserStatus(username);
//
//        return new TextResourceContents(request.uri(), "text/plain", status);
//    }
//
//    /**
//     * 获取用户位置信息
//     *
//     * @param username 用户名
//     * @return 位置信息
//     */
//    @McpResource(uri = "user-location://{username}", name = "用户位置", description = "提供特定用户的当前位置")
//    public String getUserLocation(String username) {
//        Map<String, String> profile = userProfiles.getOrDefault(username.toLowerCase(), new HashMap<>());
//
//        // 从配置文件数据中提取位置
//        return profile.getOrDefault("location", "位置不可用");
//    }
//
//    /**
//     * 获取用户头像信息
//     *
//     * @param request 读取资源请求
//     * @param username 用户名
//     * @return 头像数据
//     */
//    @McpResource(uri = "user-avatar://{username}", name = "用户头像", description = "提供特定用户的base64编码头像图像", mimeType = "image/png")
//    public String getUserAvatar(ReadResourceRequest request, String username) {
//        // 在实际实现中，这将是base64编码的图像
//        // 对于此示例，我们只返回占位符字符串
//        return "base64-encoded-avatar-image-for-" + username;
//    }
//
//    /**
//     * 格式化配置文件信息
//     *
//     * @param profile 配置文件映射
//     * @return 格式化的配置文件信息
//     */
//    private String formatProfileInfo(Map<String, String> profile) {
//        if (profile.isEmpty()) {
//            return "用户配置文件未找到";
//        }
//
//        StringBuilder sb = new StringBuilder();
//        for (Map.Entry<String, String> entry : profile.entrySet()) {
//            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
//        }
//        return sb.toString().trim();
//    }
//
//    /**
//     * 生成通知信息
//     *
//     * @param username 用户名
//     * @return 通知信息
//     */
//    private String generateNotifications(String username) {
//        // 生成通知的简单逻辑
//        return "您有3条新消息\n" + "2人查看了您的配置文件\n" + "您有1个新的连接请求";
//    }
//
//    /**
//     * 生成用户状态
//     *
//     * @param username 用户名
//     * @return 用户状态
//     */
//    private String generateUserStatus(String username) {
//        // 生成状态的简单逻辑
//        if (username.equals("john")) {
//            return "🟢 在线";
//        } else if (username.equals("jane")) {
//            return "🟠 离开";
//        } else if (username.equals("bob")) {
//            return "⚪ 离线";
//        } else if (username.equals("alice")) {
//            return "🔴 忙碌";
//        } else {
//            return "⚪ 离线";
//        }
//    }
//}

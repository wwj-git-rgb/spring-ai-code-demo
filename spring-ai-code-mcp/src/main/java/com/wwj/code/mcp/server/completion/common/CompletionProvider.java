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
//package com.wwj.code.mcp.server.completion.common;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import io.modelcontextprotocol.spec.McpSchema.CompleteRequest;
//import io.modelcontextprotocol.spec.McpSchema.CompleteResult;
//import io.modelcontextprotocol.spec.McpSchema.CompleteResult.CompleteCompletion;
//import org.springaicommunity.mcp.annotation.McpComplete;
//
//import org.springframework.stereotype.Service;
//
///**
// * 完成提供者
// * 提供自动完成功能，支持用户名和国家名称的智能提示
// *
// * @author wwj
// * @since 1.0.0
// */
//@Service
//public class CompletionProvider {
//
//    private final Map<String, List<String>> countryDatabase = new HashMap<>();
//
//    private final Map<String, List<String>> usernameDatabase = new HashMap<>();
//
//    public CompletionProvider() {
//        // 初始化用户名数据库
//        usernameDatabase.put("a", List.of("alex123", "admin", "alice_wonder", "andrew99"));
//        usernameDatabase.put("b", List.of("bob_builder", "blue_sky", "batman", "butterfly"));
//        usernameDatabase.put("c", List.of("charlie", "cool_cat", "coder42", "captain_marvel"));
//        usernameDatabase.put("d", List.of("david_dev", "dragon_slayer", "diamond_hand", "dancer"));
//        usernameDatabase.put("j", List.of("john_doe", "java_expert", "jazz_lover", "jupiter"));
//        usernameDatabase.put("m", List.of("martin123", "moon_walker", "master_chef", "music_fan"));
//        usernameDatabase.put("s", List.of("sarah", "super_coder", "star_gazer", "swift_dev"));
//        usernameDatabase.put("t", List.of("tech_guru", "traveler", "tiger", "tester101"));
//
//        // 初始化国家数据库
//        countryDatabase.put("a", List.of("Afghanistan", "Albania", "Algeria", "Argentina", "Australia", "Austria"));
//        countryDatabase.put("b", List.of("Bahamas", "Belgium", "Brazil", "Bulgaria"));
//        countryDatabase.put("c", List.of("Canada", "Chile", "China", "Colombia", "Croatia"));
//        countryDatabase.put("f", List.of("Finland", "France"));
//        countryDatabase.put("g", List.of("Germany", "Greece"));
//        countryDatabase.put("i", List.of("Iceland", "India", "Indonesia", "Ireland", "Italy"));
//        countryDatabase.put("j", List.of("Japan"));
//        countryDatabase.put("u", List.of("Uganda", "Ukraine", "United Kingdom", "United States"));
//    }
//
//    /**
//     * 用户状态提示中的用户名自动完成方法
//     *
//     * @param usernamePrefix 用户名前缀
//     * @return 匹配的用户名列表
//     */
//    @McpComplete(uri = "user-status://{username}")
//    public List<String> completeUsername(String usernamePrefix) {
//        String prefix = usernamePrefix.toLowerCase();
//        if (prefix.isEmpty()) {
//            return List.of("请输入用户名");
//        }
//
//        String firstLetter = prefix.substring(0, 1);
//        List<String> usernames = usernameDatabase.getOrDefault(firstLetter, List.of());
//
//        return usernames.stream().filter(username -> username.toLowerCase().startsWith(prefix)).toList();
//    }
//
//    /**
//     * 个性化消息提示中的名称自动完成
//     *
//     * @param name 名称前缀
//     * @return 匹配的用户名列表
//     */
//    @McpComplete(prompt = "personalized-message")
//    public List<String> completeName(String name) {
//        String prefix = name.toLowerCase();
//        if (prefix.isEmpty()) {
//            return List.of("请输入用户名");
//        }
//
//        String firstLetter = prefix.substring(0, 1);
//        List<String> usernames = usernameDatabase.getOrDefault(firstLetter, List.of());
//
//        return usernames.stream().filter(username -> username.toLowerCase().startsWith(prefix)).toList();
//    }
//
//    /**
//     * 旅行规划提示中的国家名称自动完成方法
//     *
//     * @param request 完成请求
//     * @return 完成结果
//     */
//    @McpComplete(prompt = "travel-planner")
//    public CompleteResult completeCountryName(CompleteRequest request) {
//        String prefix = request.argument().value().toLowerCase();
//        if (prefix.isEmpty()) {
//            return new CompleteResult(new CompleteCompletion(List.of("请输入国家名称"), 1, false));
//        }
//
//        String firstLetter = prefix.substring(0, 1);
//        List<String> countries = countryDatabase.getOrDefault(firstLetter, List.of());
//
//        List<String> matches = countries.stream()
//                .filter(country -> country.toLowerCase().startsWith(prefix))
//                .toList();
//
//        return new CompleteResult(new CompleteCompletion(matches, matches.size(), false));
//    }
//}

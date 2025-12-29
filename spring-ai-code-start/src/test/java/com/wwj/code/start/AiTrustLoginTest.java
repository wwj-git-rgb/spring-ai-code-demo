//package com.wwj.code.start;
//
//import cn.hutool.core.comparator.CompareUtil;
//import cn.hutool.core.util.StrUtil;
//import cn.hutool.crypto.Mode;
//import cn.hutool.crypto.Padding;
//import cn.hutool.crypto.asymmetric.KeyType;
//import cn.hutool.crypto.asymmetric.RSA;
//import cn.hutool.crypto.symmetric.SM4;
//import cn.hutool.http.HttpRequest;
//import cn.hutool.http.HttpResponse;
//import cn.hutool.json.JSONObject;
//import cn.hutool.json.JSONUtil;
//
//import java.nio.charset.StandardCharsets;
//import java.util.HashMap;
//import java.util.Map;
//
//public class AiTrustLoginTest {
//
//    public static void main(String[] args) {
//
//
//        String b = "212w@603200!@#y1";
//
//
//        SM4 sm4 = new SM4(Mode.ECB, Padding.PKCS5Padding, b.getBytes(StandardCharsets.UTF_8));
//        String encryptHex = sm4.encryptHex("123456");
//        System.out.println("encryptHex = " + encryptHex);
//
//        CompareUtil.compare()
//
//
//    }
//
//    /**
//     * 免密登录测试
//     */
//    public static void testLoginWithoutPwd() {
//        String account = "admin";
//        String pubKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCE5IhQNOzXsML42k90vAT5/an3L/OYbbDF0Ssvlh8kRjrzgwGxDhm40MuxbyY4GeuGenTu6kqTk0fWspkILQ3ti9vBbHqQO2SHu9ULM8saBR32ErbuphmOmQbiwaiHF158zj32guSU0P4XVQ7ieWwOfztB3VQ2mC8Ln/SJMjIjXwIDAQAB";
//
//        // 使用Hutool生成签名
//        String dataToSign = account + "," + System.currentTimeMillis();
//        RSA rsa = new RSA(null, pubKey); // 只需要公钥进行加密
//        String signature = rsa.encryptBase64(dataToSign, KeyType.PublicKey);
//
//
//
//        // 构建请求头
//        Map<String, String> headerMap = new HashMap<>();
//        headerMap.put("account", account);
//        headerMap.put("signature", signature);
//        headerMap.put("time", String.valueOf(System.currentTimeMillis()));
//
//        headerMap.put("uesAdmin", "当前登录的全链路账号");
//        headerMap.put("clientIp", "是用户登录的请求IP");
//
//        // 发送POST请求
//        String url = "https://x.x.x.x/iam/resource/loginWithoutPwd";
//        HttpResponse response = HttpRequest.post(url)
//                .addHeaders(headerMap)
//                .execute();
//
//        // 处理响应
//        String result = response.body();
//        System.out.println("登录响应: " + result);
//
//        // 解析token
//        if (StrUtil.isNotBlank(result)) {
//            JSONObject json = JSONUtil.parseObj(result);
//            if (json.getInt("code") == 0) {
//                String token = json.getJSONObject("content").getStr("token");
//                System.out.println("获取到的token: " + token);
//            } else {
//                System.err.println("登录失败: " + json.getStr("msg"));
//            }
//        }
//    }
//
//}
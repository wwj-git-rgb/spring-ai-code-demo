//package com.wwj.code.start.filter;
//
//import cn.hutool.crypto.Mode;
//import cn.hutool.crypto.Padding;
//import cn.hutool.crypto.symmetric.SM4;
//import org.bouncycastle.jce.provider.BouncyCastleProvider;
//import org.bouncycastle.util.encoders.Hex;
//
//import java.security.Provider;
//import java.security.Security;
//import javax.crypto.Cipher;
//import javax.crypto.spec.IvParameterSpec;
//import javax.crypto.spec.SecretKeySpec;
//
//public class BcDiagnostic {
//
//    static {
//        Security.addProvider(new BouncyCastleProvider());
//    }
//
//    public static void main(String[] args) {
//        System.out.println("=== BC Diagnostic ===");
//        for (Provider p : Security.getProviders()) {
//            System.out.printf("- %s v%s%n", p.getName(), p.getVersionStr());
//        }
//        try {
//            Cipher.getInstance("SM4/CBC/PKCS5Padding");
//            Cipher.getInstance("SM4/CBC/PKCS5Padding", "BC");
//            System.out.println("✅ SM4 cipher created successfully");
//
//            byte[] key = Hex.decode("adb03751cd5ced045ee5d5cf70047ec0");
//            IvParameterSpec ivParameterSpec = new IvParameterSpec(key);
//
//            SecretKeySpec secretKeySpec = new SecretKeySpec(key, "SM4");
//
//            SM4 sm4 = new SM4(Mode.CBC, Padding.PKCS5Padding, secretKeySpec, ivParameterSpec);
//            String encryptHex = sm4.encryptHex("1111111111111");
//
//            System.out.println("encryptHex = " + encryptHex);
//
//        } catch (Exception e) {
//            System.err.println("❌ Error: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}
package com.yijiago.ecstore.utils;

import android.os.Build;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;

/**
 * MD5
 */
public class RSAEncryption {
    /**
     * 32位MD5加密
     *
     * @param content
     * @return
     */
    public static String getMd5Decode(String content) {
        byte[] hash;
        try {
            hash = MessageDigest.getInstance("MD5").digest(content.getBytes("UTF-8"));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("NoSuchAlgorithmException", e);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("UnsupportedEncodingException", e);
        }
        //对生成的16字节数组进行补零操作
        StringBuilder hex = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            if ((b & 0xFF) < 0x10) {
                hex.append("0");
            }
            hex.append(Integer.toHexString(b & 0xFF));
        }
        return hex.toString();
    }

    public static String getRSAEncryption(String version, String publicKeyStr, String phone) {
        try {
            PublicKey publicKey = getPublicKey(publicKeyStr);
            System.out.println("测试11"
                    +publicKey.getEncoded().toString()); // 输出加密后的结果
            String encryptedPhone = encrypt(phone, publicKey);
            System.out.println("测试22"
                    +encryptedPhone.toString());
            String result = version + encryptedPhone;
            System.out.println("测试333"
                    +result); // 输出加密后的结果
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }


    private static PublicKey getPublicKey(String publicKeyStr) throws Exception {
        byte[] keyBytes = new byte[0];

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            keyBytes = Base64.getDecoder().decode(publicKeyStr);
        }

        System.out.println("测试11"
                +keyBytes.toString());
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(spec);
    }

    private static String encrypt(String data, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] cipherData = cipher.doFinal(data.getBytes());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return Base64.getEncoder().encodeToString(cipherData);
        }
        return "";
    }

}

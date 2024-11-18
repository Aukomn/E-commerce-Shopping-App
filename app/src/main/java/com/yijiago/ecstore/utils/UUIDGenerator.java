package com.yijiago.ecstore.utils;

/**
 *  随机生成uuid 32位随机数
 */

import java.util.UUID;

public class UUIDGenerator {
    public static String generateRandomUUID32() {
        UUID uuid = UUID.randomUUID();
        String randomUUID = uuid.toString().replace("-", ""); // 移除UUID中的破折号
        return randomUUID.substring(0, 32); // 获取前32位字符
    }
}

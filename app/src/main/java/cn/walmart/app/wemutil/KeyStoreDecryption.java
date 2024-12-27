package cn.walmart.app.wemutil;

import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.text.TextUtils;
import android.util.Base64;

import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class KeyStoreDecryption {
    private static volatile KeyStoreDecryption instance;

    private KeyStoreDecryption() {
    }

    public static KeyStoreDecryption getInstance() {
        // 第一次校验，如果实例已经存在，直接返回，避免不必要的同步开销
        if (instance == null) {
            // 加锁，保证同一时刻只有一个线程能进入创建实例的代码块
            synchronized (KeyStoreDecryption.class) {
                // 第二次校验，进入同步块后再次检查实例是否已经被其他线程创建
                if (instance == null) {
                    instance = new KeyStoreDecryption();
                }
            }
        }
        return instance;
    }


    private static final String KEYSTORE_ALIAS = "my_key_alias";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";



    // 生成并存储AES密钥
    public void create() throws Exception {

        KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);

        KeyGenParameterSpec.Builder builder = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            builder = new KeyGenParameterSpec.Builder(KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(false);
            keyGenerator.init(builder.build());
            keyGenerator.generateKey();

        }

    }

    public String encrypt(String encrypt) {
        if (TextUtils.isEmpty(encrypt)){
            return "";
        }
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);

            if (!keyStore.containsAlias(KEYSTORE_ALIAS)) {
                create();
            }

            KeyStore.SecretKeyEntry keyEntry = (KeyStore.SecretKeyEntry) keyStore.getEntry(KEYSTORE_ALIAS, null);
            SecretKey secretKey = keyEntry.getSecretKey();

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] iv = cipher.getIV(); // 获取初始化向量
            byte[] encryptedBytes = cipher.doFinal(encrypt.getBytes());

            // 将IV进行Base64编码后与加密后的字节数组编码结果拼接，用":"隔开作为示例
            String encodedIv = Base64.encodeToString(iv, Base64.DEFAULT);
            String encodedEncryptedBytes = Base64.encodeToString(encryptedBytes, Base64.DEFAULT);
            return encodedIv + ":" + encodedEncryptedBytes;
        } catch (Exception e) {
            return "";
        }
    }

    public String decrypt(String decrypt) {

        if (TextUtils.isEmpty(decrypt)){
            return "";
        }
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);

            KeyStore.SecretKeyEntry keyEntry = (KeyStore.SecretKeyEntry) keyStore.getEntry(KEYSTORE_ALIAS, null);
            SecretKey secretKey = keyEntry.getSecretKey();

            // 先拆分出IV和加密数据
            String[] parts = decrypt.split(":");
            if (parts.length!= 2) {
                return "";
            }
            byte[] iv = Base64.decode(parts[0], Base64.DEFAULT);
            byte[] encryptedBytes = Base64.decode(parts[1], Base64.DEFAULT);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            // 使用IvParameterSpec传递IV来初始化Cipher用于解密
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));

            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(decryptedBytes);
        } catch (Exception e) {
            return "";
        }
    }


}


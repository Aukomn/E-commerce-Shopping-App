package cn.walmart.app.utils;

import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.text.TextUtils;
import android.util.Base64;

import java.security.KeyStore;
import java.security.SecureRandom;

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


    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String AES_KEY_ALIAS = "my_key_alias";
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";


    // 生成并存储AES密钥
    public SecretKey create() throws Exception {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);

            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(AES_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build();

            keyGenerator.init(spec);

            return keyGenerator.generateKey();
        }
        return null;


    }


    private GCMParameterSpec getGCMParameterSpec(byte[] iv) {
        return new GCMParameterSpec(128, iv);
    }

    public String encrypt(String encrypt) {
        if (TextUtils.isEmpty(encrypt)) {
            return "";
        }

        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            if (!keyStore.containsAlias(AES_KEY_ALIAS)) {
                create();
            }

            SecretKey secretKey = (SecretKey) keyStore.getKey(AES_KEY_ALIAS, null);

//            KeyStore.SecretKeyEntry keyEntry = (KeyStore.SecretKeyEntry) keyStore.getEntry(AES_KEY_ALIAS, null);
//            SecretKey secretKey = keyEntry.getSecretKey();


            byte[] iv = new byte[12]; // 初始化向量长度，这里示例为12字节，可根据需求调整
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, getGCMParameterSpec(iv));

            String encodedIv = Base64.encodeToString(iv, Base64.DEFAULT);

            byte[] encryptedData = cipher.doFinal(encrypt.getBytes());
            return encodedIv + ":" + Base64.encodeToString(encryptedData, Base64.DEFAULT);
        } catch (Exception e) {
            return "";
        }
    }

    public String decrypt(String decrypt) {
        if (TextUtils.isEmpty(decrypt)) {
            return "";
        }
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
//            KeyStore.SecretKeyEntry keyEntry = (KeyStore.SecretKeyEntry) keyStore.getEntry(AES_KEY_ALIAS, null);
//            SecretKey secretKey = keyEntry.getSecretKey();

            SecretKey secretKey = (SecretKey) keyStore.getKey(AES_KEY_ALIAS, null);
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);

            // 先拆分出IV和加密数据
            String[] parts = decrypt.split(":");
            if (parts.length != 2) {
                return "";
            }
            byte[] iv = Base64.decode(parts[0], Base64.DEFAULT);
            byte[] encryptedBytes = Base64.decode(parts[1], Base64.DEFAULT);

            cipher.init(Cipher.DECRYPT_MODE, secretKey, getGCMParameterSpec(iv)); // 初始化 Cipher 对象

            byte[] plaintext = cipher.doFinal(encryptedBytes);
            return new String(plaintext, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }


}

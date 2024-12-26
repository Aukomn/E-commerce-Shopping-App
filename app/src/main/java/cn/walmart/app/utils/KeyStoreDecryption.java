package cn.walmart.app.utils;

import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import cn.walmart.app.base.App;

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
    private static final String AES_KEY_ALIAS = "my_aes_key";
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private String alias = "KeyStoreAlias"; // 密钥的别名
    private final String NONCE_STRING="nonceString";


    // 生成并存储AES密钥
    public SecretKey create() throws Exception {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);

            KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);

            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build();

            keyGenerator.init(spec);

            SecretKey secretKey = keyGenerator.generateKey();

            CacheUtil.savePrefs(App.getInstance(), NONCE_STRING, nonceString());

            return secretKey;
        }
        return null;


    }

    private String nonceString(){
        byte[] nonceBytes = new byte[12];
        SecureRandom random = new SecureRandom();
        random.nextBytes(nonceBytes);
        return Base64.getEncoder().encodeToString(nonceBytes);
    }

    private GCMParameterSpec getGCMParameterSpec(){
        String nonceString = CacheUtil.loadPrefsString(App.getInstance(), NONCE_STRING, "");
        return new GCMParameterSpec(128, Base64.getDecoder().decode(nonceString));
    }

    public String encrypt(String encrypt) {

        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);

            SecretKey secretKey = (SecretKey) keyStore.getKey(AES_KEY_ALIAS, null);
            if (secretKey == null) {
                secretKey = create();
                Log.i("aa-----","aaa");

            }

            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedData = cipher.doFinal(encrypt.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedData);
        } catch (Exception e) {
            Log.i("aa-----","eee"+e);

            return "";
        }
    }

    public String decrypt(String decrypt) {

        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(AES_KEY_ALIAS, null);
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION, KEYSTORE_PROVIDER);

            cipher.init(Cipher.DECRYPT_MODE, secretKey,new GCMParameterSpec(256, cipher.getIV())); // 初始化 Cipher 对象

            byte[] ciphertext = Base64.getDecoder().decode(decrypt.getBytes(StandardCharsets.UTF_8));
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, "UTF-8");
        } catch (Exception e) {
            Log.i("aa-----","ee"+e);
            return "";
        }
    }


}

package cn.wisteria.common.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * AES 加密解密工具类
 */
public class AESUtils {

    // 支持的算法和模式
    public static final String AES_ALGORITHM = "AES";
    public static final String AES_CBC_PKCS5 = "AES/CBC/PKCS5Padding";
    public static final String AES_ECB_PKCS5 = "AES/ECB/PKCS5Padding";
    public static final String AES_GCM_NO_PADDING = "AES/GCM/NoPadding";

    // 密钥长度
    public static final int KEY_SIZE_128 = 128;
    public static final int KEY_SIZE_192 = 192;
    public static final int KEY_SIZE_256 = 256;

    // GCM 模式参数
    public static final int GCM_TAG_LENGTH = 128; // bits
    public static final int GCM_IV_LENGTH = 12;   // bytes

    /**
     * AES 加密配置
     */
    public enum AESMode {
        CBC(AES_CBC_PKCS5, 16),
        ECB(AES_ECB_PKCS5, 0),
        GCM(AES_GCM_NO_PADDING, GCM_IV_LENGTH);

        private final String transformation;
        private final int ivLength;

        AESMode(String transformation, int ivLength) {
            this.transformation = transformation;
            this.ivLength = ivLength;
        }

        public String getTransformation() {
            return transformation;
        }

        public int getIvLength() {
            return ivLength;
        }
    }

    /**
     * 生成 AES 密钥
     */
    public static SecretKey generateKey(int keySize) {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(AES_ALGORITHM);
            keyGenerator.init(keySize, new SecureRandom(Long.toString(System.currentTimeMillis()).getBytes()));
            return keyGenerator.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("生成AES密钥出错", e);
        }
    }

    /**
     * 从密码派生密钥（基于 PBKDF2）
     */
    public static SecretKey deriveKeyFromPassword(String password, String salt, int keySize) {
        int iterationCount = 65536;
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(), iterationCount, keySize);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, AES_ALGORITHM);
        } catch (Exception e) {
            throw new IllegalArgumentException("生成AES密码派生密钥出错", e);
        }
    }

    public static String deriveKeyFromPassword(String password, String salt) {
        return keyToString(deriveKeyFromPassword(password, salt, KEY_SIZE_256));
    }

    public static String generateKeyString(int keySize) {
        SecretKey secretKey = generateKey(keySize);
        return keyToString(secretKey);
    }

    public static String generateKey() {
        return generateKeyString(KEY_SIZE_192);
    }

    /**
     * 从字符串恢复密钥
     */
    public static SecretKey getKeyFromString(String keyStr) {
        byte[] decodedKey = Base64.decodeBase64(keyStr);
        return new SecretKeySpec(decodedKey, 0, decodedKey.length, AES_ALGORITHM);
    }

    /**
     * 密钥转字符串
     */
    public static String keyToString(SecretKey secretKey) {
        return Base64.encodeBase64String(secretKey.getEncoded());
    }

    /**
     * AES ECB 模式加密（不推荐，仅用于兼容）
     */
    public static String encryptECB(String data, String key) {
        return encryptECB(data, getKeyFromString(key));
    }

    public static String encryptECB(String data, SecretKey secretKey) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ECB_PKCS5);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.encodeBase64String(encryptedBytes);
        } catch (Exception e) {
            throw new IllegalArgumentException("AES ECB 加密出错", e);
        }
    }

    /**
     * AES ECB 模式解密
     */
    public static String decryptECB(String encryptedData, String key) {
        return decryptECB(encryptedData, getKeyFromString(key));
    }

    public static String decryptECB(String encryptedData, SecretKey secretKey) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ECB_PKCS5);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decodedBytes = Base64.decodeBase64(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new IllegalArgumentException("AES ECB 解密出错", e);
        }
    }

    /**
     * AES CBC 模式加密
     */
    public static AESResult encryptCBC(String data, String key) {
        return encryptCBC(data, getKeyFromString(key));
    }

    public static AESResult encryptCBC(String data, SecretKey secretKey) {
        // 生成随机 IV
        byte[] iv = new byte[16];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);

        try {
            Cipher cipher = Cipher.getInstance(AES_CBC_PKCS5);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            String encryptedData = Base64.encodeBase64String(encryptedBytes);
            String ivString = Base64.encodeBase64String(iv);

            return new AESResult(encryptedData, ivString);
        } catch (Exception e) {
            throw new IllegalArgumentException("AES CBC 加密出错", e);
        }

    }

    /**
     * AES CBC 模式解密
     */
    public static String decryptCBC(String encryptedData, String key, String iv) {
        return decryptCBC(encryptedData, getKeyFromString(key), iv);
    }

    public static String decryptCBC(String encryptedData, SecretKey secretKey, String iv) {
        try {
            Cipher cipher = Cipher.getInstance(AES_CBC_PKCS5);
            byte[] ivBytes = Base64.decodeBase64(iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(ivBytes));

            byte[] decodedBytes = Base64.decodeBase64(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new IllegalArgumentException("AES CBC 解密出错", e);
        }
    }

    /**
     * AES GCM 模式加密（推荐）
     */
    public static AESResult encryptGCM(String data, String key) {
        return encryptGCM(data, getKeyFromString(key));
    }

    public static AESResult encryptGCM(String data, SecretKey secretKey) {
        // 生成随机 IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);

        try {
            Cipher cipher = Cipher.getInstance(AES_GCM_NO_PADDING);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

            String encryptedData = Base64.encodeBase64String(encryptedBytes);
            String ivString = Base64.encodeBase64String(iv);

            return new AESResult(encryptedData, ivString);
        } catch (Exception e) {
            throw new IllegalArgumentException("AES GCM 加密出错", e);
        }
    }

    /**
     * AES GCM 模式解密
     */
    public static String decryptGCM(String encryptedData, String key, String iv) {
        return decryptGCM(encryptedData, getKeyFromString(key), iv);
    }

    public static String decryptGCM(String encryptedData, SecretKey secretKey, String iv) {
        try {
            Cipher cipher = Cipher.getInstance(AES_GCM_NO_PADDING);
            byte[] ivBytes = Base64.decodeBase64(iv);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, ivBytes);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

            byte[] decodedBytes = Base64.decodeBase64(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalArgumentException("AES GCM 解密出错", e);
        }
    }

    /**
     * AES 加密结果封装
     */
    public static class AESResult {
        private final String encryptedData;
        private final String iv;

        public AESResult(String encryptedData, String iv) {
            this.encryptedData = encryptedData;
            this.iv = iv;
        }

        public String getEncryptedData() {
            return encryptedData;
        }

        public String getIv() {
            return iv;
        }

        @Override
        public String toString() {
            return "AESResult{" +
                "encryptedData='" + encryptedData + '\'' +
                ", iv='" + iv + '\'' +
                '}';
        }
    }
}

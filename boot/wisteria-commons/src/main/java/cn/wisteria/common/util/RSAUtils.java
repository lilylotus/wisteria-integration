package cn.wisteria.common.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.List;

/**
 * RSA 加密解密工具类
 * 注意：加密数据 Data must not be longer than 190 bytes 采用 RSA/ECB/OAEPWITHSHA-256ANDMGF1PADDING
 * RSA/ECB/PKCS1Padding ： Data must not be longer than 245 bytes ( key_size / 8 - 11 )
 * 加密长度有限制
 */
public class RSAUtils {

    private static final String RSA_ALGORITHM = "RSA";
    //    private static final String RSA_PADDING = "RSA/ECB/OAEPWITHSHA-256ANDMGF1PADDING";
    private static final String RSA_ECB_PKCS1_PADDING = "RSA/ECB/PKCS1Padding";
    private static final int KEY_SIZE = 2048;

    // RSA 加密块大小（PKCS1Padding 需要 11 字节填充）
    private static final int ENCRYPT_BLOCK_SIZE = KEY_SIZE / 8 - 11;
    private static final int DECRYPT_BLOCK_SIZE = KEY_SIZE / 8;

    // RSA 签名验证
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    private RSAUtils() {
    }

    /**
     * 生成 RSA 密钥对
     */
    public static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
            keyPairGenerator.initialize(KEY_SIZE);
            return keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("创建 RAS 公私钥出错", e);
        }
    }

    public static Pair<String, String> generateKeyStringPair() {
        KeyPair keyPair = generateKeyPair();
        String privateKey = Base64.encodeBase64String(keyPair.getPrivate().getEncoded());
        String publicKey = Base64.encodeBase64String(keyPair.getPublic().getEncoded());
        return new Pair<>(privateKey, publicKey);
    }

    /**
     * 公钥加密
     */
    public static String encrypt(String data, String publicKey) {
        return encrypt(data, getPublicKey(publicKey));
    }

    public static String encrypt(String data, PublicKey publicKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ECB_PKCS1_PADDING);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.encodeBase64String(encryptedBytes);
        } catch (Exception e) {
            throw new IllegalArgumentException("RAS加密出错", e);
        }
    }

    /**
     * 私钥解密
     */
    public static String decrypt(String encryptedData, String privateKey) {
        return decrypt(encryptedData, getPrivateKey(privateKey));
    }

    public static String decrypt(String encryptedData, PrivateKey privateKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ECB_PKCS1_PADDING);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] decodedBytes = Base64.decodeBase64(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalArgumentException("RAS解密出错", e);
        }
    }

    /**
     * 从字符串获取公钥
     */
    public static PublicKey getPublicKey(String publicKey) {
        byte[] keyBytes = Base64.decodeBase64(publicKey);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
            return keyFactory.generatePublic(keySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalArgumentException("获取 RAS 公钥[" + publicKey + "]出错", e);
        }
    }

    /**
     * 从字符串获取私钥
     */
    public static PrivateKey getPrivateKey(String privateKey) {
        byte[] keyBytes = Base64.decodeBase64(privateKey);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        try {
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
            return keyFactory.generatePrivate(keySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalArgumentException("获取 RAS 私钥[" + privateKey + "]出错", e);
        }
    }

    /**
     * 获取公钥字符串
     */
    public static String getPublicKeyString(PublicKey publicKey) {
        return Base64.encodeBase64String(publicKey.getEncoded());
    }

    /**
     * 获取私钥字符串
     */
    public static String getPrivateKeyString(PrivateKey privateKey) {
        return Base64.encodeBase64String(privateKey.getEncoded());
    }

    /* ========== 增强的 RSA 工具类 - 支持长文本分段加密 ========== */

    /**
     * 公钥加密（支持长文本）
     */
    public static String encryptLongText(String data, String publicKey) {
        return encryptLongText(data, getPublicKey(publicKey));
    }

    public static String encryptLongText(String data, PublicKey publicKey) {
        byte[] dataBytes = data.getBytes();
        Cipher cipher;
        try {
            cipher = Cipher.getInstance(RSA_ECB_PKCS1_PADDING);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        } catch (InvalidKeyException | NoSuchPaddingException | NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("RSA初始化出错", e);
        }

        List<byte[]> encryptedBlocks = new ArrayList<>();
        int inputLength = dataBytes.length;
        int offset = 0;

        try {
            while (inputLength - offset > 0) {
                int blockLength = Math.min(ENCRYPT_BLOCK_SIZE, inputLength - offset);
                byte[] encryptedBlock = cipher.doFinal(dataBytes, offset, blockLength);
                encryptedBlocks.add(encryptedBlock);
                offset += blockLength;
            }
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            throw new IllegalArgumentException("RSA加密出错", e);
        }

        // 合并所有加密块
        int totalLength = encryptedBlocks.stream().mapToInt(b -> b.length).sum();
        byte[] encryptedData = new byte[totalLength];
        int destPos = 0;
        for (byte[] block : encryptedBlocks) {
            System.arraycopy(block, 0, encryptedData, destPos, block.length);
            destPos += block.length;
        }

        return Base64.encodeBase64String(encryptedData);
    }

    /**
     * 私钥解密（支持长文本）
     */
    public static String decryptLongText(String encryptedData, String privateKey) {
        return decryptLongText(encryptedData, getPrivateKey(privateKey));
    }

    public static String decryptLongText(String encryptedData, PrivateKey privateKey) {
        byte[] encryptedBytes = Base64.decodeBase64(encryptedData);
        Cipher cipher;
        try {
            cipher = Cipher.getInstance(RSA_ECB_PKCS1_PADDING);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
        } catch (InvalidKeyException | NoSuchPaddingException | NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("RSA初始化出错", e);
        }

        List<byte[]> decryptedBlocks = new ArrayList<>();
        int inputLength = encryptedBytes.length;
        int offset = 0;

        try {
            while (inputLength - offset > 0) {
                int blockLength = Math.min(DECRYPT_BLOCK_SIZE, inputLength - offset);
                byte[] decryptedBlock = cipher.doFinal(encryptedBytes, offset, blockLength);
                decryptedBlocks.add(decryptedBlock);
                offset += blockLength;
            }
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            throw new IllegalArgumentException("RSA解密出错", e);
        }

        // 合并所有解密块
        int totalLength = decryptedBlocks.stream().mapToInt(b -> b.length).sum();
        byte[] decryptedData = new byte[totalLength];
        int destPos = 0;
        for (byte[] block : decryptedBlocks) {
            System.arraycopy(block, 0, decryptedData, destPos, block.length);
            destPos += block.length;
        }

        return new String(decryptedData);
    }

    /**
     * 短文本加密（性能更好）
     */
    public static String encryptShortText(String data, String publicKey) {
        return encryptShortText(data, getPublicKey(publicKey));
    }

    public static String encryptShortText(String data, PublicKey publicKey) {
        return encrypt(data, publicKey);
    }

    /**
     * 短文本解密
     */
    public static String decryptShortText(String encryptedData, String privateKey) {
        return decryptShortText(encryptedData, getPrivateKey(privateKey));
    }

    public static String decryptShortText(String encryptedData, PrivateKey privateKey) {
        return decrypt(encryptedData, privateKey);
    }

    /* ========== RSA 签名验证 ========== */

    /**
     * 使用私钥对数据进行签名
     */
    public static String sign(String data, String privateKey) {
        return sign(data, getPrivateKey(privateKey));
    }

    public static String sign(String data, PrivateKey privateKey) {
        try {
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(data.getBytes());
            byte[] signBytes = signature.sign();
            return Base64.encodeBase64String(signBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
            throw new IllegalArgumentException("RSA 签名出错", e);
        }
    }

    /**
     * 使用公钥验证签名
     */
    public static boolean verify(String data, String sign, String publicKey) {
        return verify(data, sign, getPublicKey(publicKey));
    }

    public static boolean verify(String data, String sign, PublicKey publicKey) {
        try {
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(data.getBytes());
            byte[] signBytes = Base64.decodeBase64(sign);
            return signature.verify(signBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException e) {
            throw new IllegalArgumentException("RSA 签名校验出错", e);
        }
    }

}

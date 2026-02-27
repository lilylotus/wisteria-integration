package cn.wisteria.common.util;

import org.apache.commons.codec.binary.Hex;
import org.bouncycastle.crypto.Digest;
import org.bouncycastle.crypto.digests.*;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Security;

/**
 * 增强的 Hash 工具类 - 支持更多算法和 Bouncy Castle 实现
 * 基础哈希算法：MD5、SHA-1、SHA-256、SHA-512
 * 现代哈希算法：SHA3-256、SHA3-512、BLAKE2b
 * 一般用途：SHA-256、SHA-512
 * 高安全场景：SHA3-512、BLAKE2b-512
 */
public class HashUtils {

    private static final boolean HASH_TO_LOWERCASE = false;

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * 支持的哈希算法枚举
     */
    public enum HashAlgorithm {
        MD5("MD5", "不推荐，仅用于兼容"),
        SHA1("SHA-1", "不推荐，安全性不足"),
        SHA256("SHA-256", "推荐，平衡性能和安全"),
        SHA512("SHA-512", "推荐，更高安全性"),
        SHA3_256("SHA3-256", "推荐，新一代安全哈希"),
        SHA3_512("SHA3-512", "推荐，最高安全性"),
        BLAKE2B_256("BLAKE2B-256", "推荐，高性能"),
        BLAKE2B_512("BLAKE2B-512", "推荐，高性能高安全"),
        RIPEMD_160("RIPEMD160", "比特币等使用"),
        WHIRLPOOL("WHIRLPOOL", "欧洲标准"),
        SM3("SM3", "国密算法"),
        TIGER("TIGER", "旧算法，不推荐");

        private final String algorithm;
        private final String description;

        HashAlgorithm(String algorithm, String description) {
            this.algorithm = algorithm;
            this.description = description;
        }

        public String getAlgorithm() {
            return algorithm;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 使用标准 MessageDigest 计算哈希
     */
    public static String hash(String input, String algorithm) {
        return hash(input.getBytes(StandardCharsets.UTF_8), algorithm);
    }

    public static String hashSHA256(String input) {
        return hash(input.getBytes(StandardCharsets.UTF_8), HashAlgorithm.SHA256.getAlgorithm());
    }

    public static String hashSHA512(String input) {
        return hash(input.getBytes(StandardCharsets.UTF_8), HashAlgorithm.SHA512.getAlgorithm());
    }

    public static String hashSM3(String input) {
        return hash(input.getBytes(StandardCharsets.UTF_8), HashAlgorithm.SM3.getAlgorithm());
    }

    /**
     * 带盐值的哈希计算
     */
    public static String hashWithSalt(String input, String salt, String algorithm) {
        String saltedInput = input + salt;
        return hash(saltedInput, algorithm);
    }

    public static String hash(byte[] input, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] hashBytes = digest.digest(input);
            return Hex.encodeHexString(hashBytes, HASH_TO_LOWERCASE);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("不支持的哈希算法: " + algorithm, e);
        }
    }

    /**
     * 使用 Bouncy Castle 计算哈希（支持更多算法）
     */
    public static String hashWithBC(String input, HashAlgorithm algorithm) {
        return hashWithBC(input.getBytes(StandardCharsets.UTF_8), algorithm);
    }

    public static String hashWithBC(byte[] input, HashAlgorithm algorithm) {
        Digest digest = createDigest(algorithm);
        byte[] hashBytes = new byte[digest.getDigestSize()];

        digest.update(input, 0, input.length);
        digest.doFinal(hashBytes, 0);

        return Hex.encodeHexString(hashBytes, HASH_TO_LOWERCASE);
    }

    /**
     * 创建 Bouncy Castle Digest 实例
     */
    private static Digest createDigest(HashAlgorithm algorithm) {
        switch (algorithm) {
            case MD5:
                return new MD5Digest();
            case SHA1:
                return new SHA1Digest();
            case SHA256:
                return new SHA256Digest();
            case SHA512:
                return new SHA512Digest();
            case SHA3_256:
                return new SHA3Digest(256);
            case SHA3_512:
                return new SHA3Digest(512);
            case BLAKE2B_256:
                return new Blake2bDigest(256);
            case BLAKE2B_512:
                return new Blake2bDigest(512);
            case RIPEMD_160:
                return new RIPEMD160Digest();
            case WHIRLPOOL:
                return new WhirlpoolDigest();
            case SM3:
                return new SM3Digest();
            case TIGER:
                return new TigerDigest();
            default:
                throw new IllegalArgumentException("不支持的算法: " + algorithm);
        }
    }

    /**
     * 计算文件哈希
     */
    public static String hashFile(String filePath, HashAlgorithm algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm.getAlgorithm());
            byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));
            byte[] hashBytes = digest.digest(fileBytes);
            return Hex.encodeHexString(hashBytes, HASH_TO_LOWERCASE);
        } catch (Exception e) {
            throw new IllegalArgumentException("计算文件哈希失败: " + filePath, e);
        }
    }

    /**
     * 迭代哈希（多次哈希）
     */
    public static String iterativeHash(String input, HashAlgorithm algorithm, int iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("迭代次数必须大于0");
        }

        byte[] hash = input.getBytes(StandardCharsets.UTF_8);
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm.getAlgorithm());

            for (int i = 0; i < iterations; i++) {
                hash = digest.digest(hash);
                digest.reset();
            }

            return Hex.encodeHexString(hash, HASH_TO_LOWERCASE);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("不支持的哈希算法: " + algorithm, e);
        }
    }

    /**
     * HMAC 风格的哈希（使用盐值）
     */
    public static String hmacStyleHash(String input, String key, String algorithm) {
        // 简单的 HMAC 风格实现
        String innerPad = key + "inner";
        String outerPad = key + "outer";

        String innerHash = hash(innerPad + input, algorithm);
        return hash(outerPad + innerHash, algorithm);
    }

    /**
     * 获取哈希算法的安全性评级
     */
    public static String getSecurityLevel(HashAlgorithm algorithm) {
        switch (algorithm) {
            case MD5:
            case SHA1:
            case TIGER:
                return "弱 - 不推荐用于安全场景";
            case SHA256:
            case RIPEMD_160:
                return "中等 - 适用于一般场景";
            case SHA512:
            case SHA3_256:
            case BLAKE2B_256:
            case SM3:
                return "强 - 推荐用于安全场景";
            case SHA3_512:
            case BLAKE2B_512:
            case WHIRLPOOL:
                return "很强 - 适用于高安全场景";
            default:
                return "未知";
        }
    }

    /**
     * 性能测试
     */
    public static long benchmark(String input, String algorithm, int iterations) {
        long startTime = System.nanoTime();

        for (int i = 0; i < iterations; i++) {
            hash(input, algorithm);
        }

        long endTime = System.nanoTime();
        return (endTime - startTime) / iterations; // 纳秒/次
    }
}

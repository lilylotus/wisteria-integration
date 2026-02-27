package cn.wisteria.common.util;

import org.apache.commons.codec.binary.Base64;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommonUtilsTest {

    @Test
    void encode() {
        String text = "a";
        String encode = Base64Utils.encode(text);
        System.out.println(encode);
        System.out.println(Base64Utils.decode(encode));

        String encode2 = Base64.encodeBase64URLSafeString(text.getBytes(StandardCharsets.UTF_8));
        System.out.println(encode2);
        System.out.println(new String(Base64.decodeBase64(encode2), StandardCharsets.UTF_8));
    }

    @Test
    void testRsa() {
        final Pair<String, String> pair = RSAUtils.generateKeyStringPair();
        System.out.println(pair.getKey());
        System.out.println(pair.getValue());

//        String text = "1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890";
//        String text = "你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊";
        String text = "你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你好也你好也啊你好也你";
        System.out.println(text.getBytes().length);
        String encrypt = RSAUtils.encryptLongText(text, pair.getValue());
        System.out.println(encrypt);
        String decrypt = RSAUtils.decryptLongText(encrypt, pair.getKey());
        assertEquals(text, decrypt);

        String sign = RSAUtils.sign(text, pair.getKey());
        System.out.println("sign = " + sign);
        boolean verify = RSAUtils.verify(text, sign, pair.getValue());
        assertTrue(verify);
    }

    @Test
    void testAes() {
        String text = "测试AES123";
        final String key1 = AESUtils.generateKey();
        System.out.println(key1);
        final String key = AESUtils.deriveKeyFromPassword("password", "salt");
        System.out.println(key);

        System.out.println("===========");
        AESUtils.AESResult encrypt = AESUtils.encryptCBC(text, key);
        System.out.println(encrypt.getEncryptedData() + " : " + encrypt.getIv());
        String decrypt = AESUtils.decryptCBC(encrypt.getEncryptedData(), key, encrypt.getIv());
        assertEquals(text, decrypt);

        System.out.println("=============");
        String encryptStr = AESUtils.encryptECB(text, key);
        System.out.println(encryptStr);
        decrypt = AESUtils.decryptECB(encryptStr, key);
        assertEquals(decrypt, text);

        System.out.println("=============");
        encrypt = AESUtils.encryptGCM(text, key);
        System.out.println(encrypt.getEncryptedData() + " : " + encrypt.getIv());
        decrypt = AESUtils.decryptGCM(encrypt.getEncryptedData(), key, encrypt.getIv());
        assertEquals(decrypt, text);

    }

    @Test
    void testHash() {
        String text = "测试HASH参数";
        String hash = HashUtils.hash(text, HashUtils.HashAlgorithm.MD5.getAlgorithm());
        System.out.println(hash);

        hash = HashUtils.hash(text, HashUtils.HashAlgorithm.SHA256.getAlgorithm());
        System.out.println(hash);

        hash = HashUtils.hash(text, HashUtils.HashAlgorithm.SHA512.getAlgorithm());
        System.out.println(hash);

        hash = HashUtils.hash(text, HashUtils.HashAlgorithm.SM3.getAlgorithm());
        System.out.println(hash);

        hash = HashUtils.hashFile("D:\\work\\didi\\20251103-昆明公安局警用证书综合管理平台-pimp\\release-doc\\PJ-2025-5261-云南省昆明公安移动警务服务端bug需求定制-任务执行单-提交包-v2.zip",
            HashUtils.HashAlgorithm.MD5);
        System.out.println(hash);

        hash = HashUtils.hashFile("D:\\work\\didi\\20251103-昆明公安局警用证书综合管理平台-pimp\\release-doc\\PJ-2025-5261-云南省昆明公安移动警务服务端bug需求定制-任务执行单-提交包-v2.zip",
            HashUtils.HashAlgorithm.SHA256);
        System.out.println(hash);
    }

    @Test
    void testZip() {
        long start = System.currentTimeMillis();
        ZipEfficientUtils.zipDirResources("C:\\Users\\Administrator\\Desktop\\tjyj\\sso-web", "C:\\Users\\Administrator\\Desktop\\test.zip", true);
        System.out.println("duration = " + (System.currentTimeMillis() - start));
    }

    @Test
    void testSnowId() {
        System.out.println(SnowFlakeId.nextSnowId());
        System.out.println(SnowFlakeId.nextSnowId());
        System.out.println(SnowFlakeId.nextSnowId());
    }

}

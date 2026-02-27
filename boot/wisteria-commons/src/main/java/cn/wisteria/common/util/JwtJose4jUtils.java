package cn.wisteria.common.util;

import cn.wisteria.common.exception.JwtException;
import org.jose4j.base64url.Base64;
import org.jose4j.json.JsonUtil;
import org.jose4j.jwk.JsonWebKey;
import org.jose4j.jwk.RsaJsonWebKey;
import org.jose4j.jwk.RsaJwkGenerator;
import org.jose4j.jws.AlgorithmIdentifiers;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.MalformedClaimException;
import org.jose4j.jwt.NumericDate;
import org.jose4j.jwt.consumer.InvalidJwtException;
import org.jose4j.jwt.consumer.JwtConsumer;
import org.jose4j.jwt.consumer.JwtConsumerBuilder;
import org.jose4j.lang.JoseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;
import java.util.UUID;

public class JwtJose4jUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtJose4jUtils.class);

    public static final String JWT_KEY_ID = "d777cf3c82dd4f17813aa680d06ec69d";
    public static final String JWT_PUBLIC_KEY = "{\"kty\":\"RSA\",\"kid\":\"d777cf3c82dd4f17813aa680d06ec69d\",\"alg\":\"RS256\",\"n\":\"mc87PLvkVTjcT9LjSwe9Q0XNGulmKaO_EyzkyDnU0sCJn-7PxnNcApw4CpBNDVB7YR-brVlYJSAZjmhkvGUz5RS2q5N2O_vSAP7y3q-ghvtpMu0s0bU4WZMMsKzVpx9SpLgusZcAsmUSoZMB2faFvK0GbiOOlfa0tgKwsT1PmlrZgqSwV5x1N6aA0u4PqMsZBuGhAtLpIU86OtpZHTYONcqT_Z5juSM2fWe-UMZXKO4LF4gvSv2S3AMNfiQ5JAbEJ4W7kTLfhBWlz9Gb4SamxJuiQdLbgjSWpN_TvRwSGxSA4vLrlZ76D6XEvnfbcn_LxMrRAmJHJLRz3xCMBTwOqw\",\"e\":\"AQAB\"}";
    public static final String JWT_PRIVATE_KEY = "{\"kty\":\"RSA\",\"kid\":\"d777cf3c82dd4f17813aa680d06ec69d\",\"alg\":\"RS256\",\"n\":\"mc87PLvkVTjcT9LjSwe9Q0XNGulmKaO_EyzkyDnU0sCJn-7PxnNcApw4CpBNDVB7YR-brVlYJSAZjmhkvGUz5RS2q5N2O_vSAP7y3q-ghvtpMu0s0bU4WZMMsKzVpx9SpLgusZcAsmUSoZMB2faFvK0GbiOOlfa0tgKwsT1PmlrZgqSwV5x1N6aA0u4PqMsZBuGhAtLpIU86OtpZHTYONcqT_Z5juSM2fWe-UMZXKO4LF4gvSv2S3AMNfiQ5JAbEJ4W7kTLfhBWlz9Gb4SamxJuiQdLbgjSWpN_TvRwSGxSA4vLrlZ76D6XEvnfbcn_LxMrRAmJHJLRz3xCMBTwOqw\",\"e\":\"AQAB\",\"d\":\"hhHTSt9k6rxDnfjvUymN2iPv4vNrsAQhu-84BSgT0RkvXY9m4U8Q9t2BJAQgheiPg1tv8aydXs8aN73bgTSeBaMGj4xcVXDt3xxcS6u_O6nOSyveE3XphnrdZutg2Oo-uYIqgXZkjxv3H4vq4zk13f7cSgkIcsO3RagWqIgO6TXAssjrYVaQczKhRTHBcsP9Yzz4O4VNKT1CRmbgg-GpNjzDuS_PrNISBx6hGJD0Cswu1qyPITte3wObVSukZ2Kf6A_Luu5bLKA-c-2rRiTotARR_C9FScpUg4HqJZpF-4cTBRsoMHHEI-HHNhM8QUkL6qxcicmqtMNqzx19j4yrgQ\",\"p\":\"-YGOCX1fASLfe0IXG3iBkbCTer2HmmgO_3Rhdz4txBid5G9-j-zdRKTKCaIY-vlvEZM1X0RFl70KfpzkI5EQHr45BhHUacKpx-3W_CxgDu7Zl-ieEpYCyOINOg6WYJESynLmQWeLKOeuGm90uobBqbirHzvBi1B8OJj9csB0Jks\",\"q\":\"ndAOOeR5w5b_80qvODZ3Ck_L-noc9WiROiiLlU8VIxUExnkOI-Ki20y9-Ghdcknc8xrRZJU_1hOfQLaTJuc5wveQpZFSHjHw5PiuSucHSmcORtN8pAcTQfitYUgvVNJJIi1EnN0AZHDaHpc0Th39jBqEPaxSU4ddS0K9OX5h_SE\",\"dp\":\"9zH2KUy-7X9BbvrhrePMay1IUFiqmr3x7gG99sfxy9CfzgzwlWOVLUcerECfAzhRZFY2kLYxRM6UMTD7jolQMUVBddQAYO_uChiH4LuOR_04M5rR0ZQyGhhsBlMhhXb16QHBQpd1dgdjpOk7-vk7sg017PHlJUOObvyUTjaCXNU\",\"dq\":\"XIW5gXmRZfmmj-YOep98BUCpb22egsbOtlFFHMGju9C73vzkLGfYYUhJ7FSLzNC_SIxFjXnvVjxk1tTzyxAvjj4EwP1FLszK1gNydBmk7ZskBKRDZAt93-TDCdD_ZvRuyinOG0V60GhViS_PC6mLmFOHinz4O16WdORo-kc9feE\",\"qi\":\"1sGpJ6WFP3KaJMH9wre92esDYnLXCmjEvqQZDSk8cSpK3xJM-by1lUiFg-LPbtPmSjFOIPy7qYVaOz6yTarJCV2LcBTm58FmC2sb3DgqtJvQJJWUt5oiF_NprHZEKP5Iv9JP7grgfTqztegkU_54TfMfFhM0lVIqyQv9Lny0E5s\"}";
    public static final String JWT_PUBLIC_KEY_BASE64 = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAmc87PLvkVTjcT9LjSwe9Q0XNGulmKaO/EyzkyDnU0sCJn+7PxnNcApw4CpBNDVB7YR+brVlYJSAZjmhkvGUz5RS2q5N2O/vSAP7y3q+ghvtpMu0s0bU4WZMMsKzVpx9SpLgusZcAsmUSoZMB2faFvK0GbiOOlfa0tgKwsT1PmlrZgqSwV5x1N6aA0u4PqMsZBuGhAtLpIU86OtpZHTYONcqT/Z5juSM2fWe+UMZXKO4LF4gvSv2S3AMNfiQ5JAbEJ4W7kTLfhBWlz9Gb4SamxJuiQdLbgjSWpN/TvRwSGxSA4vLrlZ76D6XEvnfbcn/LxMrRAmJHJLRz3xCMBTwOqwIDAQAB";
    public static final String JWT_PRIVATE_KEY_BASE64 = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQCZzzs8u+RVONxP0uNLB71DRc0a6WYpo78TLOTIOdTSwImf7s/Gc1wCnDgKkE0NUHthH5utWVglIBmOaGS8ZTPlFLark3Y7+9IA/vLer6CG+2ky7SzRtThZkwywrNWnH1KkuC6xlwCyZRKhkwHZ9oW8rQZuI46V9rS2ArCxPU+aWtmCpLBXnHU3poDS7g+oyxkG4aEC0ukhTzo62lkdNg41ypP9nmO5IzZ9Z75Qxlco7gsXiC9K/ZLcAw1+JDkkBsQnhbuRMt+EFaXP0ZvhJqbEm6JB0tuCNJak39O9HBIbFIDi8uuVnvoPpcS+d9tyf8vEytECYkcktHPfEIwFPA6rAgMBAAECggEBAIYR00rfZOq8Q53471Mpjdoj7+Lza7AEIbvvOAUoE9EZL12PZuFPEPbdgSQEIIXoj4Nbb/GsnV7PGje924E0ngWjBo+MXFVw7d8cXEurvzupzksr3hN16YZ63WbrYNjqPrmCKoF2ZI8b9x+L6uM5Nd3+3EoJCHLDt0WoFqiIDuk1wLLI62FWkHMyoUUxwXLD/WM8+DuFTSk9QkZm4IPhqTY8w7kvz6zSEgceoRiQ9ArMLtasjyE7Xt8Dm1UrpGdin+gPy7ruWyygPnPtq0Yk6LQEUfwvRUnKVIOB6iWaRfuHEwUbKDBxxCPhxzYTPEFJC+qsXInJqrTDas8dfY+Mq4ECgYEA+YGOCX1fASLfe0IXG3iBkbCTer2HmmgO/3Rhdz4txBid5G9+j+zdRKTKCaIY+vlvEZM1X0RFl70KfpzkI5EQHr45BhHUacKpx+3W/CxgDu7Zl+ieEpYCyOINOg6WYJESynLmQWeLKOeuGm90uobBqbirHzvBi1B8OJj9csB0JksCgYEAndAOOeR5w5b/80qvODZ3Ck/L+noc9WiROiiLlU8VIxUExnkOI+Ki20y9+Ghdcknc8xrRZJU/1hOfQLaTJuc5wveQpZFSHjHw5PiuSucHSmcORtN8pAcTQfitYUgvVNJJIi1EnN0AZHDaHpc0Th39jBqEPaxSU4ddS0K9OX5h/SECgYEA9zH2KUy+7X9BbvrhrePMay1IUFiqmr3x7gG99sfxy9CfzgzwlWOVLUcerECfAzhRZFY2kLYxRM6UMTD7jolQMUVBddQAYO/uChiH4LuOR/04M5rR0ZQyGhhsBlMhhXb16QHBQpd1dgdjpOk7+vk7sg017PHlJUOObvyUTjaCXNUCgYBchbmBeZFl+aaP5g56n3wFQKlvbZ6Cxs62UUUcwaO70Lve/OQsZ9hhSEnsVIvM0L9IjEWNee9WPGTW1PPLEC+OPgTA/UUuzMrWA3J0GaTtmyQEpENkC33f5MMJ0P9m9G7KKc4bRXrQaFWJL88LqYuYU4eKfPg7XpZ05Gj6Rz194QKBgQDWwaknpYU/cpokwf3Ct73Z6wNictcKaMS+pBkNKTxxKkrfEkz5vLWVSIWD4s9u0+ZKMU4g/LuphVo7PrJNqskJXYtwFObnwWYLaxvcOCq0m9AklZS3miIX82msdkQo/ki/0k/uCuB9OrO16CRT/nhN8x8WEzSVUirJC/0ufLQTmw==";

    private static PrivateKey jwtRsaPrivateKey;
    private static PublicKey jwtRsaPublicKey;

    private static final long JWT_EXPIRE_MILLIS = 7200000L; // 2 hours
    public static final String JWT_CLAIM_ID = "id";
    public static final String JWT_CLAIM_NAME = "name";

    static {
        try {
            jwtRsaPrivateKey = new RsaJsonWebKey(JsonUtil.parseJson(JWT_PRIVATE_KEY)).getPrivateKey();
            jwtRsaPublicKey = new RsaJsonWebKey(JsonUtil.parseJson(JWT_PUBLIC_KEY)).getPublicKey();
        } catch (JoseException e) {
            // ignore 不会出错
        }
    }

    private JwtJose4jUtils() {
    }

    /**
     * iss（issuer）：JWT 签发方。
     * iat（issued at time）：JWT 签发时间。
     * sub（subject）：JWT 主题。
     * aud（audience）：JWT 接收方。
     * exp（expiration time）：JWT 的过期时间。
     * nbf（not before time）：JWT 生效时间，早于该定义的时间的 JWT 不能被接受处理。
     * jti（JWT ID）：JWT 唯一标识。
     */
    public static String createJwt(String userId, String userName, Map<String, String> payloadClaims) {
        // payload
        JwtClaims claims = new JwtClaims();
        claims.setIssuer("wisteria");
        claims.setIssuedAt(NumericDate.now());
        claims.setSubject("jwt");
        claims.setAudience("all");
        claims.setExpirationTime(NumericDate.fromMilliseconds(System.currentTimeMillis() + JWT_EXPIRE_MILLIS));
        claims.setNotBefore(NumericDate.fromMilliseconds(System.currentTimeMillis() - 120000L));
        claims.setJwtId(UUID.randomUUID().toString().replace("-", ""));

        if (null != payloadClaims) {
            payloadClaims.forEach(claims::setClaim);
        }
        claims.setStringClaim(JWT_CLAIM_ID, userId);
        claims.setStringClaim(JWT_CLAIM_NAME, userName);

        // Signature
        JsonWebSignature signature = new JsonWebSignature();
        // RS256
        signature.setAlgorithmHeaderValue(AlgorithmIdentifiers.RSA_USING_SHA256);
        signature.setKeyIdHeaderValue(JWT_KEY_ID);
        signature.setPayload(claims.toJson());
        signature.setKey(jwtRsaPrivateKey);

        // token
        try {
            return signature.getCompactSerialization();
        } catch (JoseException e) {
            log.error("生成jwt token异常");
            throw new JwtException("生成jwt token异常", e);
        }
    }

    public static JwtClaims verify(String token) {
        JwtConsumer consumer = new JwtConsumerBuilder()
            .setRequireExpirationTime()
            .setAllowedClockSkewInSeconds(10)
            .setExpectedIssuer("wisteria")
            .setExpectedAudience("all")
            .setRequireJwtId()
            .setVerificationKey(jwtRsaPublicKey)
            .build();

        try {
            return consumer.processToClaims(token);
        } catch (InvalidJwtException e) {
            log.error("无效token [{}]", token);
            throw new JwtException("无效token");
        }
    }

    public static String claimStringValue(JwtClaims claims, String key) {
        try {
            return claims.getClaimValue(key, String.class);
        } catch (MalformedClaimException e) {
            log.error("获取 claims key [{}] 异常", key);
            throw new JwtException("获取 claims key 异常", e);
        }
    }

    public static void createKeyPair() {
        String keyId = UUID.randomUUID().toString().replace("-", "");
        RsaJsonWebKey jwk;
        try {
            jwk = RsaJwkGenerator.generateJwk(2048);
        } catch (JoseException e) {
            log.error("生成 RSA 密钥对异常", e);
            return;
        }
        jwk.setKeyId(keyId);

        // signature algorithm
        jwk.setAlgorithm(AlgorithmIdentifiers.RSA_USING_SHA256);
        String publicKey = jwk.toJson(JsonWebKey.OutputControlLevel.PUBLIC_ONLY);
        String privateKey = jwk.toJson(JsonWebKey.OutputControlLevel.INCLUDE_PRIVATE);

        String privateKeyBase64 = Base64.encode(jwk.getPrivateKey().getEncoded());
        String publicKeyBase64 = Base64.encode(jwk.getPublicKey().getEncoded());

        log.info("keyId={}", keyId);
        log.info("publicKey={}", publicKey);
        log.info("privateKey={}", privateKey);
        log.info("privateKeyBase64={}", privateKeyBase64);
        log.info("publicKeyBase64={}", publicKeyBase64);
    }

}

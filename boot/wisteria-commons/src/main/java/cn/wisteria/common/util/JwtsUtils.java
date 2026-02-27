package cn.wisteria.common.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecureDigestAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class JwtsUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtsUtils.class);

    private static final long EXPIRE_HOURS = 7200000L;
    private static final long BEFORE_MINUTES = 120000L;

    private static final String JWT_ISSUER = "wisteria";
    private static final String JWT_SUBJECT = "jwt";

    /**
     * 一旦客户端得知这个 secret, 那就意味着客户端是可以自我签发jwt了。
     * 应该大于等于 256 位(长度 256 / 8 = 32 及以上的字符串)，并且是随机的字符串 (8*
     */
    private static final String JWT_SECRET = "luckluckluckluckluckluckluckluck";

    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
    private static final SecureDigestAlgorithm<SecretKey, SecretKey> KEY_ALGORITHM = Jwts.SIG.HS256;

    public static final String JWT_CLAIM_ID = "id";
    public static final String JWT_CLAIM_NAME = "name";

    private JwtsUtils() {
    }

    public static String createJwt(String userId, String userName, Map<String, Object> payloadClaims) {
        JwtBuilder builder = Jwts.builder();
        JwtBuilder.BuilderHeader header = builder.header();
        header.add("type", "JWT");
        header.add("alg", "HS256");

        JwtBuilder.BuilderClaims claims = builder.claims();
        claims.issuer(JWT_ISSUER);
        claims.issuedAt(new Date());
        claims.subject(JWT_SUBJECT);
        claims.audience().add("all");
        claims.expiration(new Date(System.currentTimeMillis() + EXPIRE_HOURS));
        claims.notBefore(new Date(System.currentTimeMillis() - BEFORE_MINUTES));
        claims.id(UUID.randomUUID().toString().replace("-", ""));

        if (null != payloadClaims) {
            payloadClaims.forEach(claims::add);
        }
        claims.add(JWT_CLAIM_ID, userId);
        claims.add(JWT_CLAIM_NAME, userName);

        builder.signWith(SECRET_KEY, KEY_ALGORITHM);

        return builder.compact();
    }

    public static Jws<Claims> parseClaim(String jwtToken) {
        try {
            return Jwts.parser().verifyWith(SECRET_KEY).build().parseSignedClaims(jwtToken);
        } catch (ExpiredJwtException e) {
            log.warn("token [{}] 已失效", jwtToken);
            throw new JwtException("token已失效", e);
        } catch (Exception ex) {
            log.warn("token [{}] 解析失败", jwtToken);
            throw new JwtException("token解析失败", ex);
        }
    }

    public static JwsHeader parseHeader(String jwtToken) {
        return parseClaim(jwtToken).getHeader();
    }

    public static String parseHeaderKey(String jwtToken, String key) {
        return Objects.toString(parseClaim(jwtToken).getHeader().get(key), null);
    }

    public static Claims parsePayload(String jwtToken) {
        return parseClaim(jwtToken).getPayload();
    }

}

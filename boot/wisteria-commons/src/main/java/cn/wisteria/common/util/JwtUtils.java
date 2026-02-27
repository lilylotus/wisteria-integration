package cn.wisteria.common.util;

import cn.wisteria.common.exception.JwtException;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.IncorrectClaimException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * Java可以使用JWT（JSON Web Token）工具来实现身份验证和授权功能。JWT是一种开放标准（RFC 7519），
 * 它定义了一种紧凑且自包含的方式来传输信息，通常用于在网络应用中传递用户身份信息。
 * <p>
 * 常用的JWT库包括jjwt、Nimbus JOSE + JWT和Auth0 JWT。
 * <p>
 * JWT 本质上就是一组字串，通过（.）切分成三个为 Base64 编码的部分：
 * Header : 描述 JWT 的元数据，定义了生成签名的算法以及 Token 的类型。
 * Payload : 用来存放实际需要传递的数据
 * Signature（签名）：服务器通过 Payload、Header 和一个密钥(Secret)使用 Header 里面指定的签名算法（默认是 HMAC SHA256）生成。
 * JWT 通常是这样的：xxxxx.yyyyy.zzzzz
 * <p>
 * 常见的注册声明：
 * iss（issuer）：JWT 签发方。
 * iat（issued at time）：JWT 签发时间。
 * sub（subject）：JWT 主题。
 * aud（audience）：JWT 接收方。
 * exp（expiration time）：JWT 的过期时间。
 * nbf（not before time）：JWT 生效时间，早于该定义的时间的 JWT 不能被接受处理。
 * jti（JWT ID）：JWT 唯一标识。
 * <p>
 * <a href="https://jwt.io/">jwt 验证网址</a>
 * <a href="https://datatracker.ietf.org/doc/html/rfc7519">jwt规范文档</a>
 *
 * @see JwtsUtils
 * @see JwtJose4jUtils
 */
public class JwtUtils {

    private static final String JWT_SECRET = System.getProperty("jwt-secret", "jwt-secret");
    private static final ZoneOffset ZONE_OFFSET = ZoneOffset.of("+8");

    public static final String JWT_CLAIM_ID = "id";
    public static final String JWT_CLAIM_NAME = "name";


    private JwtUtils() {
    }

    public static String createJwtToken(String userId, String userName, Map<String, Object> payloadClaims) {
        JWTCreator.Builder builder = JWT.create();
        builder.withPayload(payloadClaims);

        builder.withClaim(JWT_CLAIM_ID, userId);
        builder.withClaim(JWT_CLAIM_NAME, userName);

        // iss（issuer）：JWT 签发方
        builder.withIssuer("yzx");
        // iat（issued at time）：JWT 签发时间
        builder.withIssuedAt(new Date());
        // sub（subject）：JWT 主题
        builder.withSubject("jwt");
        // aud（audience）：JWT 接收方
        builder.withAudience("all");
        // exp（expiration time）：JWT 的过期时间
        builder.withExpiresAt(LocalDateTime.now().plusHours(2L).toInstant(ZONE_OFFSET));
        // nbf（not before time）：JWT 生效时间
        builder.withNotBefore(LocalDateTime.now().minusMinutes(2L).toInstant(ZONE_OFFSET));
        // jti（JWT ID）：JWT 唯一标识
        builder.withJWTId(UUID.randomUUID().toString().replace("-", ""));

        return builder.sign(Algorithm.HMAC256(JWT_SECRET));
    }

    public static DecodedJWT verifyJwt(String jwtToken) {
        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(JWT_SECRET)).withIssuer("yzx").build();
            return verifier.verify(jwtToken);
        } catch (TokenExpiredException e) {
            throw new JwtException("token已失效");
        } catch (IncorrectClaimException e) {
            throw new JwtException("token验证指定声明不正确");
        } catch (SignatureVerificationException e) {
            throw new JwtException("token签名验证失败");
        } catch (Exception e) {
            throw new JwtException("token解析异常", e);
        }
    }

    public static String getJwtClaim(DecodedJWT jwt, String key) {
        return jwt.getClaim(key).asString();
    }

}

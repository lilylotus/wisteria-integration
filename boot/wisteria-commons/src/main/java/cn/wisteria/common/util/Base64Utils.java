package cn.wisteria.common.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;

public class Base64Utils {

    public static String encode(String text) {
        return StringUtils.isBlank(text) ? null : Base64.encodeBase64String(text.getBytes(StandardCharsets.UTF_8));
    }

    public static String decode(String encode) {
        return StringUtils.isBlank(encode) ? null : new String(Base64.decodeBase64(encode), StandardCharsets.UTF_8);
    }

}

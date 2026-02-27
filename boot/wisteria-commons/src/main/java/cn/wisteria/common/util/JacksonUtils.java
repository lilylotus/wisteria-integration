package cn.wisteria.common.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * json 工具类
 */
public class JacksonUtils {

    static ObjectMapper mapper = new ObjectMapper();
    public static final String DATE_TIME = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE = "yyyy-MM-dd";
    public static final String TIME = "HH:mm:ss";

    public static final TypeReference<List<String>> LIST_STRING_REFERENCE = new TypeReference<>() {
    };

    public static final TypeReference<Map<String, String>> MAP_STRING_REFERENCE = new TypeReference<>() {
    };

    public static final TypeReference<Map<String, Object>> MAP_OBJECT_REFERENCE = new TypeReference<>() {
    };

    public static final TypeReference<List<Map<String, String>>> LIST_MAP_STRING_REFERENCE = new TypeReference<>() {
    };

    public static final TypeReference<List<Map<String, Object>>> LIST_MAP_OBJECT_REFERENCE = new TypeReference<>() {
    };

    static {
        creatOrInitObjectMapper(mapper);
    }

    private JacksonUtils() {
    }

    public static ObjectMapper creatOrInitObjectMapper(ObjectMapper mapper) {
        if (null == mapper) {
            mapper = new ObjectMapper();
        }
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_TIME);
        JavaTimeModule timeModule = new JavaTimeModule();

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_TIME);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(DATE);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(TIME);

        timeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
        timeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter));
        timeModule.addDeserializer(LocalDateTime.class, new MultiFormatLocalDateTimeDeserializer());
        timeModule.addDeserializer(LocalDate.class, new MultiFormatLocalDateDeserializer());
//        timeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));
//        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));
        timeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));

        mapper.setDateFormat(dateFormat);
        mapper.registerModule(timeModule);
        mapper.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));

        return mapper;
    }

    /**
     * Object to json string.
     *
     * @param obj obj
     * @return json string
     * @throws JacksonSerializationException if transfer failed
     */
    public static String toJson(Object obj) {
        if (null == obj) {
            return null;
        }
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new JacksonSerializationException(obj.getClass(), e);
        }
    }

    /**
     * Object to json string byte array.
     *
     * @param obj obj
     * @return json string byte array
     * @throws JacksonSerializationException if transfer failed
     */
    public static byte[] toJsonBytes(Object obj) {
        try {
            return mapper.writeValueAsBytes(obj);
        } catch (JsonProcessingException e) {
            throw new JacksonSerializationException(obj.getClass(), e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param json json string
     * @param cls  class of object
     * @param <T>  General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(byte[] json, Class<T> cls) {
        try {
            return mapper.readValue(json, cls);
        } catch (Exception e) {
            throw new JacksonSerializationException(cls, e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param json json string
     * @param cls  {@link Type} of object
     * @param <T>  General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(byte[] json, Type cls) {
        try {
            return mapper.readValue(json, mapper.constructType(cls));
        } catch (Exception e) {
            throw new JacksonSerializationException(e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param inputStream json string input stream
     * @param cls         class of object
     * @param <T>         General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(InputStream inputStream, Class<T> cls) {
        try {
            return mapper.readValue(inputStream, cls);
        } catch (IOException e) {
            throw new JacksonSerializationException(e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param json          json string byte array
     * @param typeReference {@link TypeReference} of object
     * @param <T>           General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(byte[] json, TypeReference<T> typeReference) {
        try {
            return mapper.readValue(json, typeReference);
        } catch (Exception e) {
            throw new JacksonSerializationException(e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param json json string
     * @param cls  class of object
     * @param <T>  General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(String json, Class<T> cls) {
        try {
            return mapper.readValue(json, cls);
        } catch (IOException e) {
            throw new JacksonSerializationException(cls, e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param json json string
     * @param type {@link Type} of object
     * @param <T>  General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(String json, Type type) {
        try {
            return mapper.readValue(json, mapper.constructType(type));
        } catch (IOException e) {
            throw new JacksonSerializationException(e);
        }
    }

    /**
     * Json string deserialize to Object.
     *
     * @param json          json string
     * @param typeReference {@link TypeReference} of object
     * @param <T>           General type
     * @return object
     * @throws JacksonSerializationException if deserialize failed
     */
    public static <T> T toObj(String json, TypeReference<T> typeReference) {
        try {
            return mapper.readValue(json, typeReference);
        } catch (IOException e) {
            throw new JacksonSerializationException(typeReference.getClass(), e);
        }
    }


    /**
     * convert origin value to specific type value
     *
     * @param fromObj origin object value
     * @param toType  to object type
     * @param <T>     specific type
     * @return specific type value
     */
    public static <T> T convert(Object fromObj, Class<T> toType) {
        try {
            return mapper.convertValue(fromObj, toType);
        } catch (IllegalArgumentException ex) {
            throw new JacksonSerializationException(toType, ex);
        }
    }

    public static <T> T convert(Object fromObj, TypeReference<T> toValueTypeRef) {
        try {
            return mapper.convertValue(fromObj, toValueTypeRef);
        } catch (IllegalArgumentException ex) {
            throw new JacksonSerializationException(toValueTypeRef.getClass(), ex);
        }
    }

    public static <T> T convert(Object fromObj, JavaType toValueType) {
        try {
            return mapper.convertValue(fromObj, toValueType);
        } catch (IllegalArgumentException ex) {
            throw new JacksonSerializationException(ex);
        }
    }

    static class JacksonSerializationException extends RuntimeException {

        private static final long serialVersionUID = -3146001029476303091L;

        private static final String DEFAULT_MSG = "Jackson serialize failed. ";

        private static final String MSG_FOR_SPECIFIED_CLASS = "Jackson serialize for class [%s] failed. ";

        private final Class<?> serializedClass;

        public JacksonSerializationException() {
            super(DEFAULT_MSG);
            this.serializedClass = null;
        }

        public JacksonSerializationException(Class<?> serializedClass) {
            super(String.format(MSG_FOR_SPECIFIED_CLASS, serializedClass.getName()));
            this.serializedClass = serializedClass;
        }

        public JacksonSerializationException(Throwable throwable) {
            super(DEFAULT_MSG, throwable);
            this.serializedClass = null;
        }

        public JacksonSerializationException(Class<?> serializedClass, Throwable throwable) {
            super(String.format(MSG_FOR_SPECIFIED_CLASS, serializedClass.getName()), throwable);
            this.serializedClass = serializedClass;
        }

        public Class<?> getSerializedClass() {
            return serializedClass;
        }
    }

    static class DateTimeFormatterHolder {

        private DateTimeFormatterHolder() {
        }

        static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern(DATE_TIME),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
        );

        static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern(DATE),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ISO_LOCAL_DATE
        );

        public static LocalDateTime localDateTimeParse(String text) {
            if (StringUtils.isBlank(text)) {
                return null;
            }
            if (!(text.contains(" ") || text.contains("T") || text.contains("t"))) {
                return null;
            }
            // 转换为 LocalDateTime 格式
            for (DateTimeFormatter tf : DATE_TIME_FORMATTERS) {
                try {
                    return LocalDateTime.parse(text, tf);
                } catch (Exception ex) {
                    // ignore
                }
            }
            return null;
        }

        public static LocalDate localDateParse(String text) {
            if (StringUtils.isBlank(text) || text.contains(" ") || text.contains("T") || text.contains("t")) {
                return null;
            }
            // LocalDate 转 LocalDateTime
            for (DateTimeFormatter df : DATE_FORMATTERS) {
                try {
                    return LocalDate.parse(text, df);
                } catch (Exception ex) {
                    // ignore
                }
            }
            return null;
        }
    }

    static class MultiFormatLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

        @Override
        public LocalDateTime deserialize(JsonParser jp, DeserializationContext deserializationContext) throws IOException {
            String text = jp.getText().trim();
            if (StringUtils.isBlank(text)) {
                return null;
            }
            // 转换为 LocalDateTime 格式
            LocalDateTime result = DateTimeFormatterHolder.localDateTimeParse(text);
            if (null == result) {
                LocalDate localDate = DateTimeFormatterHolder.localDateParse(text);
                if (null != localDate) {
                    // LocalDate 转 LocalDateTime
                    result = localDate.atStartOfDay();
                }
            }
            if (null == result) {
                throw new InvalidFormatException(jp, "反序列化 [" + text + "] 为 LocalDateTime 格式错误", text, LocalDateTime.class);
            }
            return result;
        }

    }

    static class MultiFormatLocalDateDeserializer extends JsonDeserializer<LocalDate> {

        @Override
        public LocalDate deserialize(JsonParser jp, DeserializationContext deserializationContext) throws IOException {
            String text = jp.getText().trim();
            if (StringUtils.isBlank(text)) {
                return null;
            }
            LocalDate result = DateTimeFormatterHolder.localDateParse(text);
            if (null == result) {
                LocalDateTime local = DateTimeFormatterHolder.localDateTimeParse(text);
                if (null != local) {
                    result = local.toLocalDate();
                }
            }
            if (null == result) {
                throw new InvalidFormatException(jp, "反序列化 [" + text + "] 为 LocalDate 格式错误", text, LocalDate.class);
            }
            return result;
        }

    }

}

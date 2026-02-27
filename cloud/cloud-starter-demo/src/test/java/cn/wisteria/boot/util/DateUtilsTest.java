package cn.wisteria.boot.util;

import cn.wisteria.common.util.JacksonUtils;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class DateUtilsTest {

    @Test
    void testParse() {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(JacksonUtils.DATE_TIME);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(JacksonUtils.DATE);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(JacksonUtils.TIME);

        String dateTimeText = "2025-10-28 18:30:33";
        String dateText = "2025-10-28";

        LocalDateTime result = LocalDateTime.parse(dateText, dateTimeFormatter);
        System.out.println(result);

    }

}

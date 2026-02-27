package cn.wisteria.boot.feign;

import cn.wisteria.common.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OpenFeignMetricsThreadLocal {

    private static final Logger log = LoggerFactory.getLogger(OpenFeignMetricsThreadLocal.class);

    static final ThreadLocal<Pair<String, Long>> METRICS_RECORD = new ThreadLocal<>();

    private OpenFeignMetricsThreadLocal() {
    }

    public static void setRecordTime(String key, Long value) {
        remove();
        METRICS_RECORD.set(new Pair<>(key, value));
    }

    public static void remove() {
        METRICS_RECORD.remove();
    }

    public static void logRecordTime(Logger logger) {
        Pair<String, Long> pair = METRICS_RECORD.get();
        remove();
        if (null == logger) {
            logger = log;
        }
        if (null != pair) {
            logger.info("feign [{}] duration [{}]ms", pair.getKey(), (System.currentTimeMillis() - pair.getValue()));
        }
    }

}

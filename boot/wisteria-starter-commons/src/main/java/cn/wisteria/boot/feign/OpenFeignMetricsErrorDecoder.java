package cn.wisteria.boot.feign;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OpenFeignMetricsErrorDecoder implements ErrorDecoder {

    private static final Logger log = LoggerFactory.getLogger(OpenFeignMetricsErrorDecoder.class);

    private final ErrorDecoder decoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        OpenFeignMetricsThreadLocal.logRecordTime(log);
        return decoder.decode(methodKey, response);
    }

}

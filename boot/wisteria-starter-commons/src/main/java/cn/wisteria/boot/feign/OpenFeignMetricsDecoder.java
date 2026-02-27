package cn.wisteria.boot.feign;

import feign.FeignException;
import feign.Response;
import feign.codec.DecodeException;
import feign.codec.Decoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.support.ResponseEntityDecoder;

import java.io.IOException;
import java.lang.reflect.Type;

public class OpenFeignMetricsDecoder implements Decoder {

    private static final Logger log = LoggerFactory.getLogger(OpenFeignMetricsDecoder.class);

    private final ResponseEntityDecoder decoder;

    public OpenFeignMetricsDecoder(ResponseEntityDecoder decoder) {
        this.decoder = decoder;
    }

    @Override
    public Object decode(Response response, Type type) throws IOException, DecodeException, FeignException {
        OpenFeignMetricsThreadLocal.logRecordTime(log);
        return decoder.decode(response, type);
    }

}

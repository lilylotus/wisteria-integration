package cn.wisteria.boot;

import cn.wisteria.boot.feign.OpenFeignMetricsDecoder;
import cn.wisteria.boot.feign.OpenFeignMetricsErrorDecoder;
import feign.codec.Decoder;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.openfeign.FeignClientsConfiguration;
import org.springframework.cloud.openfeign.support.HttpMessageConverterCustomizer;
import org.springframework.cloud.openfeign.support.ResponseEntityDecoder;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
//@Configuration(proxyBeanMethods = false)
@ServletComponentScan(basePackages = {"cn.wisteria.boot.filter"})
@ComponentScan(basePackages = {"cn.wisteria.boot.config", "cn.wisteria.boot.controller"})
public class WisteriaBootConfiguration {

    /**
     * {@link FeignClientsConfiguration#feignDecoder(ObjectProvider)}
     */
    @Bean
    public Decoder openFeignMetricsDecoder(ObjectProvider<HttpMessageConverterCustomizer> customizers,
                                           ObjectFactory<HttpMessageConverters> messageConverters) {
        ResponseEntityDecoder decoder = new ResponseEntityDecoder(new SpringDecoder(messageConverters, customizers));
        return new OpenFeignMetricsDecoder(decoder);
    }

    @Bean
    public ErrorDecoder openFeignMetricsErrorDecoder() {
        return new OpenFeignMetricsErrorDecoder();
    }

}

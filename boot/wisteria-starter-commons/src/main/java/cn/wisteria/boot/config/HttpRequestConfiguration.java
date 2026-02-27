package cn.wisteria.boot.config;

import cn.wisteria.boot.filter.RepeatableReadOnceRequestFilter;
import cn.wisteria.common.util.JacksonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
public class HttpRequestConfiguration {

    @Bean
    public ObjectMapper customeObjectMapper() {
        return JacksonUtils.creatOrInitObjectMapper(null);
    }

    @Bean
    public FilterRegistrationBean<RepeatableReadOnceRequestFilter> repeatableReadOnceRequestFilter() {
        FilterRegistrationBean<RepeatableReadOnceRequestFilter> registrationBean = new FilterRegistrationBean<>();

        registrationBean.setFilter(new RepeatableReadOnceRequestFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("RepeatableReadOnceRequestFilter");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);

        return registrationBean;
    }

}

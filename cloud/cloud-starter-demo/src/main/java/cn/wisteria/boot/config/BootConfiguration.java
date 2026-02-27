package cn.wisteria.boot.config;

import cn.wisteria.boot.nacos.NacosDiscoveryShutdownListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class BootConfiguration {

    @Bean
    public NacosDiscoveryShutdownListener NacosDiscoveryShutdownListener() {
        return new NacosDiscoveryShutdownListener();
    }

}

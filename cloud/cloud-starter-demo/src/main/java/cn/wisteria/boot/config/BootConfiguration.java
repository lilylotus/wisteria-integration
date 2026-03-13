package cn.wisteria.boot.config;

import cn.wisteria.boot.properties.BootProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(BootProperties.class)
public class BootConfiguration {

}

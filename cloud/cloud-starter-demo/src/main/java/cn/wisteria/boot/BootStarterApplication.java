package cn.wisteria.boot;

import cn.wisteria.boot.properties.BootProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;

@EnableFeignClients
@SpringBootApplication
@ServletComponentScan(basePackages = "cn.wisteria.boot.filter")
@MapperScan(basePackages = {"cn.wisteria.boot.mybatis.mapper", "cn.wisteria.boot.mybatis.plus.mapper"})
public class BootStarterApplication {

    public static void main(String[] args) {
//        System.setProperty("logging.level.com.alibaba.cloud.nacos.discovery.NacosWatch", "OFF");
//        System.setProperty("logging.level.org.springframework.beans.factory.support.DisposableBeanAdapter", "ERROR");
        ConfigurableApplicationContext ctx = SpringApplication.run(BootStarterApplication.class, args);
        BootProperties bootProperties = ctx.getBean(BootProperties.class);
        System.out.println(bootProperties);
    }

}

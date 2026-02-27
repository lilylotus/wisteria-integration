package cn.wisteria.resilience4j;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@EnableFeignClients
@SpringBootApplication
public class CloudResilience4jApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudResilience4jApplication.class, args);
    }

}

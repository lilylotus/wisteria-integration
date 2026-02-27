package cn.wisteria.boot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfiguration {

    @Bean
    public OpenAPI springDocOpenAPI() {
        Info info = new Info().title("SpringDoc示例API文档").version("v0.0.1").description("SpringDoc示例API文档描述");
        return new OpenAPI().info(info);
    }

}

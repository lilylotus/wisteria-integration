package cn.wisteria.boot.config;

import org.hibernate.validator.HibernateValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.validation.Validation;
import javax.validation.Validator;

@Configuration(proxyBeanMethods = false)
public class ValidatedConfiguration {

    @Bean
    public Validator validator() {
        // 校验快速失败
        return Validation.byProvider(HibernateValidator.class)
            .configure()
            .failFast(true)
            .buildValidatorFactory()
            .getValidator();
    }

}

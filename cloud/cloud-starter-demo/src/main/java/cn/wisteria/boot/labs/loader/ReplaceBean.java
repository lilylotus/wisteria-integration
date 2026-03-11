package cn.wisteria.boot.labs.loader;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ReplaceBean {

    /**
     * 替换的 Bean 名称
     */
    String beanName() default "";

    /**
     * 替换 Bean 的类接口
     */
    String beanInterface() default "";

    /**
     * 替换 Bean 的类
     */
    String beanClass() default "";

}

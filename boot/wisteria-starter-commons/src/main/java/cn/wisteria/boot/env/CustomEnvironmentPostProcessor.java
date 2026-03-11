package cn.wisteria.boot.env;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.boot.logging.DeferredLog;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.util.Properties;

public class CustomEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private final DeferredLog log = new DeferredLog();

    /**
     * // Since Spring Boot 2.4
     * private final Log log;
     * public CustomLoaderEnvironmentPostProcessor(DeferredLogFactory logFactory) {
     * log = logFactory.getLog(CustomLoaderEnvironmentPostProcessor.class);
     * }
     */

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // 日志输出
        application.addInitializers(ctx -> log.replayTo(CustomEnvironmentPostProcessor.class));
        /*for (PropertySource<?> source : environment.getPropertySources()) {
            String name = source.getName();
            if (ConfigurableApplicationContext.SYSTEM_PROPERTIES_BEAN_NAME.equals(name)) {
                // cloud nacos discovery 2021.1 -> UT015023: This Context has been already destroyed 关闭日志
                Properties sourceProperties = (Properties) source.getSource();
                sourceProperties.setProperty("logging.level.com.alibaba.cloud.nacos.discovery.NacosWatch", "OFF");
                sourceProperties.setProperty("logging.level.org.springframework.beans.factory.support.DisposableBeanAdapter", "ERROR");
                log.info("Block Cloud Nacos Discovery 2021.1 shutdown error record log.");
                break;
            }
        }*/
    }

    /**
     * 避免反射异常提示
     * WARNING: An illegal reflective access operation has occurred
     * WARNING: Illegal reflective access by org.springframework.cglib.core.ReflectUtils (file:/C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/org.springframework/spring-core/5.2.15.RELEASE/7166224f67f657582f61cec48ab9ece7904b5c87/spring-core-5.2.15.RELEASE.jar) to method java.lang.ClassLoader.defineClass(java.lang.String,byte[],int,int,java.security.ProtectionDomain)
     * WARNING: Please consider reporting this to the maintainers of org.springframework.cglib.core.ReflectUtils
     * WARNING: Use --illegal-access=warn to enable warnings of further illegal reflective access operations
     * WARNING: All illegal access operations will be denied in a future release
     */
    @SuppressWarnings("uncheck")
    public void disableReflectionWarning() {
        try {
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Unsafe unsafe = (Unsafe) theUnsafe.get(null);
            Class<?> cls = Class.forName("jdk.internal.module.IllegalAccessLogger");
            Field logger = cls.getDeclaredField("logger");
            unsafe.putObjectVolatile(cls, unsafe.staticFieldOffset(logger), null);
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

}

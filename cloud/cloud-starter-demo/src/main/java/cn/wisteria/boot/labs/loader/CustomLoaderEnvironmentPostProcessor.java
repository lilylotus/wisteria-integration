package cn.wisteria.boot.labs.loader;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.boot.logging.DeferredLog;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import sun.misc.Unsafe;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Iterator;

public class CustomLoaderEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private final DeferredLog log = new DeferredLog();

    private ClassLoader originClassLoader;

    private ClassLoader customClassLoader;

    /**
        // Since Spring Boot 2.4
        private final Log log;
        public CustomLoaderEnvironmentPostProcessor(DeferredLogFactory logFactory) {
            log = logFactory.getLog(CustomLoaderEnvironmentPostProcessor.class);
        }
    */
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // 日志输出
        application.addInitializers(ctx -> log.replayTo(CustomLoaderEnvironmentPostProcessor.class));
        Iterator<PropertySource<?>> it = environment.getPropertySources().iterator();
        boolean notLoadApplication = true;
        while (it.hasNext()) {
            PropertySource<?> source = it.next();
            String name = source.getName();
            if (name.contains("application.yml") || name.contains("application.properties")) {
                notLoadApplication = false;
                break;
            }
        }
        if (notLoadApplication) {
            return;
        }

        log.info("custom loader environment post processor started");
        String classDir = environment.getProperty("custom.loader.classDir", String.class, "extendClassDir");
        String jarDir = environment.getProperty("custom.loader.jarDir", String.class, "extendJarDir");
        log.info("custom loader class dir [" + classDir + "] jar dir [" + jarDir + "]");
        URL[] urls = null;
        try {
            File jarDirFile = new File(jarDir);
            if (jarDirFile.exists() && jarDirFile.isDirectory()) {
                File[] jarFiles = jarDirFile.listFiles((d, name) -> name.endsWith(".jar"));
                if (jarFiles != null && jarFiles.length > 0) {
                    urls = new URL[jarFiles.length];
                    for (int i = 0; i < jarFiles.length; i++) {
                        urls[i] = jarFiles[i].toURI().toURL();
                    }
                }
            }
        } catch (Exception e) {
            log.error("custom loader scan jar file failed [" + jarDir + "]", e);
        }
        if (null != urls) {
            originClassLoader = Thread.currentThread().getContextClassLoader();
            customClassLoader = new CustomJarClassLoader(urls, originClassLoader);
            log.info("origin ClassLoader [" + originClassLoader + "] customClassLoader [" + customClassLoader + "]");
            //disableReflectionWarning();
            Thread.currentThread().setContextClassLoader(customClassLoader);
        }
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

package cn.wisteria.boot.config;

import cn.wisteria.common.util.MDCUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@EnableAsync
@EnableScheduling
@Configuration(proxyBeanMethods = false)
public class AsyncConfiguration {

    @Bean
    public Executor customAsyncTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("CustomAsync-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setTaskDecorator(new TraceTaskDecorator());
        executor.initialize();
        return executor;
    }

    public static class TraceTaskDecorator implements TaskDecorator {
        @Override
        public Runnable decorate(Runnable runnable) {
            final Map<String, String> contextMap = MDCUtils.getCopyOfContextMap();
            return () -> {
                try {
                    if (contextMap != null) {
                        MDCUtils.setContextMap(contextMap);
                    }
                    runnable.run();
                } finally {
                    MDCUtils.clearMdc();
                }
            };
        }
    }

}

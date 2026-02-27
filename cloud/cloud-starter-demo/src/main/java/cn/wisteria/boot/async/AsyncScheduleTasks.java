package cn.wisteria.boot.async;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AsyncScheduleTasks {

    private static final Logger log = LoggerFactory.getLogger(AsyncScheduleTasks.class);

    //@Async("customAsyncTaskExecutor")
    //@Scheduled(initialDelay = 10000L, fixedDelay = 10000L)
    public void scheduleExecuteService() {
        // fixedDelay : 固定延迟执行（上一次执行完后延迟 10 秒）
        log.info("schedule execute service fixedDelay");
    }

}

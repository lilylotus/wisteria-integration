package cn.wisteria.common.util;

import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolUtils {

    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(4, 8, 60L, TimeUnit.SECONDS,
        new LinkedBlockingDeque<>(2048), r -> new Thread(r, "ThreadCommonPool"));

    private ThreadPoolUtils() {
    }

    public static void exec(Runnable task) {
        if (null == task) {
            return;
        }
        executor.execute(MDCUtils.wrapRunnable(task));
    }

}

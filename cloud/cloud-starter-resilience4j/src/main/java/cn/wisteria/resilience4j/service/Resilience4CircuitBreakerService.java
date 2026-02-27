package cn.wisteria.resilience4j.service;

import cn.wisteria.resilience4j.dto.User;
import cn.wisteria.resilience4j.feign.BootDemoFeign;
import com.alibaba.nacos.common.utils.JacksonUtils;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class Resilience4CircuitBreakerService {

    private static final Logger log = LoggerFactory.getLogger(Resilience4CircuitBreakerService.class);

    @Autowired
    private BootDemoFeign bootDemoFeign;

    /**
     * 使用注解方式配置熔断器
     */
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserFallback")
    public User getUserById(Long userId) {
        log.info("调用用户服务获取用户信息: {}", userId);
        Map<String, Object> result = bootDemoFeign.randomError();
        User user = new User();
        user.setId(userId);
        user.setName(JacksonUtils.toJson(result));
        user.setEmail("joke@example.com");
        return user;
    }

    @RateLimiter(name = "RateLimiterService", fallbackMethod = "getUserFallback")
    public User rateLimiterService(Long userId) {
        log.info("调用用户服务获取用户信息: {}", userId);
        Map<String, Object> result = bootDemoFeign.ok();
        User user = new User();
        user.setId(userId);
        user.setName(JacksonUtils.toJson(result));
        user.setEmail("joke@example.com");
        return user;
    }

    @Retry(name = "RetryService", fallbackMethod = "getUserFallback")
    public User retryService(Long userId) {
        log.info("调用用户服务获取用户信息: {}", userId);
        Map<String, Object> result = bootDemoFeign.randomError();
        User user = new User();
        user.setId(userId);
        user.setName(JacksonUtils.toJson(result));
        user.setEmail("joke@example.com");
        return user;
    }

    @Bulkhead(name = "BulkheadService", type = Bulkhead.Type.THREADPOOL, fallbackMethod = "getUserFallback")
    public User bulkheadService(Long userId) {
        log.info("调用用户服务获取用户信息: {}", userId);
        Map<String, Object> result = bootDemoFeign.ok();
        User user = new User();
        user.setId(userId);
        user.setName(JacksonUtils.toJson(result));
        user.setEmail("joke@example.com");
        return user;
    }

    /**
     * 降级方法 - 必须与原方法相同的参数，并在最后添加异常参数
     */
    public User getUserFallback(Long userId, Exception e) {
        log.error("用户服务熔断降级，返回默认用户，userId: {}, 异常: {}", userId, e.getMessage(), e);

        // 返回默认用户或缓存数据
        User defaultUser = new User();
        defaultUser.setId(userId);
        defaultUser.setName("默认用户");
        defaultUser.setEmail(e.getMessage());

        return defaultUser;
    }

}

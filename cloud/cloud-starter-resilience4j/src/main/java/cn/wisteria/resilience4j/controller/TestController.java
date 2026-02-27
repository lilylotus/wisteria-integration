package cn.wisteria.resilience4j.controller;

import cn.wisteria.resilience4j.dto.User;
import cn.wisteria.resilience4j.service.Resilience4CircuitBreakerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    @Autowired
    private Resilience4CircuitBreakerService resilience4CircuitBreakerService;

    @GetMapping(value = {"/test/v5/ok"})
    public User ok() {
        return resilience4CircuitBreakerService.getUserById(1L);
    }

    @GetMapping(value = {"/test/rateLimiter"})
    public User rateLimiterService() {
        return resilience4CircuitBreakerService.rateLimiterService(1L);
    }

    @GetMapping(value = {"/test/retry"})
    public User retryService() {
        log.info("=============== retryService");
        return resilience4CircuitBreakerService.retryService(1L);
    }

    @GetMapping(value = {"/test/bulkhead"})
    public User bulkheadService() {
        log.info("=============== bulkheadService");
        return resilience4CircuitBreakerService.bulkheadService(1L);
    }

}

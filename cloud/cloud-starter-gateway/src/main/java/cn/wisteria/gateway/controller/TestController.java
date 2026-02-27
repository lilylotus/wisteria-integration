package cn.wisteria.gateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    @GetMapping(value = {"/test/ok"})
    public Map<String, Object> ok() {
        log.info("call /test/ok");
        Map<String, Object> result = new HashMap<>(8);
        result.put("message", "request success");
        result.put("code", 200);
        result.put("data", "ok");
        return result;
    }

}

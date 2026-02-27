package cn.wisteria.boot.controller;

import cn.wisteria.boot.dto.UserDto;
import cn.wisteria.boot.feign.DemoOpenFeign;
import cn.wisteria.common.model.RestResult;
import cn.wisteria.common.util.RestResultUtils;
import org.hibernate.validator.constraints.Length;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Validated
@RestController
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    @Autowired
    private DemoOpenFeign demoOpenFeign;

    @GetMapping(value = {"/test/ok"})
    public Map<String, Object> ok() {
        log.info("call /test/ok");
        Map<String, Object> result = new HashMap<>(8);
        result.put("message", "request success");
        result.put("code", 200);
        result.put("data", "ok");
        return result;
    }

    @GetMapping(value = {"/test/feign/ok"})
    public Map<String, Object> feignOk() {
        log.info("call /test/feign/ok");
        return demoOpenFeign.ok();
    }

    @GetMapping(value = {"/test/feign/404"})
    public Map<String, Object> feign404() {
        log.info("call /test/feign/404");
        return demoOpenFeign.test404();
    }

    @PostMapping(value = {"/test/validation"})
    public RestResult<UserDto> validationTest(@RequestBody @Validated UserDto userDto) {
        log.info("call /test/validation");
        return RestResultUtils.success(userDto);
    }

    @GetMapping(value = {"/test/validation/param"})
    public RestResult<String> validationParamTest(@RequestParam("param1")
                                                  @Validated @Length(max = 4, message = "param1参数不能长于4")
                                                  String param1) {
        log.info("call /test/validation/param {}", param1);
        return RestResultUtils.success(param1);
    }

}

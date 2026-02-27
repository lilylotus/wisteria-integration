package cn.wisteria.resilience4j.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@FeignClient(name = "BootDemo")
public interface BootDemoFeign {

    @GetMapping(value = {"/test/v5/ok"})
    Map<String, Object> ok();

    @GetMapping(value = {"/test/v5/random/error"})
    Map<String, Object> randomError();

}

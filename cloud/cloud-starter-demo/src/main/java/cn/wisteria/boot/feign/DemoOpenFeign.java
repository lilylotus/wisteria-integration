package cn.wisteria.boot.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@FeignClient(name = "BootDemo", configuration = OpenFeignMetricsInterceptor.class)
public interface DemoOpenFeign {

    @GetMapping(value = {"/test/v5/ok"})
    Map<String, Object> ok();

    @GetMapping(value = {"/test/v5/404"})
    Map<String, Object> test404();

}

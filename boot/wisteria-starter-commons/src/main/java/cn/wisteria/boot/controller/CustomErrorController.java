package cn.wisteria.boot.controller;

import cn.wisteria.common.model.RestResult;
import cn.wisteria.common.util.RestResultUtils;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class CustomErrorController implements ErrorController {

    private static final Logger log = LoggerFactory.getLogger(CustomErrorController.class);

    @RequestMapping("/error")
    public ResponseEntity<RestResult<String>> handleError(HttpServletRequest request) {
        Integer statusCode = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        String path = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        log.warn("访问路径: {}, 状态码: {}", path, statusCode);

        if (statusCode == HttpStatus.NOT_FOUND.value()) {
            RestResult<String> result = RestResultUtils.failed("不好意思，请求走丢了");
            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(RestResultUtils.failed("不好意思，服务器内部错误"),
            HttpStatus.INTERNAL_SERVER_ERROR);
    }

}

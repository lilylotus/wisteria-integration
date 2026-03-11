package cn.wisteria.boot.config;

import cn.wisteria.boot.feign.OpenFeignMetricsThreadLocal;
import cn.wisteria.common.model.RestResult;
import cn.wisteria.common.util.RestResultUtils;
import feign.FeignException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionAdviceConfiguration {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionAdviceConfiguration.class);

    /* 4xx 客户端异常 */

    /**
     * 请求参数校验失败异常
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<RestResult<String>> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException ex) {
        List<ObjectError> errorList = ex.getBindingResult().getAllErrors();
        StringBuilder sb = new StringBuilder(64);
        // ((FieldError) error).getField()
        errorList.forEach(error -> sb.append(error.getDefaultMessage()).append(" "));
        return ResponseEntity.badRequest().body(RestResultUtils.failed("请求参数校验失败 [" + sb + "]"));
    }

    @ExceptionHandler(value = ConstraintViolationException.class)
    public ResponseEntity<RestResult<String>> constraintViolationExceptionHandler(ConstraintViolationException ex) {
        StringBuilder sb = new StringBuilder(64);
        // c.getPropertyPath().toString()
        ex.getConstraintViolations().forEach(c -> sb.append(c.getMessage()).append(" "));
        return ResponseEntity.badRequest().body(RestResultUtils.failed("请求参数校验失败 [" + sb + "]"));
    }

    @ExceptionHandler(value = NoHandlerFoundException.class)
    public ResponseEntity<RestResult<String>> noHandlerFoundExceptionHandler(NoHandlerFoundException ex) {
        log.error("请求无处理器异常 [{}]", ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(RestResultUtils.failed("请求无处理器异常"));
    }

    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<RestResult<String>> httpMessageNotReadableExceptionHandler(HttpMessageNotReadableException ex) {
        log.error("请求参数中数据格式转换异常 [{}]", ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(RestResultUtils.failed("数据格式错误"));
    }

    /* 5xx 服务端异常 */

    @ExceptionHandler(value = FeignException.class)
    public ResponseEntity<RestResult<String>> feignExceptionHandler(FeignException e) {
        log.error("Feign请求异常 [{}]", e.getMessage());
        OpenFeignMetricsThreadLocal.logRecordTime(log);
        return ResponseEntity.internalServerError().body(RestResultUtils.failedInternal("服务调用异常"));
    }

    @ExceptionHandler(value = NullPointerException.class)
    public ResponseEntity<RestResult<String>> feignExceptionHandler(NullPointerException ex) {
        log.error("空指针异常", ex);
        return ResponseEntity.internalServerError().body(RestResultUtils.failedInternal("空指针异常"));
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<RestResult<String>> defaultExceptionHandler(Exception ex) {
        log.error("默认异常处理 [{}]", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(RestResultUtils.failedInternal("内部错误 [" + ex.getMessage() + "]"));
    }

}

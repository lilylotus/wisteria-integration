package cn.wisteria.boot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Tag 用于标识 controller
 * @Operation 用于标识方法
 * @Schema 用于标识实体类和实体类的属性
 * @ApiResponse 用于标识请求的响应
 * @Parameters 和 @Parameter 用于标识请求参数，@Parameter 的 name 需要和变量的命名一致，@Parameter 要放到函数形参前面
 */
@RestController
@Tag(name = "SpringDoc示例接口", description = "SpringDoc示例接口描述")
public class SpringDocTestController {

    @Getter
    @Setter
    @Schema(description = "用户")
    public static class SpringDocResult {
        @NotNull(message = "用户id不能为空")
        @Min(value = 0L, message = "用户id不能小于0")
        @Max(value = Long.MAX_VALUE, message = "用户id不能大于Long")
        @Schema(description = "用户ID", example = "123456")
        private Long id;

        @NotBlank(message = "用户名不能为空")
        @Schema(description = "用户名", example = "测试用户")
        private String username;

        @NotBlank(message = "密码不能为空")
        @Schema(description = "密码", example = "password")
        private String password;

        @NotBlank(message = "电话不能为空")
        @Schema(description = "电话", example = "13114485762")
        private String phone;

        @NotBlank(message = "个人介绍不能为空")
        @Schema(description = "个人介绍", example = "我是小测试")
        private String introduce;

        @NotNull(message = "所属部门不能ID为空")
        @Digits(integer = 10, fraction = 0, message = "所属部门ID需为整数")
        @Schema(description = "所属部门ID", example = "702986036522000384")
        private Long departmentId;
    }

    @Operation(summary = "Hello接口summary", description = "Hello接口接口description")
    @GetMapping("/springdoc/hello")
    public SpringDocResult hello() {
        return new SpringDocResult();
    }

    @Operation(summary = "创建接口", description = "创建接口描述")
    @PostMapping("/springdoc/create")
    @ApiResponse(description = "返回创建数据ID")
    public Long create(@Parameter(description = "创建接口数据", required = true) @Validated @RequestBody SpringDocResult data) {
        return System.currentTimeMillis();
    }

}

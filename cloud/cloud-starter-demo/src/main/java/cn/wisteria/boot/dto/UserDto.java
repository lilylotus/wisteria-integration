package cn.wisteria.boot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class UserDto {

    @NotNull(message = "id不能为空")
    private Integer id;

    @NotBlank(message = "用户名不能为空")
    @Length(max = 8, message = "用户名不能多于 8 个字符")
    private String name;

    private String mobile;

    private String idCard;

    @JsonProperty("user_address")
    private String address;

    private LocalDateTime createTime;

    private LocalDate updateTime;

}

package cn.wisteria.boot.properties;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ToString
@ConfigurationProperties(prefix = "boot.prefix")
public class BootProperties {

    private String prefix;

    private String name;

}


## 启动异常

### Nacos: No spring.config.import property has been defined

异常内容

```
No spring.config.import property has been defined

Action:

Add a spring.config.import=nacos: property to your configuration.
	If configuration is not required add spring.config.import=optional:nacos: instead.
	To disable this check, set spring.cloud.nacos.config.import-check.enabled=false.
```

解决方式

```yaml
# 需要在 application.yml 添加配置
spring:
  config:
    # 导入 Nacos 配置，最后 : 不可忽略
    import: 'nacos:'
```

在 Nacos 不用时忽略

```yaml
spring:
  config:
    # Nacos 不可用时忽略，最后 : 不可忽略
    import: 'optional:nacos:'
```

### Nacos: java.lang.IllegalArgumentException: dataId must be specified

异常内容

```
17:46:35.107 [main] ERROR org.springframework.boot.SpringApplication - Application run failed
java.lang.IllegalArgumentException: dataId must be specified
	at com.alibaba.cloud.nacos.configdata.NacosConfigDataLocationResolver.loadConfigDataResources(NacosConfigDataLocationResolver.java:168) ~[spring-alibaba-nacos-config-2025.0.0.0.jar:2025.0.0.0]
	at com.alibaba.cloud.nacos.configdata.NacosConfigDataLocationResolver.resolveProfileSpecific(NacosConfigDataLocationResolver.java:158) ~[spring-alibaba-nacos-config-2025.0.0.0.jar:2025.0.0.0]
```

解决方案

```yaml
spring:
  config:
    import: 'optional:nacos:application.yml'
```

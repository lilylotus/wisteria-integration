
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

[Spring Boot 3x 使用 Nacos 官方说明文档](https://nacos.io/docs/next/ecology/use-nacos-with-spring-boot3/)

```yaml
# 需要在 application.yml 添加配置
spring:
  config:
    # 导入 Nacos 配置，最后 : 不可忽略
    import: 'nacos:'
```

或者引入 `cloud bootstrap` 依赖

```groovy
implementation 'org.springframework.cloud:spring-cloud-starter-bootstrap'
```

在 Nacos 不用时忽略

```yaml
spring:
  config:
    # Nacos 不可用时忽略，最后 : 不可忽略
    import: 'optional:nacos:'
```

多个监听文件配置

```yaml
# 优先级：nacos (import 列表里面后面的配置优先级高） > 本地 (application.yml)
spring:
  application:
    name: BootStarter
  profiles:
    active: prod
  config:
    import:
      - optional:nacos:${spring.application.name}.yml
      - optional:nacos:${spring.application.name}-${spring.profiles.active}.yml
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

### Nacos: log4j2 打印日志异常

异常内容

```
NacosCloudVersion=2025.0.0.0 / SpringBoot 3.5.11

Please remove the `packages` attribute from your configuration file.
See https://logging.apache.org/log4j/2.x/faq.html#package-scanning for details.
Disconnected from the target VM, address: '127.0.0.1:13719', transport: 'socket'
```

解决方案


`Nacos cloud` 适配 `Log4j2` 使用的 `com.alibaba.nacos.logger.adapter.log4j2.Log4J2NacosLoggingAdapter` 加载的日志配置文件 `classpath:nacos-log4j2.xml`
就在当前 resource 目录下新建一个 `nacos-log4j2.xml` log4j2 日志配置文件

### Mybatis Plus 启动报错

异常内容

```
org.springframework.beans.factory.BeanDefinitionStoreException: Invalid bean definition with name 'batchTestMapper' defined in file [C:\space\coding\wisteria-integration\cloud\cloud-starter-demo\out\production\classes\cn\wisteria\boot\mybatis\mapper\BatchTestMapper.class]: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
	at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.getTypeForFactoryBean(AbstractAutowireCapableBeanFactory.java:864) ~[spring-beans-6.2.16.jar:6.2.16]
	at org.springframework.beans.factory.support.AbstractBeanFactory.getType(AbstractBeanFactory.java:744) ~[spring-beans-6.2.16.jar:6.2.16]
	at org.springframework.beans.factory.support.DefaultListableBeanFactory.findAnnotationOnBean(DefaultListableBeanFactory.java:818) ~[spring-beans-6.2.16.jar:6.2.16]
	at org.springframework.boot.sql.init.dependency.AnnotationDependsOnDatabaseInitializationDetector.detect(AnnotationDependsOnDatabaseInitializationDetector.java:36) ~[spring-boot-3.5.11.jar:3.5.11]
	at org.springframework.boot.sql.init.dependency.DatabaseInitializationDependencyConfigurer$DependsOnDatabaseInitializationPostProcessor.detectDependsOnInitializationBeanNames(DatabaseInitializationDependencyConfigurer.java:152) ~[spring-boot-3.5.11.jar:3.5.11]
```

解决方法

原因：MyBatis-Plus 3.5.15 及一下的 mybatis-spring 任然是老的 2.1.2 版本，导致和 Spring Boot 3.5.11 版本中
MapperFactoryBean 的 factoryBeanObjectType 属性仍是 String 类型。
Spring Boot 3.5.x 要求是 Class 类型，导致类型不匹配。

修改方法，使用 `implementation("com.baomidou:mybatis-plus-spring-boot3-starter:3.5.16")` 为 Spring Boot 3.x 适配版本

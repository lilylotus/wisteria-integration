
[OpenTelemetry JavaAgent下载链接](https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar)

[OTLP Exporter Configuration](https://opentelemetry.io/docs/languages/sdk-configuration/otlp-exporter/)

启动参数

```bash
java -javaagent:path/to/opentelemetry-javaagent.jar -Dotel.service.name=your-service-name -jar myapp.jar
# 或者
export JAVA_TOOL_OPTIONS="-javaagent:path/to/opentelemetry-javaagent.jar"
export OTEL_SERVICE_NAME="your-service-name"
java -jar myapp.jar
```

OTLP Exporter Configuration 

```bash
OTEL_EXPORTER_OTLP_PROTOCOL=grpc
OTEL_EXPORTER_OTLP_ENDPOINT=http://10.4.100.33:4317
```

推荐生产可观测流程

```
Spring Boot + OTEL Agent
        ↓
Agent Collector
        ↓
Gateway Collector
        ↓
---------------------------------
|  Tempo (trace via OTLP)      |
|  Prometheus (metrics scrape) |
|  Loki (logs via OTLP HTTP)   |
---------------------------------
        ↓
Grafana

```

```
Apps
  ↓
OTEL Agent（每主机）
  ↓
OTEL Gateway（可多副本）
  ↓
-----------------------------------
|  Tempo  |  Prometheus  |  Loki |
-----------------------------------
  ↓
              Grafana
```


Grafana dashboard 推荐

| 服务              | Dashboard ID | 名称                |
| ----------------- | ------------ | ------------------- |
| Spring Boot / JVM | 4701         | JVM (Micrometer)    |
| Tempo             | 18393        | Tempo Operational   |
| Loki              | 13639        | Loki Logs Dashboard |
| Prometheus        |              |                     |


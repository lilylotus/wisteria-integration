
推荐生产可观测流程

```
Spring Boot + OTEL Agent
        ↓
Agent Collector
        ↓
Gateway Collector
        ↓
Tempo (Trace)
Prometheus (Metrics)
Loki (Logs)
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

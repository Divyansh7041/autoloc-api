# AutoLoc — Application Monitoring

## Architecture

Spring Boot Actuator exposes health and application metrics. Micrometer's Prometheus registry converts observations into time series. Prometheus scrapes `/actuator/prometheus` every five seconds and Grafana reads Prometheus to visualize the application's behaviour.

## Chosen metrics

| Panel | PromQL | Interpretation |
| --- | --- | --- |
| JVM memory | `jvm_memory_used_bytes` | Bytes used by the JVM. |
| Process CPU usage | `process_cpu_usage` | Fraction of process CPU use. |
| HTTP requests per second | `sum(rate(http_server_requests_seconds_count[1m]))` | Recent traffic rate. |
| Live JVM threads | `jvm_threads_live_threads` | Number of live Java threads. |

Optional 95th-percentile HTTP response time requires histogram buckets: `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))`. Histogram collection is enabled through the extra `application.properties` snippet, but confirm availability in `/actuator/prometheus` before creating this optional panel.

## Local steps

1. Run Spring Boot on 8080; confirm `http://localhost:8080/actuator/health` responds.
2. From project root run `docker compose up -d`.
3. Open `http://localhost:9090/targets` and verify `autoloc-api` is UP.
4. Open `http://localhost:3000`, sign in to a new local Grafana instance (normally `admin` / `admin`), and replace the initial password.
5. Add Prometheus data source `http://prometheus:9090`, then create and save dashboard `AutoLoc — Application Monitoring` with at least four panels.
6. Generate repeated HTTP requests and inspect the last five minutes of metrics.

## Troubleshooting to record

If target shows DOWN: verify Spring Boot is running and accessible from Docker at `host.docker.internal:8080`. If Grafana cannot connect, use the Docker service name `prometheus` instead of `localhost`. If metrics are missing, confirm the exported metric names and widen the dashboard time range.

## Security limitations

The lab intentionally permits health and Prometheus endpoints unauthenticated. This is acceptable only for isolated local development; production environments should restrict them.

# Spring Boot and OpenTelemetry on Docker Desktop

A Java 25 / Spring Boot 4.2.0 example using Spring Boot's Micrometer and OpenTelemetry integration. The `/v1/room` endpoint produces an HTTP server trace, a child observation, metrics, and a trace-correlated log. OTLP/HTTP exports all three signals to the existing Collector; traces, metrics, and logs are visualized in the Aspire Dashboard UI.

The Collector must already be running in the `observability` namespace with OTLP/HTTP enabled on port 4318. The Aspire Dashboard (gRPC OTLP receiver on port 4317) displays telemetry in real-time. This is a local demo: all requests are sampled, metrics are exported every 10 seconds, and the debug exporter logs telemetry to stdout.

## Deploy to Docker Desktop Kubernetes

Requires Java 25, Maven, Docker Desktop Kubernetes, and kubectl. From this directory:

```sh
kubectl config use-context docker-desktop
export JAVA_HOME=$(/usr/libexec/java_home -v 25) # macOS
mvn verify
docker build -t spring-otel-demo:local .
kubectl apply -f k8s/application.yaml
kubectl rollout status deployment/spring-otel-demo -n observability
kubectl port-forward -n observability svc/spring-otel-demo 8080:8080
```

In another terminal:

```sh
curl http://localhost:8080/v1/room
curl http://localhost:8080/actuator/health
kubectl logs -n observability -l app=spring-otel-demo --tail=50
kubectl logs -n observability -l app.kubernetes.io/name=opentelemetry-collector --tail=200
```

Look for `spring-otel-demo`, the `room.show` span/metric and the `Returning available rooms` log in the Collector output. Export and batching are asynchronous, so allow a few seconds. Collector logs also contain its own telemetry. The app Service is cluster-internal; stop the port-forward with Ctrl+C. For updates, rebuild the image and run `kubectl rollout restart deployment/spring-otel-demo -n observability`.

## Run outside Kubernetes

For local development, use three terminals:

### Terminal 1: Port-Forward the Collector
```sh
kubectl port-forward -n observability svc/otel-collector-opentelemetry-collector 4318:4318
```

### Terminal 2: Port-Forward the Aspire Dashboard
```sh
kubectl port-forward -n observability svc/aspire-dashboard 18888:18888
```

Then open **http://localhost:18888** in your browser to view the Aspire Dashboard. You should see:
- **Resources**: `spring-otel-demo` service listed
- **Traces**: `room.show` spans with duration and status
- **Metrics**: HTTP requests, JVM memory, process metrics
- **Logs**: Application logs correlated with trace IDs

### Terminal 3: Run the Application
```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 25) # macOS
mvn spring-boot:run
```

The application defaults to `http://localhost:4318`; override `OTEL_EXPORTER_OTLP_ENDPOINT` for another OTLP/HTTP Collector. Spring Boot supports standard OTLP environment variables, including signal-specific endpoints.

### Generate Telemetry
In a 4th terminal, send test requests:
```sh
for i in {1..5}; do
  curl http://localhost:8080/v1/room
  sleep 1
done
```

Refresh the Aspire Dashboard to see traces, metrics, and logs appearing in real-time.

---

The OpenTelemetry Logback appender is currently an alpha dependency. The debug Collector logs can contain application data and should only be used for local development. For production, configure an appropriate backend, sampling, transport security, resource limits and log data policies.
# SpringWithOpenTelemetryKubernetes

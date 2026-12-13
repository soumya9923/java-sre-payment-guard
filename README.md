# java-sre-payment-guard

Spring Boot (Java 21) payment guard service deployed on a local Kubernetes (`kind`) cluster with Prometheus and Grafana observability.

## Project Structure
- `src/` — Spring Boot application source and resources
- `pom.xml` — Maven build configuration
- `Dockerfile` — Container image build definition
- `k8s/deployment.yaml` & `k8s/service.yaml` — Kubernetes manifests
- `monitoring/prometheus.yml` — Prometheus scrape configuration

## Running Locally & Monitoring
1. Port-forward the Kubernetes service:
kubectl port-forward svc/java-sre-payment-guard 8080:80
2. Start Prometheus (`prom-sre`) on `http://localhost:9090` scraping `/actuator/prometheus`.
3. Start Grafana (`grafana-sre`) on `http://localhost:3000`, add Prometheus as a data source, and query `up` or `jvm_memory_used_bytes{area="heap"}`.

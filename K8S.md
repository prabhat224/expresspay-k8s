# ExpressPay: Kubernetes notes

Everything in our services that matters for Docker and Kubernetes.

Status: **Done** = in the code and tested · **Added** = in a file, not yet tested · **Planned** = not written yet

Last updated: 2026-11-29

## 1. Progress

| Item | Status |
|---|---|
| Database schema and users (`db/01-schema.sql`, `db/02-users.sql`) | Done |
| merchant-service `pom.xml` | Done |
| merchant-service `application.yaml` | Done |
| merchant-service main class: starts and connects to MySQL | Done |
| merchant-service entities and repositories (checked against the schema at startup) | Done |
| merchant-service APIs, security and KMS | Planned |
| Dockerfiles | Planned |
| `kind` cluster and manifests | Planned |

## 2. Settings in the services

### merchant-service

| Setting | Value | Why it matters in Kubernetes | Status |
|---|---|---|---|
| `spring.application.name` | merchant-service | Name shown in logs; we will use the same name for the Service and Deployment | Added |
| `server.port` | `SERVER_PORT`, default 8081 | `containerPort` and Service `targetPort` | Done |
| `server.shutdown` | graceful | Requests finish when a Pod stops (`SIGTERM`). Wait is 30 s by default, and so is `terminationGracePeriodSeconds`, so these need tuning | Added |
| Health endpoints | only `health` exposed | Used by probes | Done |
| Liveness | `/actuator/health/liveness` | Failure restarts the container | Done |
| Readiness | `/actuator/health/readiness` (includes `db`) | Failure removes the Pod from the Service, without a restart | Done |
| `hikari.maximum-pool-size` | `DB_POOL_SIZE`, default 10 | Total connections = Pods × pool size. MySQL allows 151 by default | Added |
| `hikari.connection-timeout` | 3 s | Fail quickly when no connection is free | Added |
| `ddl-auto` | validate | Pods never change the schema; startup fails if code and tables differ | Added |

## 3. Environment variables

ConfigMap = ordinary settings. Secret = passwords and keys.

### merchant-service

| Variable | Default | Goes in |
|---|---|---|
| `SERVER_PORT` | 8081 | ConfigMap |
| `DB_URL` | MySQL on `localhost:3306/expresspay_v2` | ConfigMap |
| `DB_USERNAME` | merchant_svc | Secret |
| `DB_PASSWORD` | none (required) | Secret |
| `DB_POOL_SIZE` | 10 | ConfigMap |
| `ADMIN_USERNAME` | admin | Secret |
| `ADMIN_PASSWORD` | none (required) | Secret |
| `KMS_ENDPOINT` | http://localhost:8090 | ConfigMap |
| `KMS_REGION` | ap-south-1 | ConfigMap |
| `KMS_KEY_ID` | alias/expresspay-master | ConfigMap |

`localhost` inside a container means the container itself, so `DB_URL` and `KMS_ENDPOINT` must be overridden in Docker and Kubernetes.

## 4. To do before and during deployment

| Item | Concept | Status |
|---|---|---|
| Allow the health paths without a password in our own Spring Security setup (Spring's default allows them today) | Probes send no credentials | Planned |
| Dockerfile (JAR built by `spring-boot-maven-plugin`, Java 17) | Images and layers | Planned |
| `.dockerignore` (exclude `target/`, `.idea/`) | Build context | Planned |
| Choose a KMS emulator | Supporting service | Planned |
| Real database passwords instead of `change_me` | Secret | Planned |
| MySQL in the cluster, initialised from `db/` | StatefulSet, PersistentVolumeClaim | Planned |
| Deployment and Service per application | Replicas, service DNS | Planned |
| Startup, liveness and readiness probes | Self-healing; Java needs time to boot | Planned |
| CPU and memory requests and limits | Scheduling, JVM memory | Planned |
| Rolling updates | A new status or column needs backward compatibility | Planned |
| Ingress | One entry point; public versus internal URLs for the PG checkout page | Planned |
| NetworkPolicy | Restrict which Pods talk to each other | Planned |
| Autoscaling (HPA) and metrics | Scaling | Planned |
| Load test with k6 | Find maximum RPS | Planned |

## 5. Design decisions that affect scaling

| Decision | Effect |
|---|---|
| One shared MySQL database | Likely bottleneck and single point of failure |
| Order row lock during payment creation | Safe with many Pods; requests for one order wait in line |
| `notification_event` read with `FOR UPDATE SKIP LOCKED` | Several notification Pods can share the work |
| Gateway URLs in configuration | Set per environment through a ConfigMap |
| Services keep no session state | Any Pod can serve any request |

## 6. Lessons so far

| Seen | Lesson for Kubernetes |
|---|---|
| Wrongly indented YAML keys were silently ignored | Check indentation in manifests |
| Readiness includes `db`: with MySQL stopped (test server), readiness returned 503 and liveness 200 | A database outage should stop traffic, not restart Pods |
| A database user without grants stopped startup (error 1044) | In a Pod this appears as `CrashLoopBackOff`; read the logs for the first `Caused by` |


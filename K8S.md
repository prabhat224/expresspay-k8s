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
| merchant-service KMS client and data key service | Done |
| merchant-service onboarding APIs and admin security (tested on temporary MySQL and KMS) | Done |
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
| Allow the health paths without a password in our own Spring Security setup | Probes send no credentials | Done |
| Dockerfile (JAR built by `spring-boot-maven-plugin`, Java 17) | Images and layers | Planned |
| `.dockerignore` (exclude `target/`, `.idea/`) | Build context | Planned |
| Run the KMS emulator in Docker (see section 7) | Supporting service; needs persistent storage | Done |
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

## 7. KMS emulator

| Item | Value |
|---|---|
| Image | `nsmithuk/local-kms` (arm64; tested on this Mac). Local use only |
| Ports | 8080 in the container, published as `127.0.0.1:8090` on the Mac |
| Data | `/data`, kept in the Docker volume `expresspay-kms-data`. Losing it makes stored data keys unreadable |
| Region | `KMS_REGION=ap-south-1` |
| Master key | Alias `alias/expresspay-master`, created once |
| In Kubernetes (planned) | One replica with a PersistentVolumeClaim |

### Setup steps

Run each command on one line. Steps 2 and 3 are needed only once per volume.

**1. Start the container**

```bash
docker run -d --name expresspay-kms --restart unless-stopped -p 127.0.0.1:8090:8080 -e KMS_REGION=ap-south-1 -v expresspay-kms-data:/data nsmithuk/local-kms
```

| Option | Meaning |
|---|---|
| `-d` | Run in the background |
| `--name` | Name used to refer to the container |
| `--restart unless-stopped` | Restart with Docker unless stopped by hand |
| `-p 127.0.0.1:8090:8080` | Mac port 8090 to container port 8080, this Mac only |
| `-e` | Set an environment variable |
| `-v expresspay-kms-data:/data` | Keep `/data` in a volume |

**2. Create the master key**

```bash
KEY_ID=$(curl -s localhost:8090/ -H 'X-Amz-Target: TrentService.CreateKey' -H 'Content-Type: application/x-amz-json-1.1' -d '{"Description":"ExpressPay master key"}' | grep -o '"KeyId":"[^"]*"' | cut -d'"' -f4); echo $KEY_ID
```

**3. Create the alias** (same terminal as step 2)

```bash
curl -i localhost:8090/ -H 'X-Amz-Target: TrentService.CreateAlias' -H 'Content-Type: application/x-amz-json-1.1' -d "{\"AliasName\":\"alias/expresspay-master\",\"TargetKeyId\":\"$KEY_ID\"}"
```

**4. Check**

```bash
docker ps --filter name=expresspay-kms
docker logs expresspay-kms
curl -s localhost:8090/ -H 'X-Amz-Target: TrentService.ListAliases' -H 'Content-Type: application/x-amz-json-1.1' -d '{}'
```

### Everyday commands

| Command | Does |
|---|---|
| `docker stop expresspay-kms` | Stop the container |
| `docker start expresspay-kms` | Start it again |
| `docker rm -f expresspay-kms` | Delete the container; the volume and keys remain |
| `docker volume inspect expresspay-kms-data` | Show volume details |
| `docker run --rm -v expresspay-kms-data:/d:ro alpine ls -la /d` | List the volume's files, read-only |

**Never run** `docker volume rm expresspay-kms-data` unless you want to lose the master key.

### Container and volume

| | Container | Volume |
|---|---|---|
| What | A running program with its own filesystem | Storage managed by Docker |
| After `docker rm` | Its files are deleted | Remains |
| Kubernetes counterpart | Container in a Pod | PersistentVolumeClaim |

On macOS, volumes live inside Docker's Linux virtual machine. This emulator stores its data as LevelDB files (a key-value store).

### Problem seen

| Error | Cause and fix |
|---|---|
| `invalid reference format`, then `command not found: --name` | Spaces after `\` broke a multi-line command. Run it as one line |

### How the KMS settings are mapped

Environment variable → `application.yaml` → Java (`config/KmsProperties.java`, prefix `app.kms`)

| Environment variable | YAML key | Java | Default (Mac) | In Kubernetes (planned, ConfigMap) |
|---|---|---|---|---|
| `KMS_ENDPOINT` | `app.kms.endpoint` | `endpoint()` | `http://localhost:8090` | `http://kms:8080` (the KMS Service) |
| `KMS_REGION` | `app.kms.region` | `region()` | `ap-south-1` | `ap-south-1` |
| `KMS_KEY_ID` | `app.kms.key-id` | `keyId()` | `alias/expresspay-master` | `alias/expresspay-master` |

- YAML `key-id` binds to Java `keyId`.
- The emulator's region (`-e KMS_REGION` on the container) should match the app's region.
- Port 8090 exists only on the Mac. Inside a container network the emulator listens on 8080.
- With an endpoint set, the app uses dummy credentials. For real AWS KMS the endpoint is left empty and real credentials are used.

## 8. merchant-service at runtime

| Item | Detail | Why it matters in Kubernetes |
|---|---|---|
| Needs to start | MySQL, `DB_PASSWORD`, `ADMIN_PASSWORD` | A missing variable or database stops startup |
| Needs per request | KMS, only for onboarding | KMS down: onboarding returns 500, other APIs keep working. KMS is not part of readiness |
| State | None kept in the app | Several replicas can run at once |
| Duplicate onboarding | Unique index on `merchant_id`, returns 409 | Safe when different Pods receive the same request |
| Admin password check | BCrypt, on every admin request | Uses noticeable CPU; relevant to CPU limits and load tests |

## 9. Run and test merchant-service on the Mac

### How the admin login is set

`ADMIN_USERNAME` / `ADMIN_PASSWORD` → `application.yaml` (`app.admin.*`) → `config/AdminProperties` → `config/SecurityConfig`

- Username defaults to `admin`. The password has no default and must be set.
- One admin user is created in memory at startup, with a BCrypt hash of the password. Nothing is stored in the database.
- `/api/v1/merchants/**` requires this login (HTTP Basic). Health endpoints are open. Everything else is denied.
- To change either value, set the variable and restart.
- In Kubernetes (planned): both come from a Secret.

### Start

MySQL must be running. Run these one at a time, in the same terminal.

```bash
cd ~/Desktop/expresspay-k8s/merchant-service
docker start expresspay-kms
read -s "DB_PASSWORD?merchant_svc password: " && export DB_PASSWORD
read -s "ADMIN_PASSWORD?Choose an admin password: " && export ADMIN_PASSWORD
./mvnw spring-boot:run
```

### Test

`curl` asks for the admin password. In Postman, use Authorization → Basic Auth.

```bash
curl -i localhost:8081/actuator/health/readiness
curl -i -u admin -H 'Content-Type: application/json' -d '{"merchantId":"amazon_in","merchantName":"Amazon India"}' localhost:8081/api/v1/merchants
curl -i -u admin localhost:8081/api/v1/merchants/amazon_in
curl -i -u admin -X PATCH -H 'Content-Type: application/json' -d '{"merchantName":"Amazon IN"}' localhost:8081/api/v1/merchants/amazon_in
curl -i -u admin -X POST localhost:8081/api/v1/merchants/amazon_in/keys
curl -i -u admin -X DELETE localhost:8081/api/v1/merchants/amazon_in/keys/KEY_PREFIX
```

An API key secret is returned only once, when the key is created. Do not save it in project files.

### Problems seen

| Symptom | Cause and fix |
|---|---|
| `401` | No Basic auth sent, or wrong username or password |
| `Unable to determine Dialect` at startup | The database connection failed. Read the earlier lines; check `DB_PASSWORD` |
| Error `1044` | The database user has no grants. Run `db/02-users.sql` |
| `409` | That `merchantId` already exists |


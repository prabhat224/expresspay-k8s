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
| merchant-service Dockerfile and container | Done |
| Dockerfiles for the other services | Planned |
| `kind` cluster | Done |
| merchant-service manifests | Done |
| Manifests for the other services | Planned |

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
| Dockerfile (JAR built by `spring-boot-maven-plugin`, Java 17) | Images and layers | Done |
| `.dockerignore` (exclude `target/`, `.idea/`) | Build context | Done |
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

## 10. merchant-service in Docker

Status: done. The image builds from the project files and the container runs with readiness UP.

| Item | Detail |
|---|---|
| Files | `merchant-service/Dockerfile`, `merchant-service/.dockerignore` |
| Build | Two stages: JDK 17 builds, JRE 17 runs |
| Layers | Dependencies are separate from application classes, so code changes rebuild little |
| User | UID 10001, not root |
| Network | `expresspay`; containers reach each other by name |
| MySQL (on the Mac) | `host.docker.internal:3306` |
| KMS (container) | `http://expresspay-kms:8080` |
| Passwords | `-e DB_PASSWORD -e ADMIN_PASSWORD` pass values from the shell; never written into the image |
| Stop | `docker stop` sends `SIGTERM`; graceful shutdown runs; exit code 143 is normal |

### Step by step

Outputs below were taken from this Mac. IDs, times and IP addresses will differ on another run.

#### What comes from where

| Item | Comes from |
|---|---|
| Image `merchant-service:0.1` | Built by you from `merchant-service/Dockerfile` |
| `eclipse-temurin:17-jdk`, `17-jre` | Downloaded from Docker Hub by the build |
| Java libraries | Downloaded by Maven during the build, listed in `pom.xml` |
| Port 8081 | `server.port` in `application.yaml` |
| Paths such as `/api/v1/merchants` | `MerchantController` |
| `DB_USERNAME` | Default `merchant_svc` in `application.yaml` |
| `DB_PASSWORD` | Typed by you; must match the MySQL user (`db/02-users.sql` creates the user) |
| `ADMIN_PASSWORD` | Chosen by you; used by `SecurityConfig` |
| `DB_URL`, `KMS_ENDPOINT` | Set by you in the terminal; override the YAML defaults |
| Name `expresspay-kms`, internal port 8080 | The KMS container (section 7) |
| `host.docker.internal` | Provided by Docker Desktop; means your Mac |
| Container IP addresses | Assigned by Docker |

#### Step 1: build the image

```bash
cd ~/Desktop/expresspay-k8s/merchant-service
docker build -t merchant-service:0.1 .
```

`-t` names and tags the image. `.` sends this folder (minus `.dockerignore` entries) to Docker.

```
[+] Building 4.5s (21/21) FINISHED
 => CACHED [build 5/8] RUN ./mvnw -B -q dependency:go-offline
 => CACHED [stage-1 4/7] COPY --from=build /build/extracted/dependenc
 => naming to docker.io/library/merchant-service:0.1
```

`CACHED` means the earlier result was reused. A first build without cache takes longer.

```bash
docker history merchant-service:0.1
```

```
0B       ENTRYPOINT ["java" "-jar" "app.jar"]
0B       USER 10001
41kB     COPY /build/extracted/application/ ./           <- our code
73.6MB   COPY /build/extracted/dependencies/ ./          <- libraries
41kB     RUN useradd --system --uid 10001 appuser
```

#### Step 2: create the network (once)

```bash
docker network create expresspay
```

Output: the network ID, for example `ffc7ffa88821...`

#### Step 3: connect the KMS container (once)

```bash
docker network connect expresspay expresspay-kms
```

No output means success.

#### Step 4: set the passwords

Run one at a time. Nothing is shown while typing.

```bash
read -s "DB_PASSWORD?merchant_svc password: " && export DB_PASSWORD
read -s "ADMIN_PASSWORD?Admin password: " && export ADMIN_PASSWORD
```

Check without displaying them:

```bash
[ -n "$DB_PASSWORD" ] && echo "DB set"; [ -n "$ADMIN_PASSWORD" ] && echo "ADMIN set"
MYSQL_PWD="$DB_PASSWORD" mysql -h 127.0.0.1 -u merchant_svc -e "SELECT CURRENT_USER();"
```

```
DB set
ADMIN set
+----------------+
| CURRENT_USER() |
+----------------+
| merchant_svc@% |
+----------------+
```

A `%` after the password prompt is zsh showing that the line had no newline.

#### Step 5: set the addresses

```bash
export DB_HOST=host.docker.internal:3306
export DB_OPTS='connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true'
export DB_URL="jdbc:mysql://$DB_HOST/expresspay_v2?$DB_OPTS"
export KMS_ENDPOINT=http://expresspay-kms:8080
```

No output. `DB_HOST` and `DB_OPTS` only help build `DB_URL`.

#### Step 6: run the container

```bash
opts=(-d --name merchant-service --network expresspay)
opts+=(-p 127.0.0.1:8081:8081)
opts+=(-e DB_URL -e DB_PASSWORD)
opts+=(-e ADMIN_PASSWORD -e KMS_ENDPOINT)
docker run $opts merchant-service:0.1
```

| Part | Meaning |
|---|---|
| `-d` | Run in the background |
| `--name` | Container name |
| `--network` | Join the network |
| `-p 127.0.0.1:8081:8081` | Mac port to container port, this Mac only |
| `-e NAME` | Copy the variable from the terminal into the container |
| Image name | Comes after all options; anything after it is passed to the app |

Output: the container ID, for example `a142fc2fe0b0...`

#### Step 7: check

```bash
docker logs -f merchant-service
```

```
HikariPool-1 - Start completed.
Tomcat started on port 8081 (http) with context path '/'
Started MerchantServiceApplication in 2.801 seconds
```

`Ctrl+C` stops following the logs; the container keeps running.

```bash
docker ps
```

```
NAMES              IMAGE                  STATUS         PORTS
merchant-service   merchant-service:0.1   Up 9 minutes   127.0.0.1:8081->8081/tcp
expresspay-kms     nsmithuk/local-kms     Up 3 hours     127.0.0.1:8090->8080/tcp
```

```bash
docker network inspect expresspay
```

The `Containers` section lists both (summarised):

```
merchant-service  172.24.0.3/16
expresspay-kms    172.24.0.2/16
```

```bash
docker exec merchant-service id
```

```
uid=10001(appuser) gid=999(appuser) groups=999(appuser)
```

```bash
curl -i localhost:8081/actuator/health/readiness
```

```
HTTP/1.1 200
{"status":"UP"}
```

### How traffic flows

```
Postman ── localhost:8081 ──> [merchant-service] ── expresspay-kms:8080 ──> [expresspay-kms]
                                      └────────── host.docker.internal:3306 ──> MySQL on the Mac
```

### How a password reaches the app

terminal variable → `docker run -e` → Docker engine → container environment → `application.yaml` `${DB_PASSWORD}` → MySQL login

- The network carries traffic only. Other containers on it do not receive these variables.
- The password is not in the image or in Git.
- It stays in the container's settings until the container is removed, and `docker inspect` can show it.
- In Kubernetes (planned): a Secret.

### Later: change code, stop, remove

```bash
docker build -t merchant-service:0.1 .
docker rm -f merchant-service
```

Then repeat step 6 (steps 4 and 5 too if the terminal is new).

| Command | Does |
|---|---|
| `docker stop merchant-service` | Stop (graceful shutdown) |
| `docker start merchant-service` | Start the same container again |
| `docker rm -f merchant-service` | Delete the container; the image remains |

The exported `DB_URL` and `KMS_ENDPOINT` work only inside Docker. Use a new terminal for `./mvnw spring-boot:run`.

### Problems seen

| Problem | Fix |
|---|---|
| `flag needs an argument: 'e' in -e` | A pasted command was split; use the short lines in step 6 |
| `DeadlineExceeded` during build | Checking the base image timed out; build again |

## 11. Docker Compose

Status: done. `compose.yaml` in the project root runs merchant-service and KMS.

Passwords come from the shell or from a `.env` file next to `compose.yaml` (ignored by Git, plain text, local use only). A shell variable overrides `.env`.

| Compose item | Replaces |
|---|---|
| `services` | One `docker run` each |
| `build`, `image` | `docker build -t` |
| `ports`, `environment`, `volumes`, `networks` | `-p`, `-e`, `-v`, `--network` |
| `${DB_PASSWORD:?...}` | Taken from the shell; Compose stops if it is missing |
| `external: true` | Use the existing volume and network, so the master key is kept |
| `KMS_ENDPOINT=http://kms:8080` | The service name works as a network name |
| `depends_on` | Start order only; it does not wait for the service to be ready |

| Command | Does |
|---|---|
| `docker compose up -d` | Create and start |
| `docker compose up -d --build` | Rebuild the image, then start |
| `docker compose ps` / `logs -f merchant-service` | Status and logs |
| `docker compose down` | Remove the containers; the external volume and network remain |

## 12. kind cluster

Status: done. Created from `k8s/kind-cluster.yaml` with node image `kindest/node:v1.37.0`.

| Item | Value |
|---|---|
| Cluster name | `expresspay` (kubectl context `kind-expresspay`) |
| Nodes | 1 control plane, 2 workers, each a Docker container |
| Port mappings | Mac `127.0.0.1:9081` to `9085` map to node ports 30081 to 30085, one per service (merchant 30081, order 30082, pg 30083, payment 30084, notification 30085). Can only be set when the cluster is created |
| Docker resources seen | 8 CPUs, about 7.75 GiB |

```bash
kind create cluster --config k8s/kind-cluster.yaml
kubectl get nodes
kubectl get pods -A
kind delete cluster --name expresspay
```

## 13. merchant-service on Kubernetes

Status: done. Running in cluster `expresspay` from `k8s/merchant-service/`, readiness 200 on `localhost:9081`.

| Object | Job | Replaces in Compose |
|---|---|---|
| ConfigMap `merchant-config` | Ordinary settings | `environment` |
| Secret `merchant-secret` | Passwords, created with `kubectl`, never saved in a file | `.env` |
| Deployment `merchant-service` | Keeps the requested number of Pods running; probes and resources | the service entry and `restart` |
| Service `merchant-service` | Stable name; NodePort 30081, reached at `localhost:9081` | `ports` |

MySQL and KMS stay outside the cluster for now, reached through `host.docker.internal` (3306 and 8090).

```bash
docker start expresspay-kms
kind load docker-image merchant-service:0.1 --name expresspay
s=(--from-literal=DB_PASSWORD="$DB_PASSWORD")
s+=(--from-literal=ADMIN_PASSWORD="$ADMIN_PASSWORD")
kubectl create secret generic merchant-secret $s
kubectl apply -f k8s/merchant-service/
kubectl rollout status deployment/merchant-service
kubectl get pods,svc -o wide
kubectl logs -f deployment/merchant-service
curl -i localhost:9081/actuator/health/readiness
```

| Command | Use |
|---|---|
| `kubectl describe pod <name>` | Events: why a Pod is not starting |
| `kubectl logs <name> --previous` | Logs of the container before a restart |
| `kubectl rollout restart deployment/merchant-service` | Pick up changed ConfigMap or Secret values |
| `kubectl delete pod <name>` | The Deployment creates a replacement |
| `kubectl scale deployment merchant-service --replicas=3` | Run more copies |

### Problems seen

| Symptom | Cause | Fix |
|---|---|---|
| `unknown field ...startupProbe.livenessProbe` | Probes indented under `startupProbe` | Put the three probes at the same level |
| `CrashLoopBackOff`, log `invalid format: UT C` | A quoted value in the ConfigMap was split over two lines; YAML joined them with a space | Keep `DB_URL` on one line, `kubectl apply`, then `kubectl rollout restart` |
| Rollout shows an old and a new Pod | A rolling update keeps the old Pod until the new one is ready | Wait; the old Pod is then terminated |

## 14. Kubernetes wiring

```
Postman / curl
      │ localhost:9081                     (kind-cluster.yaml: hostPort)
      ▼
control-plane node, port 30081             (kind-cluster.yaml: containerPort)
      ▼
Service merchant-service                   (service.yaml: nodePort 30081, port 8081)
      │ selector app=merchant-service
      ▼
Pod, port 8081                             (deployment.yaml: label, targetPort)
      ├── settings   ◀ ConfigMap merchant-config
      ├── passwords  ◀ Secret merchant-secret
      ├── host.docker.internal:3306 ──▶ MySQL on the Mac
      └── host.docker.internal:8090 ──▶ KMS container
```

### What must match

| Value | Defined in | Must match |
|---|---|---|
| Label `app: merchant-service` | `deployment.yaml` template labels | Deployment `selector` and Service `selector` |
| `merchant-config` | `configmap.yaml` name | `configMapRef.name` |
| `merchant-secret` | `kubectl create secret` | `secretRef.name` |
| 8081 | `server.port` in `application.yaml` | `containerPort`, `targetPort`, probe ports |
| 30081 | `service.yaml` `nodePort` | `containerPort` in `kind-cluster.yaml` |
| 9081 | `hostPort` in `kind-cluster.yaml` | The address you call |
| `merchant-service:0.1` | Image tag you build and load | `image` in `deployment.yaml` |

Keys in the ConfigMap and Secret become environment variables, which `application.yaml` reads as `${NAME}`.

## 15. Exact setup, from nothing

Run commands one at a time from `~/Desktop/expresspay-k8s`, with Docker Desktop and MySQL running.

**1. Database** (once). Then set a real password for each user with `ALTER USER`.

```bash
mysql -u root -p < db/01-schema.sql
mysql -u root -p < db/02-users.sql
```

`01-schema.sql` is only for an empty setup.

**2. KMS** (once): follow section 7. If the container exists:

```bash
docker start expresspay-kms
```

**3. Image**

```bash
docker build -t merchant-service:0.1 merchant-service
```

**4. Cluster** (once)

```bash
kind create cluster --config k8s/kind-cluster.yaml
kubectl get nodes
```

**5. Load the image** (after creating the cluster, and after each new build)

```bash
kind load docker-image merchant-service:0.1 --name expresspay
```

**6. Secret** (once per cluster)

```bash
read -s "DB_PASSWORD?merchant_svc password: " && export DB_PASSWORD
read -s "ADMIN_PASSWORD?Admin password: " && export ADMIN_PASSWORD
s=(--from-literal=DB_PASSWORD="$DB_PASSWORD")
s+=(--from-literal=ADMIN_PASSWORD="$ADMIN_PASSWORD")
kubectl create secret generic merchant-secret $s
```

**7. Deploy and verify**

```bash
kubectl apply -f k8s/merchant-service/
kubectl rollout status deployment/merchant-service
kubectl get pods,svc
curl -i localhost:9081/actuator/health/readiness
```

### Daily use

| Task | Command |
|---|---|
| Stop the cluster | `docker stop expresspay-control-plane expresspay-worker expresspay-worker2` |
| Start it | `docker start expresspay-control-plane expresspay-worker expresspay-worker2`, then `docker start expresspay-kms` |
| Redeploy from scratch | `kubectl delete deployment merchant-service`, then `kubectl apply -f k8s/merchant-service/` |
| After a ConfigMap change | `kubectl apply -f k8s/merchant-service/`, then `kubectl rollout restart deployment/merchant-service` |
| After a code change | Build with a new tag, load it, change `image` in `deployment.yaml`, apply |
| Change the Secret | `kubectl delete secret merchant-secret`, repeat step 6, restart the rollout |
| Delete the cluster | `kind delete cluster --name expresspay` |

## 16. Request logs

Spring Boot does not log each request by default. Tomcat's access log does, and it is switched on with ConfigMap settings, with no code change or rebuild.

Status: tested on a temporary cluster. Add these under `data:` in `k8s/merchant-service/configmap.yaml`.

```yaml
  SERVER_TOMCAT_ACCESSLOG_ENABLED: "true"
  SERVER_TOMCAT_ACCESSLOG_DIRECTORY: "/dev"
  SERVER_TOMCAT_ACCESSLOG_PREFIX: "stdout"
  SERVER_TOMCAT_ACCESSLOG_SUFFIX: ""
  SERVER_TOMCAT_ACCESSLOG_FILE_DATE_FORMAT: ""
  SERVER_TOMCAT_ACCESSLOG_ROTATE: "false"
  SERVER_TOMCAT_ACCESSLOG_BUFFERED: "false"
  SERVER_TOMCAT_ACCESSLOG_PATTERN: '%t "%r" status=%s time=%{ms}Tms'
```

Sample output:

```
[30/Nov/2026:19:45:40 +0000] "POST /api/v1/merchants HTTP/1.1" status=201 time=655ms
```

Show only API calls (health probes are logged too):

```bash
kubectl logs -f deployment/merchant-service | grep --line-buffered /api/
```

With several Pods, read all of them: `kubectl logs -f -l app=merchant-service --prefix`.

Request logging costs some performance; compare with it on and off during load tests.

## 17. Headlamp (GUI)

Desktop app that reads `~/.kube/config`, so it shows the cluster `kind-expresspay`. Use it to watch; make changes with files and `kubectl`, because edits made in the GUI are not in Git.

```bash
brew install --cask headlamp
open -a Headlamp
```

Useful views: Workloads (Pods, Deployments), Network (Services), Config (ConfigMaps, Secrets), a Pod's logs and events, Nodes.

## 18. order-service

Status: code written and tested on a temporary database; under review. The image is not built yet (build it after the review). Kubernetes files are still to be written.

| Item | Value |
|---|---|
| Port | 8082 (`SERVER_PORT`); NodePort 30082; Mac `localhost:9082` |
| Database user | `order_svc`, default in `application.yaml`; password from `DB_PASSWORD` |
| Variables | `DB_URL`, `DB_POOL_SIZE`, `DB_PASSWORD` (Secret). No KMS and no admin login |
| Login for callers | HTTP Basic: username = key prefix, password = key secret, checked against `merchant_keys` in the shared database |
| Health | `/actuator/health/liveness`, `/actuator/health/readiness` (includes `db`) |
| State | None kept in the app; any number of replicas |
| Per-request cost | Two queries for login, one or two for the work; no BCrypt |
| DB connections | Pods x `DB_POOL_SIZE` (MySQL default limit 151, shared with other services) |
| Image (after the review) | `docker build -t order-service:0.1 order-service`, then `kind load docker-image order-service:0.1 --name expresspay` |

Secret `order-secret` needs only `DB_PASSWORD` (the `order_svc` password).

| API | Result |
|---|---|
| `POST /api/v1/orders` | 201; 409 for a repeated `orderId`; 400 for invalid input |
| `GET /api/v1/orders/{orderId}/status` | 200 with attempts; 404 if the order is not this merchant's |


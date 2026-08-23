# spring-boot-microservices-kubernetes-deployment
spring boot microservices apps kubernetes deployment.


<h1>Spring Boot Microservices on Kubernetes (Kind) --- Deployment Documentation</h1> 

Absolutely. Add this as the **Kind setup section** at the beginning of your documentation.

# 0. Kind Installation and Cluster Setup

This section creates the multi-node Kubernetes cluster used for the Spring Boot deployment.

The cluster used in this project is:

```text
1 Control Plane
3 Worker Nodes
```

Architecture:

```text
cka-cluster
│
├── cka-cluster-control-plane
├── cka-cluster-worker
├── cka-cluster-worker2
└── cka-cluster-worker3
```

## 0.1 Install Docker

Kind requires a container runtime. Docker Desktop is sufficient on macOS.

Verify:

```bash
docker --version
```

Check that Docker is running:

```bash
docker ps
```

---

## 0.2 Install `kubectl`

Verify:

```bash
kubectl version --client
```

On macOS with Homebrew:

```bash
brew install kubectl
```

Then:

```bash
kubectl version --client
```

---

## 0.3 Install Kind

Using Homebrew:

```bash
brew install kind
```

Verify:

```bash
kind version
```

Example:

```text
kind v0.x.x
```

---

# 0.4 Create a Multi-Node Kind Cluster

Create a configuration file:

```bash
vim kind-cluster.yaml
```

Use:

```yaml
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4

name: cka-cluster

nodes:
  - role: control-plane

  - role: worker

  - role: worker

  - role: worker
```

This creates:

```text
control-plane
      │
      ├── worker
      ├── worker2
      └── worker3
```

Create the cluster:

```bash
kind create cluster --config kind-cluster.yaml
```

---

# 0.5 Verify Kind Cluster

List clusters:

```bash
kind get clusters
```

Expected:

```text
cka-cluster
```

Check Kubernetes contexts:

```bash
kubectl config get-contexts
```

You should see:

```text
CURRENT   NAME                 CLUSTER              AUTHINFO
*         kind-cka-cluster    kind-cka-cluster     kind-cka-cluster
```

If necessary:

```bash
kubectl config use-context kind-cka-cluster
```

---

# 0.6 Check Cluster Nodes

```bash
kubectl get nodes
```

Expected:

```text
NAME                       STATUS   ROLES           AGE
cka-cluster-control-plane  Ready    control-plane   ...
cka-cluster-worker         Ready    <none>          ...
cka-cluster-worker2        Ready    <none>          ...
cka-cluster-worker3        Ready    <none>          ...
```

For more information:

```bash
kubectl get nodes -o wide
```

This shows the node IPs and Kubernetes versions.

---

# 0.7 Check Kubernetes System Pods

```bash
kubectl get pods -A
```

You should see Kubernetes system components such as:

```text
coredns
etcd
kube-apiserver
kube-controller-manager
kube-proxy
kube-scheduler
```

Make sure they are healthy.

---

# 0.8 Basic Cluster Information

```bash
kubectl cluster-info
```

and:

```bash
kubectl get namespaces
```

Default namespaces include:

```text
default
kube-node-lease
kube-public
kube-system
```

---

# 0.9 Check Kind Docker Containers

Kind creates Docker containers for the Kubernetes nodes.

Run:

```bash
docker ps
```

You should see:

```text
cka-cluster-control-plane
cka-cluster-worker
cka-cluster-worker2
cka-cluster-worker3
```

You can also use:

```bash
docker ps --format "table {{.Names}}\t{{.Status}}"
```

---

# 0.10 Verify Kubernetes DNS

Kubernetes Services depend on cluster DNS.

You can test DNS later with:

```bash
kubectl run dns-test --rm -it --restart=Never \
  --image=busybox:1.36 \
  -- nslookup kubernetes.default
```

Expected output should resolve the Kubernetes service.

For this project, Kubernetes DNS allows:

```text
eureka-service
admin-server
product-service
order-service
api-gateway
```

to resolve between Pods.

For example:

```text
http://eureka-service:8761/eureka/
```

---

# 0.11 Delete the Cluster

To completely delete the Kind cluster:

```bash
kind delete cluster --name cka-cluster
```

Verify:

```bash
kind get clusters
```

---

# 0.12 Recreate the Cluster

If the cluster is deleted:

```bash
kind create cluster --config kind-cluster.yaml
```

Then:

```bash
kubectl get nodes
```

---

# 0.13 Load Local Docker Images into Kind

Because this project uses locally built Spring Boot images, load them into Kind:

```bash
kind load docker-image eureka-server:1.1 --name cka-cluster
kind load docker-image admin-server:1.1 --name cka-cluster
kind load docker-image api-gateway:1.1 --name cka-cluster
kind load docker-image product-service:1.1 --name cka-cluster
kind load docker-image order-service:1.1 --name cka-cluster
```

Verify an image on a node:

```bash
docker exec cka-cluster-worker crictl images
```

Or filter:

```bash
docker exec cka-cluster-worker crictl images | grep -E 'eureka|admin|gateway|product|order'
```

Expected:

```text
eureka-server
admin-server
api-gateway
product-service
order-service
```

---

# 0.14 Recommended Project Structure

Your project can be organized like this:

```text
Full Stack Preparation/
│
├── kind-cluster.yaml
│
├── DiscoveryServer/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│
├── AdminServer/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│
├── ApiGateWay/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│
├── ProductService/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│
├── OrderService/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│
└── k8s/
    ├── eureka.yaml
    ├── admin-server.yaml
    ├── product-service.yaml
    ├── order-service.yaml
    └── api-gateway.yaml
```

---

# 0.15 Complete Setup Sequence

For a fresh machine/cluster, the overall process is:

```text
Install Docker
     ↓
Install kubectl
     ↓
Install Kind
     ↓
Create kind-cluster.yaml
     ↓
kind create cluster
     ↓
kubectl get nodes
     ↓
Build Spring Boot Docker images
     ↓
kind load docker-image
     ↓
Deploy Eureka
     ↓
Deploy Admin Server
     ↓
Deploy Product Service
     ↓
Deploy Order Service
     ↓
Deploy API Gateway
     ↓
kubectl get pods
     ↓
kubectl get svc
     ↓
Verify Eureka
     ↓
Verify Spring Boot Admin
     ↓
Port-forward API Gateway
     ↓
Test APIs
```

### Final access points in your current setup

```text
Eureka:
http://localhost:8761
```

when directly port-forwarded:

```bash
kubectl port-forward svc/eureka-service 8761:8761
```

Spring Boot Admin:

```text
http://localhost:8085
```

when directly port-forwarded:

```bash
kubectl port-forward svc/admin-server 8085:8085
```

API Gateway:

```bash
kubectl port-forward svc/api-gateway 9090:9090
```

Then:

```text
http://localhost:9090/api/products
http://localhost:9090/api/products/1
http://localhost:9090/api/orders/product/1
```

For the **Gateway-only external access model**, keep Eureka, Admin, Product, and Order as `ClusterIP`, and expose only the Gateway externally.


## 1. Architecture

This project contains five Spring Boot applications:

1.  **Eureka Discovery Server**
2.  **Spring Boot Admin Server**
3.  **API Gateway**
4.  **Product Service**
5.  **Order Service**

The runtime architecture is:

``` text
                           ┌──────────────────────┐
                           │       Browser        │
                           │   localhost:9090     │
                           └──────────┬───────────┘
                                      │
                              kubectl port-forward
                                      │
                                      ▼
                           ┌──────────────────────┐
                           │     API GATEWAY      │
                           │        :9090         │
                           └──────────┬───────────┘
                                      │
                     ┌────────────────┼────────────────┐
                     │                │                │
                     ▼                ▼                ▼
              PRODUCT-SERVICE   ORDER-SERVICE     ADMIN-SERVER
                   :8081             :8082             :8085
                     ▲                │
                     │                │
                     │        LoadBalanced
                     │        RestTemplate
                     │                │
                     └─────── Eureka ┘
                              :8761

                           ┌──────────────────────┐
                           │   EUREKA SERVICE     │
                           │        :8761         │
                           └──────────────────────┘
```

### Kubernetes services

  Application       Kubernetes Service     Internal Port   Container Port
  ----------------- -------------------- --------------- ----------------
  Eureka            `eureka-service`                8761             8761
  Admin Server      `admin-server`                  8085             8085
  API Gateway       `api-gateway`                   9090             9090
  Product Service   `product-service`               8081             8081
  Order Service     `order-service`                 8082             8082

All application Services are `ClusterIP`. They are reachable **inside
the Kubernetes cluster** using Kubernetes DNS names.

------------------------------------------------------------------------

# 2. Important Kubernetes Networking Concept

Inside Kubernetes, do **not** use:

``` text
localhost
```

for communication between Pods.

For example, this is wrong inside a Pod:

``` yaml
defaultZone: http://localhost:8761/eureka/
```

because `localhost` means the current Pod.

Use the Kubernetes Service name:

``` yaml
defaultZone: http://eureka-service:8761/eureka/
```

Similarly:

``` text
http://admin-server:8085
```

means the Admin Server Kubernetes Service.

Kubernetes DNS resolves:

``` text
eureka-service
admin-server
product-service
order-service
api-gateway
```

to their respective ClusterIP Services.

------------------------------------------------------------------------

# 3. Eureka Server

## 3.1 Application YAML

`application.yaml`:

``` yaml
server:
  port: 8761
  shutdown: graceful

spring:
  application:
    name: DISCOVERY-SERVICE

  lifecycle:
    timeout-per-shutdown-phase: 30s

eureka:
  client:
    # Eureka does not register itself
    register-with-eureka: false

    # Eureka does not fetch its own registry
    fetch-registry: false

  server:
    enable-self-preservation: true
    eviction-interval-timer-in-ms: 10000
    renewal-percent-threshold: 0.85
    response-cache-update-interval-ms: 3000
    response-cache-auto-expiration-in-seconds: 180

management:
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include:
          - health
          - info
          - metrics

  endpoint:
    health:
      probes:
        enabled: true
      show-details: never

  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true

info:
  app:
    name: ${spring.application.name}
    description: Eureka Discovery Server
    version: ${project.version}
```

### Why Eureka has no `defaultZone`

Eureka is the discovery server itself, so:

``` yaml
register-with-eureka: false
fetch-registry: false
```

Other applications point to:

``` text
http://eureka-service:8761/eureka/
```

------------------------------------------------------------------------

# 4. Admin Server

## 4.1 Application YAML

``` yaml
server:
  port: 8085
  shutdown: graceful

spring:
  application:
    name: ADMIN-SERVER

  lifecycle:
    timeout-per-shutdown-phase: 30s

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true

    service-url:
      defaultZone: http://eureka-service:8761/eureka/

    registry-fetch-interval-seconds: 10

  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include:
          - health
          - info
          - metrics
          - loggers
          - threaddump

  endpoint:
    health:
      probes:
        enabled: true
      show-details: never

  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true

info:
  app:
    name: ${spring.application.name}
    description: Spring Boot Admin Server
    version: ${project.version}
```

Admin Server registers itself with Eureka so it can appear in the
discovery registry.

------------------------------------------------------------------------

# 5. API Gateway

## 5.1 Application YAML

``` yaml
server:
  port: 9090
  shutdown: graceful

spring:
  application:
    name: API-GATEWAY

  lifecycle:
    timeout-per-shutdown-phase: 30s

  boot:
    admin:
      client:
        url: http://admin-server:8085

  cloud:
    gateway:
      server:
        webmvc:
          routes:

            # Product Service
            - id: product-service
              uri: lb://PRODUCT-SERVICE
              predicates:
                - Path=/api/products/**
              filters:
                - StripPrefix=2

            # Order Service
            - id: order-service
              uri: lb://ORDER-SERVICE
              predicates:
                - Path=/api/orders/**
              filters:
                - StripPrefix=2

            # Eureka
            - id: eureka-server
              uri: http://eureka-service:8761
              predicates:
                - Path=/eureka/**

            # Admin Server
            - id: admin-server
              uri: lb://ADMIN-SERVER
              predicates:
                - Path=/admin/**
              filters:
                - StripPrefix=1

      discovery:
        locator:
          enabled: false

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true

    service-url:
      defaultZone: http://eureka-service:8761/eureka/

    registry-fetch-interval-seconds: 10

  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include:
          - health
          - info
          - metrics
          - loggers
          - threaddump

  endpoint:
    health:
      probes:
        enabled: true
        add-additional-paths: true
      show-details: never

  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true

  info:
    env:
      enabled: true
    java:
      enabled: true
    os:
      enabled: true

info:
  app:
    name: ${spring.application.name}
    description: API Gateway
    version: ${project.version}

logging:
  level:
    root: INFO
    org.springframework.cloud.gateway: INFO
    org.springframework.cloud.loadbalancer: INFO
    com.netflix.discovery: INFO
```

## 5.2 Gateway routing

The Product route:

``` text
/api/products/**
        |
        | StripPrefix=2
        ▼
PRODUCT-SERVICE
```

Example:

``` text
GET /api/products
```

becomes:

``` text
GET /
```

at Product Service.

The Order route:

``` text
/api/orders/**
        |
        | StripPrefix=2
        ▼
ORDER-SERVICE
```

Example:

``` text
GET /api/orders/product/1
```

becomes:

``` text
GET /product/1
```

at Order Service.

------------------------------------------------------------------------

# 6. Product Service

## 6.1 Application YAML

``` yaml
server:
  port: 8081
  shutdown: graceful

spring:
  application:
    name: PRODUCT-SERVICE

  lifecycle:
    timeout-per-shutdown-phase: 30s

  boot:
    admin:
      client:
        url: http://admin-server:8085

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true

    service-url:
      defaultZone: http://eureka-service:8761/eureka/

    registry-fetch-interval-seconds: 10

  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include:
          - health
          - info
          - metrics

  endpoint:
    health:
      probes:
        enabled: true
      show-details: never

  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true

info:
  app:
    name: ${spring.application.name}
    description: Product Service
    version: ${project.version}
```

## 6.2 Product Controller endpoints

Example:

``` java
@RestController
public class ProductController {

    @GetMapping("/{productId}")
    public ResponseEntity<Product> getProduct(
            @PathVariable Long productId) {

        Product product = new Product();

        return new ResponseEntity<>(product, HttpStatus.OK);
    }

    @GetMapping("/")
    public ResponseEntity<List<Product>> getAllProduct() {

        List<Product> products = new ArrayList<>();

        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/ifProductAvailable/{productId}")
    public ResponseEntity<Boolean> ifProductAvailable(
            @PathVariable Long productId) {

        return new ResponseEntity<>(
                productService.ifProductAvailable(productId),
                HttpStatus.OK
        );
    }
}
```

------------------------------------------------------------------------

# 7. Order Service

## 7.1 Application YAML

``` yaml
server:
  port: 8082
  shutdown: graceful

spring:
  application:
    name: ORDER-SERVICE

  lifecycle:
    timeout-per-shutdown-phase: 30s

  boot:
    admin:
      client:
        url: http://admin-server:8085

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true

    service-url:
      defaultZone: http://eureka-service:8761/eureka/

    registry-fetch-interval-seconds: 10

  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      base-path: /actuator
      exposure:
        include:
          - health
          - info
          - metrics

  endpoint:
    health:
      probes:
        enabled: true
      show-details: never

  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true

info:
  app:
    name: ${spring.application.name}
    description: Order Service
    version: ${project.version}
```

## 7.2 Load-balanced RestTemplate

Order Service uses Eureka to locate Product Service:

``` java
@Bean
@LoadBalanced
public RestTemplate restTemplate() {
    return new RestTemplate();
}
```

Controller:

``` java
@GetMapping("/product/{productId}")
public ResponseEntity<Boolean> placeOrder(
        @PathVariable Long productId) {

    return restTemplate.getForEntity(
            "http://PRODUCT-SERVICE/ifProductAvailable/" + productId,
            Boolean.class
    );
}
```

Do not use:

``` text
http://localhost:8081
```

inside Kubernetes.

------------------------------------------------------------------------

# 8. Spring Cloud LoadBalancer Dependency

For services using:

``` text
lb://PRODUCT-SERVICE
```

or:

``` java
@LoadBalanced
RestTemplate
```

make sure the required Spring Cloud LoadBalancer dependency is present.

Maven:

``` xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-loadbalancer</artifactId>
</dependency>
```

For Order Service, this is needed for:

``` java
@LoadBalanced
RestTemplate
```

For API Gateway, it is needed for routes such as:

``` yaml
uri: lb://PRODUCT-SERVICE
```

------------------------------------------------------------------------

# 9. Dockerfile

A two-stage Docker build is used so Maven builds the application in the
builder stage and the runtime image contains only the packaged
application.

Example Dockerfile for each service:

``` dockerfile
# ==========================================
# Stage 1 - Build
# ==========================================
FROM maven:3.9-eclipse-temurin-25 AS builder

WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests


# ==========================================
# Stage 2 - Runtime
# ==========================================
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
```

Change `EXPOSE` according to the application:

  Application         Docker `EXPOSE`
  ----------------- -----------------
  Eureka                         8761
  Admin Server                   8085
  API Gateway                    9090
  Product Service                8081
  Order Service                  8082

### Important

`EXPOSE` does **not** publish the port to your Mac.

It documents the container port. Kubernetes `Service` is what provides
the cluster networking abstraction.

------------------------------------------------------------------------

# 10. Build Docker Images

Build all images:

``` bash
docker build -t eureka-server:1.1 ./DiscoveryServer
docker build -t admin-server:1.1 ./AdminServer
docker build -t api-gateway:1.1 ./ApiGateWay
docker build -t product-service:1.1 ./ProductService
docker build -t order-service:1.1 ./OrderService
```

Verify:

``` bash
docker images | grep -E 'eureka-server|admin-server|api-gateway|product-service|order-service'
```

------------------------------------------------------------------------

# 11. Load Images into Kind

Because this is a local Kind cluster, the Kubernetes nodes cannot
automatically use images from the host Docker image store.

Load each image:

``` bash
kind load docker-image eureka-server:1.1 --name cka-cluster
kind load docker-image admin-server:1.1 --name cka-cluster
kind load docker-image api-gateway:1.1 --name cka-cluster
kind load docker-image product-service:1.1 --name cka-cluster
kind load docker-image order-service:1.1 --name cka-cluster
```

Use:

``` yaml
imagePullPolicy: IfNotPresent
```

for these locally loaded images.

------------------------------------------------------------------------

# 12. Eureka Deployment and Service

`eureka.yaml`:

``` yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: eureka-server
  labels:
    app: eureka-server

spec:
  replicas: 1

  selector:
    matchLabels:
      app: eureka-server

  template:
    metadata:
      labels:
        app: eureka-server

    spec:
      containers:
        - name: eureka-server
          image: eureka-server:1.1
          imagePullPolicy: IfNotPresent

          ports:
            - containerPort: 8761
              protocol: TCP

          resources:
            requests:
              cpu: "200m"
              memory: "256Mi"
            limits:
              cpu: "500m"
              memory: "512Mi"

---
apiVersion: v1
kind: Service
metadata:
  name: eureka-service

spec:
  type: ClusterIP

  selector:
    app: eureka-server

  ports:
    - name: http
      port: 8761
      targetPort: 8761
      protocol: TCP
```

------------------------------------------------------------------------

# 13. Admin Server Deployment and Service

`admin-server.yaml`:

``` yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: admin-server
  labels:
    app: admin-server

spec:
  replicas: 1

  selector:
    matchLabels:
      app: admin-server

  template:
    metadata:
      labels:
        app: admin-server

    spec:
      containers:
        - name: admin-server
          image: admin-server:1.1
          imagePullPolicy: IfNotPresent

          ports:
            - containerPort: 8085
              protocol: TCP

          resources:
            requests:
              cpu: "200m"
              memory: "256Mi"
            limits:
              cpu: "500m"
              memory: "512Mi"

          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8085
            initialDelaySeconds: 30
            periodSeconds: 10

          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8085
            initialDelaySeconds: 45
            periodSeconds: 20

---
apiVersion: v1
kind: Service
metadata:
  name: admin-server

spec:
  type: ClusterIP

  selector:
    app: admin-server

  ports:
    - name: http
      port: 8085
      targetPort: 8085
      protocol: TCP
```

------------------------------------------------------------------------

# 14. API Gateway Deployment and Service

`api-gateway.yaml`:

``` yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api-gateway
  labels:
    app: api-gateway

spec:
  replicas: 1

  selector:
    matchLabels:
      app: api-gateway

  template:
    metadata:
      labels:
        app: api-gateway

    spec:
      containers:
        - name: api-gateway
          image: api-gateway:1.1
          imagePullPolicy: IfNotPresent

          ports:
            - containerPort: 9090
              protocol: TCP

          resources:
            requests:
              cpu: "200m"
              memory: "256Mi"
            limits:
              cpu: "500m"
              memory: "512Mi"

          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 9090
            initialDelaySeconds: 30
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 6

          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 9090
            initialDelaySeconds: 45
            periodSeconds: 20
            timeoutSeconds: 5
            failureThreshold: 3

---
apiVersion: v1
kind: Service
metadata:
  name: api-gateway

spec:
  type: ClusterIP

  selector:
    app: api-gateway

  ports:
    - name: http
      port: 9090
      targetPort: 9090
      protocol: TCP
```

------------------------------------------------------------------------

# 15. Product Service Deployment and Service

`product-service.yaml`:

``` yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: product-service
  labels:
    app: product-service

spec:
  replicas: 1

  selector:
    matchLabels:
      app: product-service

  template:
    metadata:
      labels:
        app: product-service

    spec:
      containers:
        - name: product-service
          image: product-service:1.1
          imagePullPolicy: IfNotPresent

          ports:
            - containerPort: 8081
              protocol: TCP

          resources:
            requests:
              cpu: "200m"
              memory: "256Mi"
            limits:
              cpu: "500m"
              memory: "512Mi"

          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8081
            initialDelaySeconds: 30
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 6

          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8081
            initialDelaySeconds: 45
            periodSeconds: 20
            timeoutSeconds: 5
            failureThreshold: 3

---
apiVersion: v1
kind: Service
metadata:
  name: product-service

spec:
  type: ClusterIP

  selector:
    app: product-service

  ports:
    - name: http
      port: 8081
      targetPort: 8081
      protocol: TCP
```

------------------------------------------------------------------------

# 16. Order Service Deployment and Service

`order-service.yaml`:

``` yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: order-service
  labels:
    app: order-service

spec:
  replicas: 1

  selector:
    matchLabels:
      app: order-service

  template:
    metadata:
      labels:
        app: order-service

    spec:
      containers:
        - name: order-service
          image: order-service:1.1
          imagePullPolicy: IfNotPresent

          ports:
            - containerPort: 8082
              protocol: TCP

          resources:
            requests:
              cpu: "200m"
              memory: "256Mi"
            limits:
              cpu: "500m"
              memory: "512Mi"

          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8082
            initialDelaySeconds: 30
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 6

          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8082
            initialDelaySeconds: 45
            periodSeconds: 20
            timeoutSeconds: 5
            failureThreshold: 3

---
apiVersion: v1
kind: Service
metadata:
  name: order-service

spec:
  type: ClusterIP

  selector:
    app: order-service

  ports:
    - name: http
      port: 8082
      targetPort: 8082
      protocol: TCP
```

------------------------------------------------------------------------

# 17. Deploy to Kubernetes

Apply in this order:

``` bash
kubectl apply -f eureka.yaml
kubectl apply -f admin-server.yaml
kubectl apply -f product-service.yaml
kubectl apply -f order-service.yaml
kubectl apply -f api-gateway.yaml
```

Or:

``` bash
kubectl apply -f .
```

if all YAML files are in the same directory.

------------------------------------------------------------------------

# 18. Verify Pods

``` bash
kubectl get pods -o wide
```

Expected:

``` text
eureka-server-xxxxx       1/1   Running
admin-server-xxxxx        1/1   Running
product-service-xxxxx     1/1   Running
order-service-xxxxx       1/1   Running
api-gateway-xxxxx         1/1   Running
```

The Pods can be scheduled on different Kind worker nodes.

------------------------------------------------------------------------

# 19. Verify Kubernetes Services

``` bash
kubectl get svc
```

Expected:

``` text
NAME              TYPE        CLUSTER-IP       PORT(S)
eureka-service    ClusterIP   10.x.x.x         8761/TCP
admin-server      ClusterIP   10.x.x.x         8085/TCP
product-service   ClusterIP   10.x.x.x         8081/TCP
order-service     ClusterIP   10.x.x.x         8082/TCP
api-gateway       ClusterIP   10.x.x.x         9090/TCP
```

------------------------------------------------------------------------

# 20. Verify Service Endpoints

For example:

``` bash
kubectl get endpoints eureka-service
kubectl get endpoints product-service
kubectl get endpoints order-service
kubectl get endpoints api-gateway
```

A healthy Service should have Pod IPs as endpoints.

For newer Kubernetes versions, EndpointSlice can also be checked:

``` bash
kubectl get endpointslice
```

------------------------------------------------------------------------

# 21. Verify Eureka Registration

Port-forward Eureka:

``` bash
kubectl port-forward svc/eureka-service 8761:8761
```

Open:

``` text
http://localhost:8761
```

Expected registered applications:

``` text
API-GATEWAY
ORDER-SERVICE
PRODUCT-SERVICE
ADMIN-SERVER
```

All should be `UP`.

------------------------------------------------------------------------

# 22. Verify Admin Server

Port-forward:

``` bash
kubectl port-forward svc/admin-server 8085:8085
```

Open:

``` text
http://localhost:8085
```

The Admin Server should show the registered Spring Boot applications.

------------------------------------------------------------------------

# 23. Expose the API Gateway to Your Mac

The application Services are `ClusterIP`, so they are intentionally
internal to Kubernetes.

To access the Gateway from your Mac:

``` bash
kubectl port-forward svc/api-gateway 9090:9090
```

Now:

``` text
Mac
 |
 | localhost:9090
 ▼
api-gateway Service
 |
 ▼
API Gateway Pod
```

Test:

``` bash
curl -i http://localhost:9090/api/products
```

Expected current response:

``` json
[]
```

because the current Product Controller returns an empty list.

------------------------------------------------------------------------

# 24. Test Product API

Through Gateway:

``` bash
curl -i http://localhost:9090/api/products
```

``` bash
curl -i http://localhost:9090/api/products/1
```

The Gateway route:

``` text
/api/products/**
```

uses:

``` text
lb://PRODUCT-SERVICE
```

and Eureka/LoadBalancer selects the Product Service instance.

------------------------------------------------------------------------

# 25. Test Order → Product Communication

Test:

``` bash
curl -i http://localhost:9090/api/orders/product/1
```

Request flow:

``` text
Client
  |
  | GET /api/orders/product/1
  ▼
API Gateway
  |
  | StripPrefix=2
  ▼
ORDER-SERVICE
  |
  | http://PRODUCT-SERVICE/ifProductAvailable/1
  | @LoadBalanced RestTemplate
  ▼
Eureka
  |
  ▼
PRODUCT-SERVICE
  |
  ▼
ifProductAvailable(1)
```

This validates both:

-   Gateway → Order Service
-   Order Service → Product Service through Eureka

------------------------------------------------------------------------

# 26. Port Exposure Explained

There are three different concepts.

## Docker `EXPOSE`

Example:

``` dockerfile
EXPOSE 8081
```

This documents the container port.

It does not make the application available outside the container.

## Kubernetes `containerPort`

Example:

``` yaml
ports:
  - containerPort: 8081
```

This describes the port used by the container.

## Kubernetes Service

Example:

``` yaml
ports:
  - port: 8081
    targetPort: 8081
```

This creates a stable Kubernetes network endpoint:

``` text
product-service:8081
```

Other Pods can access:

``` text
http://product-service:8081
```

The same principle applies to every service.

------------------------------------------------------------------------

# 27. Why ClusterIP?

We use:

``` yaml
type: ClusterIP
```

for internal services because:

``` text
Eureka       → internal
Admin Server → internal
Product      → internal
Order        → internal
```

Only the API Gateway needs to be the application entry point.

For local Kind development, instead of exposing the Gateway with
NodePort or LoadBalancer, we use:

``` bash
kubectl port-forward svc/api-gateway 9090:9090
```

For a real cloud deployment, an Ingress or LoadBalancer Service would
normally be used.

------------------------------------------------------------------------

# 28. Useful Troubleshooting Commands

## Pods

``` bash
kubectl get pods -o wide
```

## Services

``` bash
kubectl get svc
```

## Deployments

``` bash
kubectl get deployments
```

## Pod logs

``` bash
kubectl logs deployment/api-gateway
kubectl logs deployment/order-service
kubectl logs deployment/product-service
kubectl logs deployment/eureka-server
kubectl logs deployment/admin-server
```

## Follow logs

``` bash
kubectl logs -f deployment/api-gateway
```

## Describe a Pod

``` bash
kubectl describe pod <pod-name>
```

## Describe a Service

``` bash
kubectl describe svc product-service
```

## Check endpoints

``` bash
kubectl get endpoints
```

## Check EndpointSlices

``` bash
kubectl get endpointslice
```

## Check rollout

``` bash
kubectl rollout status deployment/api-gateway
```

## Restart a Deployment

``` bash
kubectl rollout restart deployment/api-gateway
```

------------------------------------------------------------------------

# 29. Common Mistakes

## Mistake 1 --- Using localhost

Wrong:

``` yaml
defaultZone: http://localhost:8761/eureka/
```

Correct:

``` yaml
defaultZone: http://eureka-service:8761/eureka/
```

Wrong:

``` yaml
url: http://localhost:8085
```

Correct:

``` yaml
url: http://admin-server:8085
```

------------------------------------------------------------------------

## Mistake 2 --- Reusing the same Docker image tag

With Kind, repeatedly rebuilding `api-gateway:1.1` can make it difficult
to know which image is actually loaded.

Prefer:

``` text
1.0
1.1
1.2
1.3
```

For example:

``` bash
docker build -t api-gateway:1.2 ./ApiGateWay
kind load docker-image api-gateway:1.2 --name cka-cluster
```

Then update:

``` yaml
image: api-gateway:1.2
```

------------------------------------------------------------------------

## Mistake 3 --- Forgetting `imagePullPolicy`

For locally loaded Kind images:

``` yaml
imagePullPolicy: IfNotPresent
```

is appropriate.

------------------------------------------------------------------------

## Mistake 4 --- Calling a Service using localhost

Wrong:

``` java
http://localhost:8081
```

Correct with Eureka:

``` java
http://PRODUCT-SERVICE/...
```

and:

``` java
@LoadBalanced
```

on the RestTemplate.

------------------------------------------------------------------------

# 30. Complete Request Flow

The final system works like this:

``` text
                         KIND CLUSTER
┌─────────────────────────────────────────────────────────────┐
│                                                             │
│  ┌──────────────┐                                           │
│  │ API Gateway  │ :9090                                     │
│  └──────┬───────┘                                           │
│         │                                                    │
│         ├───────────────► PRODUCT-SERVICE :8081             │
│         │                                                    │
│         └───────────────► ORDER-SERVICE :8082               │
│                                  │                          │
│                                  │ @LoadBalanced             │
│                                  ▼                          │
│                           EUREKA-SERVICE :8761              │
│                                  │                          │
│                                  ▼                          │
│                           PRODUCT-SERVICE                   │
│                                                             │
│  ┌────────────────────┐                                     │
│  │ ADMIN-SERVER :8085 │                                     │
│  └────────────────────┘                                     │
│                                                             │
└─────────────────────────────────────────────────────────────┘
              ▲
              │
       kubectl port-forward
              │
              ▼
       Mac localhost:9090
```

## Final verification

``` bash
kubectl get pods
kubectl get svc
kubectl get endpoints
```

Then:

``` bash
kubectl port-forward svc/api-gateway 9090:9090
```

Test:

``` bash
curl http://localhost:9090/api/products
curl http://localhost:9090/api/products/1
curl http://localhost:9090/api/orders/product/1
```

If these work and Eureka shows all services as `UP`, the complete Spring
Boot microservices application is successfully deployed and
communicating through Kubernetes Service networking and Eureka service
discovery.

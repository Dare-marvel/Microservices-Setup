# Spring Boot Microservices Demo

This is a minimal Spring Boot microservices setup using Maven multi-modules:

- service-registry: Eureka Server for service discovery (port 8761)
- api-gateway: Spring Cloud Gateway (port 8080)
- product-service: Simple product catalog (port 8081)
- order-service: Calls product-service via service discovery (port 8082)

Tech stack:
- Spring Boot 3.3.x
- Spring Cloud 2023.0.x
- Eureka (Netflix) Server/Client
- Spring Cloud Gateway
- Java 17
- Maven multi-module build

Project structure:
- pom.xml (aggregator with BOMs and modules)
- service-registry/
- api-gateway/
- product-service/
- order-service/

Build
- Prereq: JDK 17 installed and configured in IntelliJ/ENV
- From project root:
  mvn -q -DskipTests clean package

Run (in four terminals or IntelliJ run configs)
1) Service Registry (Eureka)
   - Module: service-registry
   - Command: mvn -q -pl service-registry spring-boot:run
   - Dashboard: http://localhost:8761

2) Product Service
   - Module: product-service
   - Command: mvn -q -pl product-service spring-boot:run
   - Direct: http://localhost:8081/products

3) Order Service
   - Module: order-service
   - Command: mvn -q -pl order-service spring-boot:run

4) API Gateway
   - Module: api-gateway
   - Command: mvn -q -pl api-gateway spring-boot:run
   - Gateway routes:
     - http://localhost:8080/products
     - http://localhost:8080/orders/{productId}?qty=2

Endpoints
- Product Service (registered as product-service)
  - GET /products -> list all
  - GET /products/{id} -> get by id

- Order Service (registered as order-service)
  - GET /orders/{productId}?qty={n}
  - Returns a simple order summary by fetching the product via service discovery

Gateway Routes
- Configured in api-gateway/src/main/resources/application.yml
  - /products/** -> lb://product-service
  - /orders/** -> lb://order-service
  - Discovery locator is enabled, so other services can be routed by serviceId if added later.

Modules overview

service-registry
- pom.xml: spring-cloud-starter-netflix-eureka-server, actuator
- ServiceRegistryApplication with @EnableEurekaServer
- application.yml:
  - server.port=8761
  - eureka.client.register-with-eureka=false
  - eureka.client.fetch-registry=false

api-gateway
- pom.xml: spring-cloud-starter-gateway, eureka-client, actuator
- ApiGatewayApplication with @EnableDiscoveryClient
- application.yml:
  - server.port=8080
  - gateway routes for /products/** and /orders/**
  - eureka.client.service-url.defaultZone

product-service
- pom.xml: eureka-client, web, actuator
- ProductServiceApplication with @EnableDiscoveryClient
- Product model + ProductController (in-memory list)
- application.yml: server.port=8081, eureka client config

order-service
- pom.xml: eureka-client, loadbalancer, web, actuator
- OrderServiceApplication with @EnableDiscoveryClient
- RestTemplateConfig with @LoadBalanced RestTemplate
- Product + Order models
- OrderController calling http://product-service/products/{id}
- application.yml: server.port=8082, eureka client config

Testing via Gateway
- List products:
  curl http://localhost:8080/products
- Get a product by id:
  curl http://localhost:8080/products/2
- Create a simple order (fetch product 2, quantity 3):
  curl "http://localhost:8080/orders/2?qty=3"

Troubleshooting
- IntelliJ shows “Valid XML document must have a root tag” on module POMs:
  - Right-click root pom.xml -> Maven -> Reimport
  - Ensure file encoding is UTF-8 without stray characters
  - File > Invalidate Caches / Restart if the error persists
- Make sure IntelliJ Project SDK and Language Level are Java 17 for all modules:
  - File > Project Structure > Project SDK (17)
  - Modules > select each module > Language level: 11
- If services aren’t discovered:
  - Confirm Eureka dashboard at http://localhost:8761 shows all instances
  - Start order-service and product-service after the registry is up
  - Check that eureka.client.service-url.defaultZone is pointing to http://localhost:8761/eureka

Notes
- This is intentionally minimal, using in-memory data and no persistence.
- Extend with config server, resilience (Resilience4j), observability (Micrometer), etc., as needed.


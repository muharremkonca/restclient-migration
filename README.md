# From RestTemplate to RestClient

A runnable migration lab comparing Spring's synchronous HTTP clients.

## Technology stack
- Java 25
- Spring Boot 4.2.1
- Spring Framework 7.1.1 (managed by the Spring Boot dependency BOM)
- Maven
- JUnit 6 (managed by Spring Boot)

## Run the tests
```bash
java -version
mvn -version
mvn clean verify
```
No external HTTP service is required for the client tests. They use Spring's MockRestServiceServer.

## Run the sample application
```bash
mvn spring-boot:run
```
Try the local API:
```bash
curl http://localhost:8080/users/1

curl -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Grace Hopper","email":"grace@example.test"}'
```
The sample clients use clients.user.base-url, which defaults to http://localhost:8080.

## What is covered?
| Scenario | RestTemplate | RestClient |
|---|---:|---:|
| GET and JSON response mapping | yes | yes |
| POST and JSON request body | yes | yes |
| Custom request headers | yes | yes |
| HTTP 404 behavior | yes | yes |
| HTTP 5xx behavior | yes | yes |
| Existing client infrastructure migration bridge | — | yes |

## The migration bridge
Spring supports creating a RestClient from an existing RestTemplate:
```java
RestClient restClient = RestClient.create(existingRestTemplate);
```
This supports an incremental migration: first move request execution to the fluent RestClient API, then move shared HTTP configuration to RestClient.Builder. The clients share the underlying request-factory and interceptor infrastructure. The bridge test binds a mock server to the legacy template first, then sends a request through the RestClient created from that template.

Do not assume that changing the API automatically changes or improves the transport. Review request factory selection, TLS, connection pooling, timeouts, interceptors, message converters, observability, and error handling as part of a production migration.

## Why keep a RestTemplate example?
Spring Framework 7 deprecates RestTemplate in favor of RestClient, with removal planned for a future framework version. Spring Boot 4.2 also deprecates its RestTemplate-specific auto-configuration and builder support. This repository keeps a small legacy implementation as a comparison and migration baseline; new synchronous client code should use RestClient.

RestClient is synchronous. For reactive, non-blocking and streaming use cases, evaluate WebClient.

## Project layout
```text
src/
  main/java/com/muharremkonca/restclientmigration/
    RestClientMigrationApplication.java
    client/
      User.java
      RestTemplateUserClient.java
      RestClientUserClient.java
      UserClientConfiguration.java
    web/
      UserController.java
  test/java/com/muharremkonca/restclientmigration/client/
    RestTemplateUserClientTest.java
    RestClientUserClientTest.java
    RestClientMigrationBridgeTest.java
```

Repository: https://github.com/muharremkonca/restclient-migration
# spring-http-exchange-client

Shows a declarative `@HttpExchange` client in Spring Boot 4, registered with `@ImportHttpServices` and configured with a base URL property, as a replacement for Feign.
The test starts a local JDK `HttpServer` as a stub, so no network is needed. Run it with `mvn verify`.

# Related articles

- [Replacing Feign with Spring Boot 4 @HttpExchange clients](https://www.geekyhacker.com/replacing-feign-spring-boot-4-httpexchange-clients/)

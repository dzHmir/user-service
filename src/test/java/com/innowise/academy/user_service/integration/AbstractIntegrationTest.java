package com.innowise.academy.user_service.integration;

import com.innowise.academy.user_service.security.TestJwtConfig;
import com.innowise.academy.user_service.security.TestJwtFactory;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Import(TestJwtConfig.class)
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer postgres;
    static final GenericContainer<?> redis;

    static {
        postgres = new PostgreSQLContainer("postgres:16");
        postgres.start();

        redis = new GenericContainer<>(DockerImageName.parse("redis:7"))
                .withExposedPorts(6379);
        redis.start();
    }

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));

        registry.add(
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                () -> "https://auth-service.invalid/.well-known/jwks.json");
    }

    static HttpHeaders authHeaders(Long userId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(TestJwtFactory.token(userId, role));
        return headers;
    }

    static <T> HttpEntity<T> authEntity(Long userId, String role, T body) {
        return new HttpEntity<>(body, authHeaders(userId, role));
    }

    static HttpEntity<Void> authEntity(Long userId, String role) {
        return new HttpEntity<>(null, authHeaders(userId, role));
    }
}

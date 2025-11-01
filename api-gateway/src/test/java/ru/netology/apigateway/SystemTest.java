package ru.netology.apigateway;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
public class SystemTest {
    @Container
    private static final ComposeContainer environment =
            new ComposeContainer(new File("docker-compose.test.yaml"))
                    .withExposedService("api-gateway", 8081,
                            Wait.forListeningPort()
                                    .withStartupTimeout(Duration.ofMinutes(2)))
                    .withExposedService("auth-microservice", 8082,
                            Wait.forListeningPort()
                                    .withStartupTimeout(Duration.ofMinutes(2)))
                    .withExposedService("file-microservice", 8083,
                            Wait.forListeningPort()
                                    .withStartupTimeout(Duration.ofMinutes(2)));

    private static WebClient webClient;

    @BeforeAll
    static void setUp() {
        String gatewayHost = environment.getServiceHost("api-gateway", 8081);
        Integer gatewayPort = environment.getServicePort("api-gateway", 8081);
        String baseUrl = String.format("http://%s:%d", gatewayHost, gatewayPort);
        webClient = WebClient.create(baseUrl);
    }

    @Test
    void testFullSystemLoginFlow() {
        var response = webClient.post()
                .uri("/login")
                .header("Content-Type", "application/json")
                .bodyValue("""
                            {
                                "login": "admin",
                                "password": "admin"
                            }
                        """)
                .retrieve()
                .bodyToMono(String.class)
                .block(Duration.ofSeconds(10));
        assertThat(response).contains("auth-token");
    }

    @Test
    void testFullSystemNoLogin() {
        var response = Assertions.assertThrows(
                WebClientResponseException.class,
                () -> webClient.post()
                        .uri("/login")
                        .header("Content-Type", "application/json")
                        .bodyValue("""
                                    {
                                        "login": "admin1",
                                        "password": "admin1"
                                    }
                                """)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block(Duration.ofSeconds(10))
        );
        assertThat(response.getStatusCode().value()).isEqualTo(401);
    }
}

package ru.netology.apigateway.client;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.netology.tokencontract.event.TokenValidationRequestEvent;
import ru.netology.tokencontract.event.TokenValidationResponseEvent;

@RequiredArgsConstructor
@Component
public class TokenValidation {

    private final RabbitTemplate rabbitTemplate;
    @Value("${rabbitmq.queue.request:token-request}")
    private String requestQueue;

    public TokenValidationResponseEvent validateToken(String token) {
        TokenValidationRequestEvent request = new TokenValidationRequestEvent(token);
        Object raw = rabbitTemplate.convertSendAndReceive(requestQueue, request);
        if (raw == null) {
            return new TokenValidationResponseEvent(false, null);
        }
        return (TokenValidationResponseEvent) raw;
    }
}

package ru.netology.netologydiplombackend.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import ru.netology.netologydiplombackend.service.TokenService;
import ru.netology.tokencontract.event.TokenValidationRequestEvent;
import ru.netology.tokencontract.event.TokenValidationResponseEvent;

@Service
@RequiredArgsConstructor
public class TokenValidationListener {

    private final TokenService tokenService;

    @RabbitListener(queues = "token-request")
    public TokenValidationResponseEvent validate(TokenValidationRequestEvent event) {
        String rawToken = event.token();
        if (rawToken.startsWith("Bearer ")) {
            rawToken = rawToken.substring(7);
        }
        boolean valid = tokenService.validateToken(rawToken);
        Long userId = valid ? tokenService.getUserID(rawToken) : null;
        return new TokenValidationResponseEvent(valid, userId);
    }

}

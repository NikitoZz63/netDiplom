package ru.netology.netologydiplombackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.netology.netologydiplombackend.dto.TokenDto;
import ru.netology.netologydiplombackend.entity.TokenEntity;
import ru.netology.netologydiplombackend.repository.TokenRepository;
import ru.netology.netologydiplombackend.repository.UserRepository;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class TokenService {

    private final TokenRepository tokenRepository;
    private final UserRepository userRepository;

    public String tokenGeneration() {
        return UUID.randomUUID().toString();
    }

    public TokenEntity findByToken(String token) {
        return tokenRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token not found"));
    }

    public boolean validateToken(String token) {
        return tokenRepository.findByToken(token).isPresent();
    }

    public Long getUserID(String token) {
        if (tokenRepository.findByToken(token).isEmpty()) {
            throw new BadCredentialsException("token " + token + " not found");
        }
        return tokenRepository.findByToken(token).get().getUser().getId();
    }

    public String saveToken(TokenDto tokenDto) {
        TokenEntity entity = new TokenEntity();
        entity.setToken(tokenDto.token());
        entity.setUser(userRepository.findById(tokenDto.userId()).get());
        return tokenRepository.save(entity).getToken();
    }

    @Transactional
    public void delToken(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (tokenRepository.findByToken(token).isEmpty()) {
            throw new BadCredentialsException("token " + token + " not found");
        }
        tokenRepository.deleteByToken(token);
    }


}


